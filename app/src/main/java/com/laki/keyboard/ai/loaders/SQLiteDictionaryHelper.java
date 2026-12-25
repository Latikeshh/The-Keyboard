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
    private static final int DB_VERSION = 2;
    private static final int MAX_WORDS_PER_LETTER = 10000;

    private static SQLiteDictionaryHelper instance;
    private final Context appContext;
    private final File dbFile;
    private SQLiteDatabase readableDbInstance;
    private final Map<Character, Map<String, Integer>> memoryCache = new ConcurrentHashMap<>();
    private final Map<String, String> dbShortcutCache = new ConcurrentHashMap<>();
    private volatile boolean dbShortcutCacheLoaded = false;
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
     * Opens the persistent database connection if dictionary.db exists in internal storage.
     */
    private void initDatabaseAsync() {
        executor.execute(this::ensureDatabaseReadyInternal);
    }

    private synchronized void ensureDatabaseReadyInternal() {
        try {
            openDatabaseInstance();
            if (readableDbInstance != null && readableDbInstance.isOpen()) {
                LakiLogger.d("SQLite Dictionary database ready. Size=" + dbFile.length());
            }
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

    /**
     * Fetch words starting with specified letter from SQLite dictionary.
     */
    public Map<String, Integer> getWordsByLetter(char letter) {
        char cleanLetter = Character.toLowerCase(letter);

        if (memoryCache.containsKey(cleanLetter)) {
            return memoryCache.get(cleanLetter);
        }

        Map<String, Integer> wordsMap = queryDatabaseByLetter(cleanLetter);
        if (wordsMap != null && !wordsMap.isEmpty()) {
            memoryCache.put(cleanLetter, wordsMap);
            return wordsMap;
        }

        return wordsMap != null ? wordsMap : new HashMap<>();
    }

    private synchronized Map<String, Integer> queryDatabaseByLetter(char letter) {
        ensureDatabaseReadyInternal();
        if (!dbFile.exists() || readableDbInstance == null || !readableDbInstance.isOpen()) {
            return null;
        }

        Map<String, Integer> result = new HashMap<>();
        String letterStr = String.valueOf(letter);

        try (Cursor cursor = readableDbInstance.rawQuery(
                "SELECT word, frequency, lang FROM dictionary WHERE first_char = ? ORDER BY frequency DESC LIMIT ?",
                new String[]{letterStr, String.valueOf(MAX_WORDS_PER_LETTER)})) {

            int wordIdx = cursor.getColumnIndex("word");
            int freqIdx = cursor.getColumnIndex("frequency");
            int langIdx = cursor.getColumnIndex("lang");

            while (cursor.moveToNext()) {
                String word = cursor.getString(wordIdx);
                int freq = cursor.getInt(freqIdx);
                String lang = cursor.getString(langIdx);

                if ("shortcuts".equalsIgnoreCase(lang)) {
                    freq += 3000; // Dynamic database-driven shortcut boost
                }
                result.put(word, Math.max(1, freq));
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
                "SELECT word FROM dictionary WHERE first_char = ? AND word LIKE ? ORDER BY (CASE WHEN lang = 'shortcuts' THEN frequency + 30000 ELSE frequency END) DESC LIMIT ?",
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
     * Performs instant direct prefix search from SQLite index returning SuggestItem list with proper frequency boosts.
     */
    public synchronized List<com.laki.keyboard.ai.spellcheck.apis.SuggestItem> getPrefixSuggestItems(String prefix, int limit) {
        List<com.laki.keyboard.ai.spellcheck.apis.SuggestItem> items = new ArrayList<>();
        if (prefix == null || prefix.trim().isEmpty()) return items;

        ensureDatabaseReadyInternal();
        if (!dbFile.exists() || readableDbInstance == null || !readableDbInstance.isOpen()) {
            return items;
        }

        String cleanPrefix = prefix.trim().toLowerCase();
        String firstChar = String.valueOf(cleanPrefix.charAt(0));

        try (Cursor cursor = readableDbInstance.rawQuery(
                "SELECT word, frequency, lang FROM dictionary WHERE first_char = ? AND word LIKE ? ORDER BY (CASE WHEN lang = 'shortcuts' THEN frequency + 30000 ELSE frequency END) DESC LIMIT ?",
                new String[]{firstChar, cleanPrefix + "%", String.valueOf(limit)})) {

            int wordIdx = cursor.getColumnIndex("word");
            int freqIdx = cursor.getColumnIndex("frequency");
            int langIdx = cursor.getColumnIndex("lang");

            while (cursor.moveToNext()) {
                String word = cursor.getString(wordIdx);
                int freq = cursor.getInt(freqIdx);
                String lang = cursor.getString(langIdx);

                if ("shortcuts".equalsIgnoreCase(lang)) {
                    freq += 30000;
                }
                items.add(new com.laki.keyboard.ai.spellcheck.apis.SuggestItem(word, 0, Math.max(1, freq)));
            }
        } catch (Exception e) {
            LakiLogger.e("Error executing prefix query for: " + cleanPrefix, e);
        }

        return items;
    }

    private synchronized void ensureDbShortcutCacheLoaded() {
        if (dbShortcutCacheLoaded) return;
        ensureDatabaseReadyInternal();
        if (!dbFile.exists() || readableDbInstance == null || !readableDbInstance.isOpen()) {
            return;
        }
        try (Cursor cursor = readableDbInstance.rawQuery(
                "SELECT word FROM dictionary WHERE lang = 'shortcuts' OR word LIKE '%:%'", null)) {
            while (cursor.moveToNext()) {
                String val = cursor.getString(0);
                if (val != null) {
                    if (val.contains(":")) {
                        int idx = val.indexOf(":");
                        String key = val.substring(0, idx).toLowerCase().trim();
                        String exp = val.substring(idx + 1).trim();
                        if (!key.isEmpty() && !exp.isEmpty()) {
                            dbShortcutCache.put(key, exp);
                        }
                    } else {
                        String key = val.toLowerCase().trim();
                        if (!key.isEmpty()) {
                            dbShortcutCache.put(key, val.trim());
                        }
                    }
                }
            }
            dbShortcutCacheLoaded = true;
        } catch (Exception e) {
            LakiLogger.e("Error preloading db shortcut cache", e);
        }
    }

    /**
     * Look up exact shortcut expansion from SQLite dictionary table if present.
     * Supports colon format (e.g. key:expansion) and direct lang='shortcuts' format.
     */
    public synchronized String getShortcutExpansion(String shortcut) {
        if (shortcut == null || shortcut.trim().isEmpty()) return null;
        ensureDbShortcutCacheLoaded();
        String clean = shortcut.trim().toLowerCase();
        if (dbShortcutCache.containsKey(clean)) {
            return dbShortcutCache.get(clean);
        }

        // Fallback disk lookup if cache missed
        ensureDatabaseReadyInternal();
        if (!dbFile.exists() || readableDbInstance == null || !readableDbInstance.isOpen()) {
            return null;
        }
        String firstChar = String.valueOf(clean.charAt(0));

        // 1. Try colon format (e.g., word = "brb:Be right back!")
        try (Cursor cursor = readableDbInstance.rawQuery(
                "SELECT word FROM dictionary WHERE (lang = 'shortcuts' OR first_char = ?) AND word LIKE ? LIMIT 1",
                new String[]{firstChar, clean + ":%"})) {
            if (cursor.moveToFirst()) {
                String val = cursor.getString(0);
                if (val != null && val.contains(":")) {
                    String exp = val.substring(val.indexOf(":") + 1).trim();
                    dbShortcutCache.put(clean, exp);
                    return exp;
                }
            }
        } catch (Exception e) {
            LakiLogger.e("Error getting colon shortcut expansion for: " + clean, e);
        }

        // 2. Try direct match in lang = 'shortcuts'
        try (Cursor cursor = readableDbInstance.rawQuery(
                "SELECT word FROM dictionary WHERE lang = 'shortcuts' AND (word = ? OR word LIKE ?) LIMIT 1",
                new String[]{clean, clean + " %"})) {
            if (cursor.moveToFirst()) {
                String val = cursor.getString(0);
                if (val != null && !val.trim().isEmpty()) {
                    String exp = val.trim();
                    dbShortcutCache.put(clean, exp);
                    return exp;
                }
            }
        } catch (Exception e) {
            LakiLogger.e("Error getting direct shortcut expansion for: " + clean, e);
        }

        return null;
    }

    /**
     * Look up prefix shortcut expansions from SQLite dictionary table for partial typing.
     */
    public synchronized List<String> getPrefixShortcuts(String prefix, int limit) {
        List<String> results = new ArrayList<>();
        if (prefix == null || prefix.trim().isEmpty()) return results;
        ensureDbShortcutCacheLoaded();
        String clean = prefix.trim().toLowerCase();

        for (Map.Entry<String, String> entry : dbShortcutCache.entrySet()) {
            if (entry.getKey().startsWith(clean)) {
                String exp = entry.getValue();
                if (exp != null && !exp.isEmpty() && !results.contains(exp)) {
                    results.add(exp);
                    if (results.size() >= limit) break;
                }
            }
        }

        return results;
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
            dbShortcutCache.clear();
            dbShortcutCacheLoaded = false;

            if (dbFile.exists()) {
                boolean deleted = dbFile.delete();
                LakiLogger.d("Deleted old database file: " + deleted);
            }

            boolean success = newDbFile.renameTo(dbFile);
            if (success) {
                openDatabaseInstance();
                LakiLogger.d("Replaced dictionary.db with new version from GitHub download.");
                try {
                    com.laki.keyboard.ai.engine.AIEngine.getInstance().resetLoadedPrefixes();
                } catch (Exception e) {
                    LakiLogger.e("Failed to reset AIEngine prefix cache", e);
                }
            }
            return success;
        } catch (Exception e) {
            LakiLogger.e("Failed to replace SQLite database file", e);
            return false;
        }
    }

    public synchronized long getTotalWordCount() {
        ensureDatabaseReadyInternal();
        if (!dbFile.exists() || readableDbInstance == null || !readableDbInstance.isOpen()) {
            return 0;
        }
        try (Cursor cursor = readableDbInstance.rawQuery("SELECT COUNT(*) FROM dictionary", null)) {
            if (cursor.moveToFirst()) {
                return cursor.getLong(0);
            }
        } catch (Exception e) {
            LakiLogger.e("Error getting total word count", e);
        }
        return 0;
    }

    public synchronized Map<String, Integer> getLanguageBreakdown() {
        Map<String, Integer> breakdown = new HashMap<>();
        ensureDatabaseReadyInternal();
        if (!dbFile.exists() || readableDbInstance == null || !readableDbInstance.isOpen()) {
            return breakdown;
        }
        try (Cursor cursor = readableDbInstance.rawQuery("SELECT lang, COUNT(*) FROM dictionary GROUP BY lang", null)) {
            int langIdx = cursor.getColumnIndex("lang");
            int countIdx = cursor.getColumnIndex(cursor.getColumnName(1));
            while (cursor.moveToNext()) {
                String lang = cursor.getString(langIdx);
                int count = cursor.getInt(countIdx);
                breakdown.put(lang, count);
            }
        } catch (Exception e) {
            LakiLogger.e("Error getting language breakdown", e);
        }
        return breakdown;
    }

    public File getDbFile() {
        return dbFile;
    }
}
