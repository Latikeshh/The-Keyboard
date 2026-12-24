package com.laki.keyboard.utils.database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class EmailDatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "email_dictionary.db";
    private static final int DATABASE_VERSION = 2; // Incremented for frequency column

    public static final String TABLE_EMAILS = "emails";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_EMAIL_TEXT = "email_text";
    public static final String COLUMN_FREQUENCY = "frequency";

    private static EmailDatabaseHelper instance;

    public static synchronized EmailDatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new EmailDatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private EmailDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_EMAILS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_EMAIL_TEXT + " TEXT UNIQUE NOT NULL, " +
                COLUMN_FREQUENCY + " INTEGER DEFAULT 1)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_EMAILS + " ADD COLUMN " + COLUMN_FREQUENCY + " INTEGER DEFAULT 1");
        }
    }

    public void insertEmail(String email) {
        SQLiteDatabase db = getWritableDatabase();
        String cleanEmail = email.toLowerCase().trim();
        
        // Upsert logic: Increment frequency if exists, otherwise insert
        String sql = "INSERT INTO " + TABLE_EMAILS + " (" + COLUMN_EMAIL_TEXT + ", " + COLUMN_FREQUENCY + ") " +
                     "VALUES (?, 1) " +
                     "ON CONFLICT(" + COLUMN_EMAIL_TEXT + ") DO UPDATE SET " +
                     COLUMN_FREQUENCY + " = " + COLUMN_FREQUENCY + " + 1";
        db.execSQL(sql, new Object[]{cleanEmail});
    }

    public List<String> getEmailsByPrefix(String prefix) {
        List<String> emails = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String selection = COLUMN_EMAIL_TEXT + " LIKE ?";
        String[] selectionArgs = new String[]{prefix.toLowerCase().trim() + "%"};
        
        // Sort by frequency to show most used emails first
        Cursor cursor = db.query(TABLE_EMAILS, new String[]{COLUMN_EMAIL_TEXT}, 
                selection, selectionArgs, null, null, COLUMN_FREQUENCY + " DESC", "5");

        if (cursor != null) {
            while (cursor.moveToNext()) {
                emails.add(cursor.getString(0));
            }
            cursor.close();
        }
        return emails;
    }

    public List<String> getMostFrequentEmails(int limit) {
        List<String> emails = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_EMAILS, new String[]{COLUMN_EMAIL_TEXT}, 
                null, null, null, null, COLUMN_FREQUENCY + " DESC", String.valueOf(limit));

        if (cursor != null) {
            while (cursor.moveToNext()) {
                emails.add(cursor.getString(0));
            }
            cursor.close();
        }
        return emails;
    }

    public void deleteEmail(String email) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_EMAILS, COLUMN_EMAIL_TEXT + " = ?", new String[]{email.toLowerCase().trim()});
    }
}

