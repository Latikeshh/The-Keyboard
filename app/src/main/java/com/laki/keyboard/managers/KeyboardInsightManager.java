package com.laki.keyboard.managers;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.laki.keyboard.base.BaseLakiComponent;
import com.laki.keyboard.utils.database.KeyboardDatabaseHelper;

import java.util.ArrayList;
import java.util.List;

public class KeyboardInsightManager extends BaseLakiComponent {
    private final KeyboardDatabaseHelper dbHelper;

    public KeyboardInsightManager(Context context) {
        dbHelper = new KeyboardDatabaseHelper(context.getApplicationContext());
    }

    public List<String> generateInsights() {
        List<String> insights = new ArrayList<>();
        
        try {
            String peakTime = getPeakTypingTime();
            if (peakTime != null) {
                insights.add("You type fastest around " + peakTime + ".");
            }

            String commonMistake = getMostCommonMistake();
            if (commonMistake != null) {
                insights.add("You often type '" + commonMistake + "' instead of the intended word.");
            }

            float accuracy = getRecentAccuracy();
            if (accuracy > 0.95) {
                insights.add("Your typing accuracy is excellent this week!");
            } else if (accuracy < 0.8) {
                insights.add("You've been making more mistakes lately. Consider slowing down.");
            }
        } catch (Exception e) {
            recordError("Generating keyboard insights", e);
        }

        return insights;
    }

    private String getPeakTypingTime() {
        try (SQLiteDatabase db = dbHelper.getReadableDatabase();
             Cursor cursor = db.rawQuery("SELECT strftime('%H', " + KeyboardDatabaseHelper.COLUMN_TIMESTAMP + 
                     "/1000, 'unixepoch') as hour, COUNT(*) as count FROM " + 
                     KeyboardDatabaseHelper.TABLE_EVENTS + " GROUP BY hour ORDER BY count DESC LIMIT 1", null)) {
            if (cursor.moveToFirst()) {
                int hour = cursor.getInt(0);
                return hour + ":00";
            }
        } catch (Exception e) {
            recordError("Getting peak typing time", e);
        }
        return null;
    }

    private String getMostCommonMistake() {
        try (SQLiteDatabase db = dbHelper.getReadableDatabase();
             Cursor cursor = db.rawQuery("SELECT " + KeyboardDatabaseHelper.COLUMN_TYPO + 
                     " FROM " + KeyboardDatabaseHelper.TABLE_KEY_MISTAKES + 
                     " GROUP BY " + KeyboardDatabaseHelper.COLUMN_TYPO + 
                     " ORDER BY COUNT(*) DESC LIMIT 1", null)) {
            if (cursor.moveToFirst()) return cursor.getString(0);
        } catch (Exception e) {
            recordError("Getting most common mistake", e);
        }
        return null;
    }

    private float getRecentAccuracy() {
        try (SQLiteDatabase db = dbHelper.getReadableDatabase();
             Cursor cursor = db.rawQuery("SELECT AVG(accuracy) FROM " + KeyboardDatabaseHelper.TABLE_SESSIONS, null)) {
            if (cursor.moveToFirst()) return cursor.getFloat(0);
        } catch (Exception e) {
            recordError("Calculating recent accuracy", e);
        }
        return 0;
    }
}



