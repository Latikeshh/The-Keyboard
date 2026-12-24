package com.laki.keyboard.ime;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.laki.keyboard.base.BaseLakiComponent;
import com.laki.keyboard.utils.database.KeyboardDatabaseHelper;

import java.util.ArrayList;
import java.util.List;

public class KeyboardLearningEngine extends BaseLakiComponent {
    private static final String TAG = "LearningEngine";
    private final KeyboardDatabaseHelper dbHelper;

    public KeyboardLearningEngine(Context context) {
        dbHelper = new KeyboardDatabaseHelper(context.getApplicationContext());
    }

    public void analyzePatterns() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                runSafely("Analyzing typing patterns", () -> {
                    long totalKeys = countRows(KeyboardDatabaseHelper.TABLE_EVENTS);
                    if (totalKeys < 100) return; // Need more data

                    findCommonTypos();
                    calculateAvgLatency();
                    identifyFatigue();
                });
            }
        }).start();
    }

    private void findCommonTypos() {
        try (SQLiteDatabase db = dbHelper.getReadableDatabase();
             Cursor cursor = db.rawQuery("SELECT " + KeyboardDatabaseHelper.COLUMN_TYPO + ", " + 
                     KeyboardDatabaseHelper.COLUMN_CORRECTION + ", COUNT(*) as freq " +
                     "FROM " + KeyboardDatabaseHelper.TABLE_KEY_MISTAKES + " GROUP BY " + 
                     KeyboardDatabaseHelper.COLUMN_TYPO + ", " + KeyboardDatabaseHelper.COLUMN_CORRECTION + 
                     " ORDER BY freq DESC LIMIT 10", null)) {
            
            while (cursor.moveToNext()) {
                String typo = cursor.getString(0);
                String fix = cursor.getString(1);
                int freq = cursor.getInt(2);
                Log.d(TAG, "Pattern learned: " + typo + " -> " + fix + " (" + freq + " times)");
            }
        } catch (Exception e) {
            recordError("Finding common typos", e);
        }
    }

    private void calculateAvgLatency() {
        try (SQLiteDatabase db = dbHelper.getReadableDatabase();
             Cursor cursor = db.rawQuery("SELECT AVG(" + KeyboardDatabaseHelper.COLUMN_LATENCY + ") FROM " + 
                     KeyboardDatabaseHelper.TABLE_EVENTS + " WHERE " + KeyboardDatabaseHelper.COLUMN_LATENCY + " > 0", null)) {
            if (cursor.moveToFirst()) {
                double avg = cursor.getDouble(0);
                Log.d(TAG, "Average typing rhythm: " + avg + "ms");
            }
        } catch (Exception e) {
            recordError("Calculating average latency", e);
        }
    }

    private void identifyFatigue() {
        // Simple logic: if latency increases significantly in the last 100 keys compared to average
        // this could indicate fatigue or distraction.
    }

    private long countRows(String table) {
        try (SQLiteDatabase db = dbHelper.getReadableDatabase();
             Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + table, null)) {
            if (cursor.moveToFirst()) return cursor.getLong(0);
        } catch (Exception e) {
            recordError("Counting rows in " + table, e);
        }
        return 0;
    }

    public List<String> getPreferredWords() {
        List<String> words = new ArrayList<>();
        try (SQLiteDatabase db = dbHelper.getReadableDatabase();
             Cursor cursor = db.query(KeyboardDatabaseHelper.TABLE_WORD_FREQ, 
                     new String[]{KeyboardDatabaseHelper.COLUMN_WORD}, 
                     null, null, null, null, KeyboardDatabaseHelper.COLUMN_COUNT + " DESC", "15")) {
            while (cursor.moveToNext()) {
                words.add(cursor.getString(0));
            }
        } catch (Exception e) {
            recordError("Getting preferred words", e);
        }
        return words;
    }
}

