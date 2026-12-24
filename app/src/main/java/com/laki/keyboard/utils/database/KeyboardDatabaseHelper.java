package com.laki.keyboard.utils.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.laki.keyboard.base.BaseLakiComponent;

public class KeyboardDatabaseHelper extends SQLiteOpenHelper {
    public static final String TABLE_SESSIONS = "";
    private static final String DATABASE_NAME = "keyboard_learning.db";
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_EVENTS = "typing_events";
    public static final String TABLE_WORD_FREQ = "word_frequency";
    public static final String TABLE_KEY_MISTAKES = "mistake_patterns";
    public static final String TABLE_INSIGHTS = "user_insights";

    public static final String COLUMN_ID = "id";
    public static final String COLUMN_KEY_LABEL = "key_label";
    public static final String COLUMN_TIMESTAMP = "timestamp";
    public static final String COLUMN_LATENCY = "latency";
    public static final String COLUMN_IS_RECOGNIZED = "is_recognized";

    public static final String COLUMN_WORD = "word";
    public static final String COLUMN_COUNT = "count";
    public static final String COLUMN_LAST_USED = "last_used";

    public static final String COLUMN_TYPO = "typo";
    public static final String COLUMN_CORRECTION = "correction";

    public static final String COLUMN_TYPE = "type";
    public static final String COLUMN_CONTENT = "content";
    public static final String COLUMN_UPDATED_AT = "updated_at";

    private static final BaseLakiComponent logger = new BaseLakiComponent() {};

    public KeyboardDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        try {
            // Raw typing events for rhythm and speed analysis
            db.execSQL("CREATE TABLE " + TABLE_EVENTS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_KEY_LABEL + " TEXT, " +
                    COLUMN_TIMESTAMP + " INTEGER, " +
                    COLUMN_LATENCY + " INTEGER, " + // time since last key
                    COLUMN_IS_RECOGNIZED + " INTEGER)");

            // Long-term word frequency for suggestion prioritization
            db.execSQL("CREATE TABLE " + TABLE_WORD_FREQ + " (" +
                    COLUMN_WORD + " TEXT PRIMARY KEY, " +
                    COLUMN_COUNT + " INTEGER DEFAULT 1, " +
                    COLUMN_LAST_USED + " INTEGER)");

            // Mistake patterns (typo -> correction)
            db.execSQL("CREATE TABLE " + TABLE_KEY_MISTAKES + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_TYPO + " TEXT, " +
                    COLUMN_CORRECTION + " TEXT, " +
                    COLUMN_COUNT + " INTEGER DEFAULT 1, " +
                    "UNIQUE(" + COLUMN_TYPO + ", " + COLUMN_CORRECTION + "))");

            // Stored insights to avoid constant re-calculation
            db.execSQL("CREATE TABLE " + TABLE_INSIGHTS + " (" +
                    COLUMN_TYPE + " TEXT PRIMARY KEY, " +
                    COLUMN_CONTENT + " TEXT, " +
                    COLUMN_UPDATED_AT + " INTEGER)");
        } catch (Exception e) {
            logger.recordError("Creating tables in KeyboardDatabaseHelper", e);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        try {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENTS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_WORD_FREQ);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_KEY_MISTAKES);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_INSIGHTS);
            onCreate(db);
        } catch (Exception e) {
            logger.recordError("Upgrading KeyboardDatabaseHelper", e);
        }
    }
}

