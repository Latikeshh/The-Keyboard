package com.laki.keyboard.managers;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.laki.keyboard.ai.safety.WordSafetyDecision;
import com.laki.keyboard.ai.safety.WordSafetyGate;
import com.laki.keyboard.base.BaseLakiComponent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class UserDictionaryDatabase extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "user_dictionary.db";
    private static final int DATABASE_VERSION = 6;

    public static final String TABLE_WORDS = "learned_words";
    public static final String COLUMN_WORD = "word";
    public static final String COLUMN_FREQUENCY = "frequency";
    public static final String COLUMN_LAST_UPDATED = "last_updated";

    public static final String TABLE_CORRECTIONS = "typing_corrections";
    public static final String COLUMN_TYPO = "typo";
    public static final String COLUMN_CORRECTION = "correction";
    public static final String COLUMN_CORRECTION_COUNT = "count";

    public static final String TABLE_PRIVATE_DATA = "private_data";
    public static final String COLUMN_PRIVATE_TEXT = "text";
    public static final String COLUMN_TYPE = "type";
    public static final String TABLE_PENDING_WORDS = "pending_words";

    // Text Shortcuts
    public static final String TABLE_SHORTCUTS = "custom_shortcuts";
    public static final String COLUMN_SHORTCUT_KEY = "shortcut";
    public static final String COLUMN_SHORTCUT_EXPANSION = "expansion";

    // Personalized Next-Word Prediction (NGrams)
    public static final String TABLE_NGRAMS = "learned_ngrams";
    public static final String COLUMN_W1 = "word1";
    public static final String COLUMN_W2 = "word2";
    public static final String COLUMN_W3 = "word3";

    private static UserDictionaryDatabase instance;
    private static final BaseLakiComponent logger = new BaseLakiComponent() {};
    private final WordSafetyGate fallbackGate = new WordSafetyGate();
    private final Map<String, String> shortcutMemoryCache = new ConcurrentHashMap<>();
    private volatile boolean shortcutCacheLoaded = false;

    public static synchronized UserDictionaryDatabase getInstance(Context context) {
        if (instance == null) {
            instance = new UserDictionaryDatabase(context.getApplicationContext());
        }
        return instance;
    }

    public UserDictionaryDatabase(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        try {
            db.execSQL("CREATE TABLE " + TABLE_WORDS + " (" +
                    COLUMN_WORD + " TEXT PRIMARY KEY, " +
                    COLUMN_FREQUENCY + " INTEGER DEFAULT 1, " +
                    COLUMN_LAST_UPDATED + " INTEGER DEFAULT 0)");

            db.execSQL("CREATE TABLE " + TABLE_CORRECTIONS + " (" +
                    COLUMN_TYPO + " TEXT, " +
                    COLUMN_CORRECTION + " TEXT, " +
                    COLUMN_CORRECTION_COUNT + " INTEGER DEFAULT 1, " +
                    "PRIMARY KEY (" + COLUMN_TYPO + ", " + COLUMN_CORRECTION + "))");

            db.execSQL("CREATE TABLE " + TABLE_PRIVATE_DATA + " (" +
                    COLUMN_PRIVATE_TEXT + " TEXT PRIMARY KEY, " +
                    COLUMN_TYPE + " TEXT)");

            db.execSQL("CREATE TABLE " + TABLE_NGRAMS + " (" +
                    COLUMN_W1 + " TEXT, " +
                    COLUMN_W2 + " TEXT, " +
                    COLUMN_W3 + " TEXT, " +
                    COLUMN_FREQUENCY + " INTEGER DEFAULT 1, " +
                    "PRIMARY KEY (" + COLUMN_W1 + ", " + COLUMN_W2 + ", " + COLUMN_W3 + "))");

            db.execSQL("CREATE TABLE " + TABLE_PENDING_WORDS + " (" +
                    COLUMN_WORD + " TEXT PRIMARY KEY, " +
                    COLUMN_FREQUENCY + " INTEGER DEFAULT 1, " +
                    COLUMN_LAST_UPDATED + " INTEGER DEFAULT 0)");

            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_SHORTCUTS + " (" +
                    COLUMN_SHORTCUT_KEY + " TEXT PRIMARY KEY, " +
                    COLUMN_SHORTCUT_EXPANSION + " TEXT NOT NULL)");
            seedDefaultShortcuts(db);
        } catch (Exception e) {
            logger.recordError("Creating UserDictionaryDatabase", e);
        }
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        cleanupShortWords(db);
        ensureShortcutsTable(db);
    }

    private void ensureShortcutsTable(SQLiteDatabase db) {
        try {
            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_SHORTCUTS + " (" +
                    COLUMN_SHORTCUT_KEY + " TEXT PRIMARY KEY, " +
                    COLUMN_SHORTCUT_EXPANSION + " TEXT NOT NULL)");
            seedDefaultShortcuts(db);
        } catch (Exception e) {
            logger.recordError("Ensuring shortcuts table", e);
        }
    }

    private void seedDefaultShortcuts(SQLiteDatabase db) {
        insertShortcutInternal(db, "brb", "Be right back!");
        insertShortcutInternal(db, "omw", "On my way!");
        insertShortcutInternal(db, "ty", "Thank you!");
        insertShortcutInternal(db, "btw", "By the way");
        insertShortcutInternal(db, "np", "No problem!");
        insertShortcutInternal(db, "lmk", "Let me know");
        insertShortcutInternal(db, "nvm", "Never mind");
        insertShortcutInternal(db, "idk", "I don't know");
        insertShortcutInternal(db, "idc", "I don't care");
        insertShortcutInternal(db, "asap", "As soon as possible");
        insertShortcutInternal(db, "fyi", "For your information");
        insertShortcutInternal(db, "imo", "In my opinion");
        insertShortcutInternal(db, "tbf", "To be fair");
    }

    private void insertShortcutInternal(SQLiteDatabase db, String shortcut, String expansion) {
        try {
            String sql = "INSERT OR IGNORE INTO " + TABLE_SHORTCUTS + " (" + COLUMN_SHORTCUT_KEY + ", " + COLUMN_SHORTCUT_EXPANSION + ") VALUES (?, ?)";
            db.execSQL(sql, new Object[]{shortcut.toLowerCase().trim(), expansion});
        } catch (Exception e) {
            logger.recordError("Inserting internal shortcut", e);
        }
    }

    private void cleanupShortWords(SQLiteDatabase db) {
        try {
            db.delete(TABLE_WORDS, "length(" + COLUMN_WORD + ") < 2", null);
            db.delete(TABLE_PENDING_WORDS, "length(" + COLUMN_WORD + ") < 2", null);
        } catch (Exception e) {
            logger.recordError("Cleaning up short words", e);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        try {
            if (oldVersion < 2) {
                db.execSQL("ALTER TABLE " + TABLE_WORDS + " ADD COLUMN " + COLUMN_LAST_UPDATED + " INTEGER DEFAULT 0");
            }
            if (oldVersion < 3) {
                db.execSQL("CREATE TABLE " + TABLE_PRIVATE_DATA + " (" +
                        COLUMN_PRIVATE_TEXT + " TEXT PRIMARY KEY, " +
                        COLUMN_TYPE + " TEXT)");
            }
            if (oldVersion < 4) {
                db.execSQL("CREATE TABLE " + TABLE_NGRAMS + " (" +
                        COLUMN_W1 + " TEXT, " +
                        COLUMN_W2 + " TEXT, " +
                        COLUMN_W3 + " TEXT, " +
                        COLUMN_FREQUENCY + " INTEGER DEFAULT 1, " +
                        "PRIMARY KEY (" + COLUMN_W1 + ", " + COLUMN_W2 + ", " + COLUMN_W3 + "))");
            }
            if (oldVersion < 5) {
                db.execSQL("CREATE TABLE " + TABLE_PENDING_WORDS + " (" +
                        COLUMN_WORD + " TEXT PRIMARY KEY, " +
                        COLUMN_FREQUENCY + " INTEGER DEFAULT 1, " +
                        COLUMN_LAST_UPDATED + " INTEGER DEFAULT 0)");
            }
            if (oldVersion < 6) {
                ensureShortcutsTable(db);
            }
        } catch (Exception e) {
            logger.recordError("Upgrading UserDictionaryDatabase", e);
        }
    }

    public void learnWord(String word) {
        if (word == null || word.length() < 3) return;
        final String cleanWord = word.toLowerCase().trim();
        WordSafetyDecision safetyDecision = fallbackGate.evaluate(cleanWord);
        if (!safetyDecision.isAccepted()) {
            return;
        }
        
        try {
            SQLiteDatabase db = getWritableDatabase();
            long now = System.currentTimeMillis();
            
            String sql = "INSERT INTO " + TABLE_WORDS + " (" + COLUMN_WORD + ", " + COLUMN_FREQUENCY + ", " + COLUMN_LAST_UPDATED + ") " +
                         "VALUES (?, 1, ?) " +
                         "ON CONFLICT(" + COLUMN_WORD + ") DO UPDATE SET " +
                         COLUMN_FREQUENCY + " = " + COLUMN_FREQUENCY + " + 1, " +
                         COLUMN_LAST_UPDATED + " = ?";
            
            db.execSQL(sql, new Object[]{cleanWord, now, now});
        } catch (Exception e) {
            logger.recordError("Learning word: " + cleanWord, e);
        }
    }

    public void learnNGram(String w1, String w2, String w3) {
        if (w3 == null || w3.trim().isEmpty()) return;
        final String cw1 = (w1 != null) ? w1.toLowerCase().trim() : "";
        final String cw2 = (w2 != null) ? w2.toLowerCase().trim() : "";
        final String cw3 = w3.toLowerCase().trim();

        try {
            SQLiteDatabase db = getWritableDatabase();
            String sql = "INSERT INTO " + TABLE_NGRAMS + " (" + COLUMN_W1 + ", " + COLUMN_W2 + ", " + COLUMN_W3 + ", " + COLUMN_FREQUENCY + ") " +
                         "VALUES (?, ?, ?, 1) " +
                         "ON CONFLICT(" + COLUMN_W1 + ", " + COLUMN_W2 + ", " + COLUMN_W3 + ") DO UPDATE SET " +
                         COLUMN_FREQUENCY + " = " + COLUMN_FREQUENCY + " + 1";
            db.execSQL(sql, new Object[]{cw1, cw2, cw3});
        } catch (Exception e) {
            logger.recordError("Learning NGram", e);
        }
    }

    public Map<String, Integer> getPredictionsFor(String w1, String w2) {
        Map<String, Integer> predictions = new LinkedHashMap<>();
        final String cw1 = (w1 != null) ? w1.toLowerCase().trim() : "";
        final String cw2 = (w2 != null) ? w2.toLowerCase().trim() : "";

        try (SQLiteDatabase db = getReadableDatabase();
             Cursor cursor = db.query(TABLE_NGRAMS, new String[]{COLUMN_W3, COLUMN_FREQUENCY},
                     COLUMN_W1 + "=? AND " + COLUMN_W2 + "=?", new String[]{cw1, cw2},
                     null, null, COLUMN_FREQUENCY + " DESC", "5")) {
            
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    predictions.put(cursor.getString(0), cursor.getInt(1));
                }
            }
        } catch (Exception e) {
            logger.recordError("Getting predictions", e);
        }
        return predictions;
    }

    public void removeLearnedWords(Set<String> words) {
        if (words == null || words.isEmpty()) return;
        SQLiteDatabase db = null;
        try {
            db = getWritableDatabase();
            db.beginTransaction();
            for (String word : words) {
                if (word != null) {
                    String cleanWord = word.toLowerCase().trim();
                    db.delete(TABLE_WORDS, COLUMN_WORD + " = ?", new String[]{cleanWord});
                    db.delete(TABLE_PENDING_WORDS, COLUMN_WORD + " = ?", new String[]{cleanWord});
                }
            }
            db.setTransactionSuccessful();
        } catch (Exception e) {
            logger.recordError("Removing learned words", e);
        } finally {
            if (db != null) {
                try { db.endTransaction(); } catch (Exception ignored) {}
            }
        }
    }

    public void removeWord(String word) {
        if (word == null || word.isEmpty()) return;
        try {
            SQLiteDatabase db = getWritableDatabase();
            db.delete(TABLE_WORDS, COLUMN_WORD + " = ?", new String[]{word.toLowerCase().trim()});
            // Also clean up associated NGrams if needed
            db.delete(TABLE_NGRAMS, COLUMN_W3 + " = ?", new String[]{word.toLowerCase().trim()});
            db.delete(TABLE_PENDING_WORDS, COLUMN_WORD + " = ?", new String[]{word.toLowerCase().trim()});
        } catch (Exception e) {
            logger.recordError("Removing word: " + word, e);
        }
    }

    public boolean hasLearnedWord(String word) {
        if (word == null || word.trim().isEmpty()) return false;
        String cleanWord = word.toLowerCase().trim();
        try (SQLiteDatabase db = getReadableDatabase();
             Cursor cursor = db.query(TABLE_WORDS, new String[]{COLUMN_WORD},
                     COLUMN_WORD + "=?", new String[]{cleanWord},
                     null, null, null, "1")) {
            return cursor != null && cursor.moveToFirst();
        } catch (Exception e) {
            logger.recordError("Checking learned word: " + cleanWord, e);
        }
        return false;
    }

    public int incrementPendingWordAndGetCount(String word) {
        if (word == null || word.trim().isEmpty()) return 0;
        String cleanWord = word.toLowerCase().trim();

        try {
            SQLiteDatabase db = getWritableDatabase();
            long now = System.currentTimeMillis();
            String sql = "INSERT INTO " + TABLE_PENDING_WORDS + " (" + COLUMN_WORD + ", " + COLUMN_FREQUENCY + ", " + COLUMN_LAST_UPDATED + ") " +
                    "VALUES (?, 1, ?) " +
                    "ON CONFLICT(" + COLUMN_WORD + ") DO UPDATE SET " +
                    COLUMN_FREQUENCY + " = " + COLUMN_FREQUENCY + " + 1, " +
                    COLUMN_LAST_UPDATED + " = ?";
            db.execSQL(sql, new Object[]{cleanWord, now, now});

            try (Cursor c = db.query(TABLE_PENDING_WORDS, new String[]{COLUMN_FREQUENCY},
                    COLUMN_WORD + "=?", new String[]{cleanWord},
                    null, null, null, "1")) {
                if (c != null && c.moveToFirst()) {
                    return c.getInt(0);
                }
            }
        } catch (Exception e) {
            logger.recordError("Incrementing pending word: " + cleanWord, e);
        }
        return 0;
    }

    public void clearPendingWord(String word) {
        if (word == null || word.trim().isEmpty()) return;
        String cleanWord = word.toLowerCase().trim();
        try {
            SQLiteDatabase db = getWritableDatabase();
            db.delete(TABLE_PENDING_WORDS, COLUMN_WORD + " = ?", new String[]{cleanWord});
        } catch (Exception e) {
            logger.recordError("Clearing pending word: " + cleanWord, e);
        }
    }

    public void learnCorrection(String typo, String correction) {
        if (typo == null || correction == null || typo.equals(correction)) return;
        final String cleanTypo = typo.toLowerCase().trim();
        final String cleanCorrection = correction.toLowerCase().trim();
        
        try {
            SQLiteDatabase db = getWritableDatabase();
            String sql = "INSERT INTO " + TABLE_CORRECTIONS + " (" + COLUMN_TYPO + ", " + COLUMN_CORRECTION + ", " + COLUMN_CORRECTION_COUNT + ") " +
                         "VALUES (?, ?, 1) " +
                         "ON CONFLICT(" + COLUMN_TYPO + ", " + COLUMN_CORRECTION + ") DO UPDATE SET " +
                         COLUMN_CORRECTION_COUNT + " = " + COLUMN_CORRECTION_COUNT + " + 1";
            
            db.execSQL(sql, new Object[]{cleanTypo, cleanCorrection});
        } catch (Exception e) {
            logger.recordError("Learning correction: " + cleanTypo + "->" + cleanCorrection, e);
        }
    }

    public String getCorrectionFor(String typo) {
        return getCorrectionFor(typo, 1);
    }

    public String getCorrectionFor(String typo, int minCount) {
        if (typo == null || typo.isEmpty()) return null;
        String correction = null;
        int threshold = Math.max(1, minCount);
        try (SQLiteDatabase db = getReadableDatabase();
             Cursor cursor = db.query(TABLE_CORRECTIONS, new String[]{COLUMN_CORRECTION},
                     COLUMN_TYPO + "=? AND " + COLUMN_CORRECTION_COUNT + ">=?",
                     new String[]{typo.toLowerCase().trim(), String.valueOf(threshold)},
                     null, null, COLUMN_CORRECTION_COUNT + " DESC", "1")) {
            if (cursor != null && cursor.moveToFirst()) {
                correction = cursor.getString(0);
            }
        } catch (Exception e) {
            logger.recordError("Getting correction for: " + typo, e);
        }
        return correction;
    }

    public Map<String, Long> getLearnedWords() {
        Map<String, Long> words = new HashMap<>();
        try (SQLiteDatabase db = getReadableDatabase();
             Cursor cursor = db.query(TABLE_WORDS, new String[]{COLUMN_WORD, COLUMN_FREQUENCY}, null, null, null, null, COLUMN_FREQUENCY + " DESC")) {
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    words.put(cursor.getString(0), cursor.getLong(1));
                }
            }
        } catch (Exception e) {
            logger.recordError("Getting learned words", e);
        }
        return words;
    }

    public Map<String, Integer> getLearnedWordsInt() {
        Map<String, Integer> words = new HashMap<>();
        try (SQLiteDatabase db = getReadableDatabase();
             Cursor cursor = db.query(TABLE_WORDS, new String[]{COLUMN_WORD, COLUMN_FREQUENCY}, null, null, null, null, COLUMN_FREQUENCY + " DESC")) {
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    words.put(cursor.getString(0), cursor.getInt(1));
                }
            }
        } catch (Exception e) {
            logger.recordError("Getting learned words (int)", e);
        }
        return words;
    }

    private synchronized void ensureShortcutCacheLoaded() {
        if (shortcutCacheLoaded) return;
        try (SQLiteDatabase db = getReadableDatabase();
             Cursor cursor = db.query(TABLE_SHORTCUTS, new String[]{COLUMN_SHORTCUT_KEY, COLUMN_SHORTCUT_EXPANSION},
                     null, null, null, null, null)) {
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    String key = cursor.getString(0);
                    String val = cursor.getString(1);
                    if (key != null && val != null) {
                        shortcutMemoryCache.put(key.toLowerCase().trim(), val.trim());
                    }
                }
            }
            shortcutCacheLoaded = true;
        } catch (Exception e) {
            logger.recordError("Loading shortcut cache", e);
        }
    }

    public void addShortcut(String shortcut, String expansion) {
        if (shortcut == null || expansion == null || shortcut.trim().isEmpty() || expansion.trim().isEmpty()) return;
        String cleanKey = shortcut.toLowerCase().trim();
        String cleanVal = expansion.trim();
        shortcutMemoryCache.put(cleanKey, cleanVal);
        try {
            SQLiteDatabase db = getWritableDatabase();
            String sql = "INSERT INTO " + TABLE_SHORTCUTS + " (" + COLUMN_SHORTCUT_KEY + ", " + COLUMN_SHORTCUT_EXPANSION + ") " +
                    "VALUES (?, ?) ON CONFLICT(" + COLUMN_SHORTCUT_KEY + ") DO UPDATE SET " + COLUMN_SHORTCUT_EXPANSION + " = ?";
            db.execSQL(sql, new Object[]{cleanKey, cleanVal, cleanVal});
        } catch (Exception e) {
            logger.recordError("Adding shortcut: " + shortcut, e);
        }
    }

    public String getShortcutExpansion(String shortcut) {
        if (shortcut == null || shortcut.trim().isEmpty()) return null;
        ensureShortcutCacheLoaded();
        return shortcutMemoryCache.get(shortcut.toLowerCase().trim());
    }

    public List<String> getPrefixShortcuts(String prefix, int limit) {
        List<String> list = new ArrayList<>();
        if (prefix == null || prefix.trim().isEmpty()) return list;
        ensureShortcutCacheLoaded();
        String cleanPrefix = prefix.toLowerCase().trim();
        for (Map.Entry<String, String> entry : shortcutMemoryCache.entrySet()) {
            if (entry.getKey().startsWith(cleanPrefix)) {
                String exp = entry.getValue();
                if (exp != null && !list.contains(exp)) {
                    list.add(exp);
                    if (list.size() >= limit) break;
                }
            }
        }
        return list;
    }

    public Map<String, String> getAllShortcuts() {
        ensureShortcutCacheLoaded();
        return new HashMap<>(shortcutMemoryCache);
    }

    public void removeShortcut(String shortcut) {
        if (shortcut == null || shortcut.trim().isEmpty()) return;
        String cleanKey = shortcut.toLowerCase().trim();
        shortcutMemoryCache.remove(cleanKey);
        try {
            SQLiteDatabase db = getWritableDatabase();
            db.delete(TABLE_SHORTCUTS, COLUMN_SHORTCUT_KEY + " = ?", new String[]{cleanKey});
        } catch (Exception e) {
            logger.recordError("Removing shortcut: " + shortcut, e);
        }
    }
}
