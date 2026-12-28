package com.laki.keyboard.ai.loaders;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.laki.keyboard.utils.helpers.LakiLogger;

import java.io.File;
import java.io.FileInputStream;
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
                ensureDbShortcutCacheLoaded();
            }
        } catch (Exception e) {
            LakiLogger.e("Failed to initialize SQLite Dictionary DB", e);
        }
    }

    private synchronized void openDatabaseInstance() {
        try {
            if (readableDbInstance == null || !readableDbInstance.isOpen()) {
                if (!dbFile.exists() || dbFile.length() == 0) {
                    copyDatabaseFromAssets();
                }
                if (dbFile.exists() && dbFile.length() > 0) {
                    readableDbInstance = SQLiteDatabase.openDatabase(dbFile.getAbsolutePath(), null, SQLiteDatabase.OPEN_READONLY);
                }
            }
        } catch (Exception e) {
            LakiLogger.e("Failed to open readable SQLite database instance", e);
        }
    }

    private void copyDatabaseFromAssets() {
        try {
            String assetName = "dictionary.db";
            boolean assetExists = false;
            try (InputStream testStream = appContext.getAssets().open(assetName)) {
                assetExists = true;
            } catch (Exception ignored) {}

            if (assetExists) {
                LakiLogger.d("Copying initial dictionary.db from assets to " + dbFile.getAbsolutePath());
                try (InputStream in = appContext.getAssets().open(assetName);
                     OutputStream out = new FileOutputStream(dbFile)) {
                    byte[] buffer = new byte[16384];
                    int read;
                    while ((read = in.read(buffer)) != -1) {
                        out.write(buffer, 0, read);
                    }
                    out.flush();
                    LakiLogger.d("Successfully copied dictionary.db from assets. Size=" + dbFile.length());
                }
            }
        } catch (Exception e) {
            LakiLogger.e("Failed to copy dictionary.db from assets", e);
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
                "SELECT word, lang, expansion FROM dictionary WHERE first_char = ? AND word LIKE ? ORDER BY (CASE WHEN lang = 'shortcuts' THEN frequency + 30000 ELSE frequency END) DESC LIMIT ?",
                new String[]{firstChar, cleanPrefix + "%", String.valueOf(limit)})) {

            int wordIdx = cursor.getColumnIndex("word");
            int langIdx = cursor.getColumnIndex("lang");
            int expIdx = cursor.getColumnIndex("expansion");

            while (cursor.moveToNext()) {
                String word = cursor.getString(wordIdx);
                String lang = (langIdx != -1) ? cursor.getString(langIdx) : null;
                String expansion = (expIdx != -1) ? cursor.getString(expIdx) : null;

                String displayWord = word;
                if ("shortcuts".equalsIgnoreCase(lang)) {
                    if (expansion != null && !expansion.trim().isEmpty()) {
                        displayWord = expansion.trim();
                    } else if (word != null && word.contains(":")) {
                        displayWord = word.substring(word.indexOf(":") + 1).trim();
                    }
                }
                suggestions.add(displayWord);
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
                "SELECT word, frequency, lang, expansion FROM dictionary WHERE first_char = ? AND word LIKE ? ORDER BY (CASE WHEN lang = 'shortcuts' THEN frequency + 30000 ELSE frequency END) DESC LIMIT ?",
                new String[]{firstChar, cleanPrefix + "%", String.valueOf(limit)})) {

            int wordIdx = cursor.getColumnIndex("word");
            int freqIdx = cursor.getColumnIndex("frequency");
            int langIdx = cursor.getColumnIndex("lang");
            int expIdx = cursor.getColumnIndex("expansion");

            while (cursor.moveToNext()) {
                String word = cursor.getString(wordIdx);
                int freq = cursor.getInt(freqIdx);
                String lang = cursor.getString(langIdx);
                String expansion = (expIdx != -1) ? cursor.getString(expIdx) : null;

                String displayWord = word;
                if ("shortcuts".equalsIgnoreCase(lang)) {
                    freq += 30000;
                    if (expansion != null && !expansion.trim().isEmpty()) {
                        displayWord = expansion.trim();
                    } else if (word != null && word.contains(":")) {
                        displayWord = word.substring(word.indexOf(":") + 1).trim();
                    }
                }
                items.add(new com.laki.keyboard.ai.spellcheck.apis.SuggestItem(displayWord, 0, Math.max(1, freq)));
            }
        } catch (Exception e) {
            LakiLogger.e("Error executing prefix query for: " + cleanPrefix, e);
        }

        return items;
    }

    private synchronized void ensureDbShortcutCacheLoaded() {
        if (dbShortcutCacheLoaded) return;
        openDatabaseInstance();
        if (!dbFile.exists() || readableDbInstance == null || !readableDbInstance.isOpen()) {
            return;
        }
        try {
            try (Cursor cursor = readableDbInstance.rawQuery(
                    "SELECT word, expansion FROM dictionary WHERE lang = 'shortcuts' OR expansion IS NOT NULL OR word LIKE '%:%'", null)) {
                int wordIdx = cursor.getColumnIndex("word");
                int expIdx = cursor.getColumnIndex("expansion");
                while (cursor.moveToNext()) {
                    String word = cursor.getString(wordIdx);
                    String expansion = (expIdx != -1) ? cursor.getString(expIdx) : null;
                    if (expansion != null && !expansion.trim().isEmpty()) {
                        String key = word.toLowerCase().trim();
                        dbShortcutCache.put(key, expansion.trim());
                    } else if (word != null && word.contains(":")) {
                        int idx = word.indexOf(":");
                        String key = word.substring(0, idx).toLowerCase().trim();
                        String exp = word.substring(idx + 1).trim();
                        if (!key.isEmpty() && !exp.isEmpty()) {
                            dbShortcutCache.put(key, exp);
                        }
                    } else if (word != null) {
                        String key = word.toLowerCase().trim();
                        String exp = word.trim();
                        if (!key.isEmpty() && !key.equalsIgnoreCase(exp)) {
                            dbShortcutCache.put(key, exp);
                        }
                    }
                }
            }
            dbShortcutCacheLoaded = true;
            LakiLogger.d("Preloaded DB shortcut cache size=" + dbShortcutCache.size() + ", keys=" + dbShortcutCache.keySet());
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
            String cachedExp = dbShortcutCache.get(clean);
            if (cachedExp != null && !cachedExp.equalsIgnoreCase(clean)) {
                LakiLogger.d("getShortcutExpansion cache HIT for '" + clean + "': " + cachedExp);
                return cachedExp;
            }
        }

        // Fallback disk lookup if cache missed
        ensureDatabaseReadyInternal();
        if (!dbFile.exists() || readableDbInstance == null || !readableDbInstance.isOpen()) {
            LakiLogger.d("getShortcutExpansion DB not ready for '" + clean + "'");
            return null;
        }

        // 1. Try expansion column query (v1.1 schema)
        try {
            if (readableDbInstance != null && readableDbInstance.isOpen()) {
                try (Cursor cursor = readableDbInstance.rawQuery(
                        "SELECT expansion FROM dictionary WHERE lang = 'shortcuts' AND word = ? AND expansion IS NOT NULL LIMIT 1",
                        new String[]{clean})) {
                    if (cursor.moveToFirst()) {
                        String exp = cursor.getString(0);
                        if (exp != null && !exp.trim().isEmpty() && !exp.equalsIgnoreCase(clean)) {
                            dbShortcutCache.put(clean, exp.trim());
                            LakiLogger.d("getShortcutExpansion disk HIT (expansion col) for '" + clean + "': " + exp);
                            return exp.trim();
                        }
                    }
                }
            }
        } catch (Exception e) {
            LakiLogger.e("Error getting expansion for shortcut: " + clean, e);
        }

        String firstChar = String.valueOf(clean.charAt(0));

        // 2. Try colon format (e.g., word = "brb:Be right back!")
        try {
            if (readableDbInstance != null && readableDbInstance.isOpen()) {
                try (Cursor cursor = readableDbInstance.rawQuery(
                        "SELECT word FROM dictionary WHERE (lang = 'shortcuts' OR first_char = ?) AND word LIKE ? LIMIT 1",
                        new String[]{firstChar, clean + ":%"})) {
                    if (cursor.moveToFirst()) {
                        String val = cursor.getString(0);
                        if (val != null && val.contains(":")) {
                            String exp = val.substring(val.indexOf(":") + 1).trim();
                            if (!exp.equalsIgnoreCase(clean)) {
                                dbShortcutCache.put(clean, exp);
                                LakiLogger.d("getShortcutExpansion disk HIT (colon) for '" + clean + "': " + exp);
                                return exp;
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            LakiLogger.e("Error getting colon shortcut expansion for: " + clean, e);
        }

        // 2. Try direct match in lang = 'shortcuts'
        try {
            if (readableDbInstance != null && readableDbInstance.isOpen()) {
                try (Cursor cursor = readableDbInstance.rawQuery(
                        "SELECT word FROM dictionary WHERE lang = 'shortcuts' AND (word = ? OR word LIKE ?) LIMIT 1",
                        new String[]{clean, clean + " %"})) {
                    if (cursor.moveToFirst()) {
                        String val = cursor.getString(0);
                        if (val != null && !val.trim().isEmpty()) {
                            String exp = val.trim();
                            if (!exp.equalsIgnoreCase(clean)) {
                                dbShortcutCache.put(clean, exp);
                                LakiLogger.d("getShortcutExpansion disk HIT (direct) for '" + clean + "': " + exp);
                                return exp;
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            LakiLogger.e("Error getting direct shortcut expansion for: " + clean, e);
        }

        LakiLogger.d("getShortcutExpansion MISSED for '" + clean + "'");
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
                if (exp != null && !exp.isEmpty() && !exp.equalsIgnoreCase(clean) && !results.contains(exp)) {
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
            if (!success) {
                LakiLogger.w("renameTo failed, performing fallback byte-stream copy...");
                success = copyFileStream(newDbFile, dbFile);
                if (success) {
                    boolean deleted = newDbFile.delete();
                    LakiLogger.d("Deleted temp file after stream copy: " + deleted);
                }
            }

            if (success) {
                openDatabaseInstance();
                ensureDbShortcutCacheLoaded();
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

    private boolean copyFileStream(File src, File dst) {
        try (InputStream in = new FileInputStream(src);
             OutputStream out = new FileOutputStream(dst)) {
            byte[] buffer = new byte[16384];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            out.flush();
            return true;
        } catch (Exception e) {
            LakiLogger.e("Error copying database stream", e);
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
