package com.laki.keyboard.managers;

import android.content.Context;
import android.content.SharedPreferences;

public class OverallShared {
    private static final String PREF_NAME = "high";
    private static OverallShared instance;
    private final SharedPreferences prefs;

    private OverallShared(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized OverallShared getInstance(Context context) {
        if (instance == null) {
            instance = new OverallShared(context);
        }
        return instance;
    }

    public String getString(String key, String defValue) {
        return prefs.getString(key, defValue);
    }

    public void putString(String key, String value) {
        prefs.edit().putString(key, value).apply();
    }

    public boolean getBoolean(String key, boolean defValue) {
        return prefs.getBoolean(key, defValue);
    }

    public void putBoolean(String key, boolean value) {
        prefs.edit().putBoolean(key, value).apply();
    }

    public int getInt(String key, int defValue) {
        return prefs.getInt(key, defValue);
    }

    public void putInt(String key, int value) {
        prefs.edit().putInt(key, value).apply();
    }

    public long getLong(String key, long defValue) {
        return prefs.getLong(key, defValue);
    }

    public void putLong(String key, long value) {
        prefs.edit().putLong(key, value).apply();
    }

    public SharedPreferences.Editor edit() {
        return prefs.edit();
    }
}



