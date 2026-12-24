package com.laki.keyboard.utils.database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class PhoneNoDatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "phone_numbers.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_PHONES = "phone_numbers";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_PHONE_TEXT = "phone_text";
    public static final String COLUMN_FREQUENCY = "frequency";

    private static PhoneNoDatabaseHelper instance;

    public static synchronized PhoneNoDatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new PhoneNoDatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private PhoneNoDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_PHONES + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_PHONE_TEXT + " TEXT UNIQUE NOT NULL, " +
                COLUMN_FREQUENCY + " INTEGER DEFAULT 1)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // No upgrades yet
    }

    public void insertPhone(String phone) {
        if (phone == null || phone.isEmpty()) return;
        SQLiteDatabase db = getWritableDatabase();
        String cleanPhone = phone.trim();
        
        String sql = "INSERT INTO " + TABLE_PHONES + " (" + COLUMN_PHONE_TEXT + ", " + COLUMN_FREQUENCY + ") " +
                     "VALUES (?, 1) " +
                     "ON CONFLICT(" + COLUMN_PHONE_TEXT + ") DO UPDATE SET " +
                     COLUMN_FREQUENCY + " = " + COLUMN_FREQUENCY + " + 1";
        db.execSQL(sql, new Object[]{cleanPhone});
    }

    public List<String> getPhonesByPrefix(String prefix) {
        List<String> phones = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String selection = COLUMN_PHONE_TEXT + " LIKE ?";
        String[] selectionArgs = new String[]{prefix.trim() + "%"};
        
        Cursor cursor = db.query(TABLE_PHONES, new String[]{COLUMN_PHONE_TEXT}, 
                selection, selectionArgs, null, null, COLUMN_FREQUENCY + " DESC", "5");

        if (cursor != null) {
            while (cursor.moveToNext()) {
                phones.add(cursor.getString(0));
            }
            cursor.close();
        }
        return phones;
    }

    public List<String> getMostFrequentPhones(int limit) {
        List<String> phones = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_PHONES, new String[]{COLUMN_PHONE_TEXT}, 
                null, null, null, null, COLUMN_FREQUENCY + " DESC", String.valueOf(limit));

        if (cursor != null) {
            while (cursor.moveToNext()) {
                phones.add(cursor.getString(0));
            }
            cursor.close();
        }
        return phones;
    }

    public void deletePhone(String phone) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_PHONES, COLUMN_PHONE_TEXT + " = ?", new String[]{phone.trim()});
    }
}

