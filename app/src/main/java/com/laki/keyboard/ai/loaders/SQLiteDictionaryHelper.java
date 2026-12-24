package com.laki.keyboard.ai.loaders;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.laki.keyboard.utils.helpers.LakiLogger;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Fast, lightweight SQLite Dictionary manager for LakiKeyboard.
 * Maintains a persistent database connection for instant queries.
 */
public class SQLiteDictionaryHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "dictionary.db";
    private static final int DB_VERSION = 1;
    private static final int MAX_WORDS_PER_LETTER = 10000;

    private static SQLiteDictionaryHelper instance;
    private final Context appContext;
    private final File dbFile;
    private SQLiteDatabase readableDbInstance;
    private final Map<Character, Map<String, Byte>> memoryCache = new ConcurrentHashMap<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public static synchronized SQLiteDictionaryHelper getInstance(Context context) {
        if (instance == null) {
            instance = new SQLiteDictionaryHelper(context.getApplicationContext());
        }
        return instance;
    }

    private SQLiteDictionaryHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.appContext = context;
        File dictDir = new File(appContext.getFilesDir(), "dictionaries");
        if (!dictDir.exists()) {
            boolean created = dictDir.mkdirs();
            LakiLogger.d("Created dictionary directory: " + created);
        }
        this.dbFile = new File(dictDir, DB_NAME);
        initDatabaseAsync();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Table is copied from pre-built asset/downloaded DB
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Upgrade handled by database download swap
    }

    /**
     * Ensures dictionary.db is copied from app assets to internal storage if missing,
     * and opens the persistent database connection.
     */
    private void initDatabaseAsync() {
        executor.execute(this::ensureDatabaseReadyInternal);
    }

    private synchronized void ensureDatabaseReadyInternal() {
        try {
            if (!dbFile.exists() || dbFile.length() == 0) {
                LakiLogger.d("Copying initial dictionary.db from assets...");
                copyDbFromAssets();
            }
            openDatabaseInstance();
            LakiLogger.d("SQLite Dictionary initialized. Exists=" + dbFile.exists() + ", Size=" + dbFile.length());
        } catch (Exception e) {
            LakiLogger.e("Failed to initialize SQLite Dictionary DB", e);
        }
    }

    private synchronized void openDatabaseInstance() {
        try {
            if (readableDbInstance == null || !readableDbInstance.isOpen()) {
                if (dbFile.exists() && dbFile.length() > 0) {
                    readableDbInstance = SQLiteDatabase.openDatabase(dbFile.getAbsolutePath(), null, SQLiteDatabase.OPEN_READONLY);
                }
            }
        } catch (Exception e) {
            LakiLogger.e("Failed to open readable SQLite database instance", e);
        }
    }

    private void copyDbFromAssets() {
        try (InputStream input = appContext.getAssets().open(DB_NAME);
             OutputStream output = new FileOutputStream(dbFile)) {

            byte[] buffer = new byte[32768];
            int read;
            while ((read = input.read(buffer)) > 0) {
                output.write(buffer, 0, read);
            }
            output.flush();
            LakiLogger.d("Copied dictionary.db from assets successfully. Size=" + dbFile.length());
        } catch (Exception e) {
            LakiLogger.e("Failed to copy dictionary.db from assets", e);
        }
    }

    /**
     * Fetch words starting with specified letter from SQLite dictionary.
     */
    public Map<String, Byte> getWordsByLetter(char letter) {
        char cleanLetter = Character.toLowerCase(letter);

        if (memoryCache.containsKey(cleanLetter)) {
            return memoryCache.get(cleanLetter);
        }

        Map<String, Byte> wordsMap = queryDatabaseByLetter(cleanLetter);
        if (wordsMap != null && !wordsMap.isEmpty()) {
            memoryCache.put(cleanLetter, wordsMap);
            return wordsMap;
        }

        return wordsMap != null ? wordsMap : new HashMap<>();
    }

    private synchronized Map<String, Byte> queryDatabaseByLetter(char letter) {
        ensureDatabaseReadyInternal();
        if (!dbFile.exists() || readableDbInstance == null || !readableDbInstance.isOpen()) {
            return null;
        }

        Map<String, Byte> result = new HashMap<>();
        String letterStr = String.valueOf(letter);

        try (Cursor cursor = readableDbInstance.rawQuery(
                "SELECT word, frequency FROM dictionary WHERE first_char = ? ORDER BY frequency DESC LIMIT ?",
                new String[]{letterStr, String.valueOf(MAX_WORDS_PER_LETTER)})) {

            int wordIdx = cursor.getColumnIndex("word");
            int freqIdx = cursor.getColumnIndex("frequency");

            while (cursor.moveToNext()) {
                String word = cursor.getString(wordIdx);
                int freq = cursor.getInt(freqIdx);

                int scaled = (int) (1 + ((double) Math.min(10000, Math.max(1, freq)) / 10000.0) * 126.0);
                byte byteVal = (byte) Math.max(1, Math.min(127, scaled));
                result.put(word, byteVal);
            }
            LakiLogger.d("Queried SQLite for letter '" + letter + "': found " + result.size() + " words");
        } catch (Exception e) {
            LakiLogger.e("Error querying SQLite dictionary for letter: " + letter, e);
        }

        return result;
    }

    /**
     * Performs instant direct prefix search from SQLite index for exact prefix suggestions.
     */
    public synchronized List<String> getPrefixSuggestions(String prefix, int limit) {
        List<String> suggestions = new ArrayList<>();
        if (prefix == null || prefix.trim().isEmpty()) return suggestions;

        ensureDatabaseReadyInternal();
        if (!dbFile.exists() || readableDbInstance == null || !readableDbInstance.isOpen()) {
            return suggestions;
        }

        String cleanPrefix = prefix.trim().toLowerCase();
        String firstChar = String.valueOf(cleanPrefix.charAt(0));

        try (Cursor cursor = readableDbInstance.rawQuery(
                "SELECT word FROM dictionary WHERE first_char = ? AND word LIKE ? ORDER BY frequency DESC LIMIT ?",
                new String[]{firstChar, cleanPrefix + "%", String.valueOf(limit)})) {

            int wordIdx = cursor.getColumnIndex("word");
            while (cursor.moveToNext()) {
                suggestions.add(cursor.getString(wordIdx));
            }
        } catch (Exception e) {
            LakiLogger.e("Error executing prefix query for: " + cleanPrefix, e);
        }

        return suggestions;
    }

    /**
     * Replaces local SQLite dictionary database atomically after downloading a fresh version from GitHub.
     */
    public synchronized boolean replaceDatabaseFile(File newDbFile) {
        if (newDbFile == null || !newDbFile.exists() || newDbFile.length() == 0) return false;

        try {
            if (readableDbInstance != null && readableDbInstance.isOpen()) {
                readableDbInstance.close();
                readableDbInstance = null;
            }
            memoryCache.clear();

            if (dbFile.exists()) {
                boolean deleted = dbFile.delete();
                LakiLogger.d("Deleted old database file: " + deleted);
            }

            boolean success = newDbFile.renameTo(dbFile);
            if (success) {
                openDatabaseInstance();
                LakiLogger.d("Replaced dictionary.db with new version from GitHub download.");
            }
            return success;
        } catch (Exception e) {
            LakiLogger.e("Failed to replace SQLite database file", e);
            return false;
        }
    }
}
