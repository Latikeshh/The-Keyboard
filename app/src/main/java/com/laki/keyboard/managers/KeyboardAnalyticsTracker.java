package com.laki.keyboard.managers;

import android.content.Context;
import android.content.SharedPreferences;

import com.laki.keyboard.base.BaseLakiComponent;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class KeyboardAnalyticsTracker extends BaseLakiComponent {
    private static final String TAG = "KeyboardAnalytics";
    private static final String PREF_NAME = "keyboard_analytics_v2";
    private static KeyboardAnalyticsTracker instance;
    private final SharedPreferences prefs;

    // Session-based state
    private long sessionStartTime = 0;
    private long lastKeyPressTime = 0;
    private int sessionKeys = 0;
    private final List<Long> sessionIntervals = new ArrayList<>();

    // Keys for SharedPreferences
    private static final String KEY_TOTAL_KEYS = "total_keys";
    private static final String KEY_TOTAL_WORDS = "total_words";
    private static final String KEY_BACKSPACE_COUNT = "backspace_count";
    private static final String KEY_CORRECTIONS = "corrections_count";
    private static final String KEY_USAGE_TIME = "usage_time_ms";
    private static final String KEY_UNINTERPRETED = "uninterpreted_keys";
    private static final String KEY_HESITATION = "hesitation_count";
    private static final String KEY_RAPID_PRESS = "rapid_press_count";
    private static final String KEY_LONGEST_SESSION = "longest_session_ms";
    private static final String KEY_WORD_FREQ = "word_freq";
    private static final String KEY_LETTER_FREQ = "letter_freq";
    private static final String KEY_MISTYPED_KEYS = "mistyped_keys";
    private static final String KEY_DAILY_STATS = "daily_stats";
    private static final String KEY_HOURLY_STATS_PREFIX = "hourly_stats_"; // Format: hourly_stats_yyyy-MM-dd

    private final java.util.concurrent.ExecutorService asyncExecutor = java.util.concurrent.Executors.newSingleThreadExecutor();

    private KeyboardAnalyticsTracker(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new KeyboardAnalyticsTracker(context.getApplicationContext());
        }
    }

    public static KeyboardAnalyticsTracker getInstance() {
        return instance;
    }

    public void onStartInput() {
        asyncExecutor.execute(() -> {
            sessionStartTime = System.currentTimeMillis();
            lastKeyPressTime = sessionStartTime;
            sessionKeys = 0;
            sessionIntervals.clear();
            incrementDailySessionCount();
        });
    }

    public void onFinishInput() {
        asyncExecutor.execute(() -> {
            if (sessionStartTime == 0) return;
            long duration = System.currentTimeMillis() - sessionStartTime;
            addLong(KEY_USAGE_TIME, duration);
            
            long longest = prefs.getLong(KEY_LONGEST_SESSION, 0);
            if (duration > longest) {
                prefs.edit().putLong(KEY_LONGEST_SESSION, duration).apply();
            }
            sessionStartTime = 0;
        });
    }

    public void recordKeyPress(String label) {
        asyncExecutor.execute(() -> {
            long now = System.currentTimeMillis();
            addLong(KEY_TOTAL_KEYS, 1);
            sessionKeys++;

            if (lastKeyPressTime > 0) {
                long diff = now - lastKeyPressTime;
                sessionIntervals.add(diff);
                
                // Detection: Hesitation (> 1.5s)
                if (diff > 1500) addLong(KEY_HESITATION, 1);
                
                // Detection: Rapid repeated press (< 100ms)
                if (diff < 100) addLong(KEY_RAPID_PRESS, 1);
            }

            if (label != null && label.length() == 1) {
                String cleanLabel = label.trim();
                if (!cleanLabel.isEmpty()) {
                    updateFrequencyMap(KEY_LETTER_FREQ, cleanLabel.toLowerCase());
                }
            } else if (label == null || label.isEmpty()) {
                addLong(KEY_UNINTERPRETED, 1);
            }

            updateDailyActivity();
            updateHourlyActivity();
            lastKeyPressTime = now;
        });
    }

    public void recordBackspace() {
        asyncExecutor.execute(() -> addLong(KEY_BACKSPACE_COUNT, 1));
    }

    public void recordWord(String word) {
        if (word == null || word.trim().isEmpty()) return;
        asyncExecutor.execute(() -> {
            addLong(KEY_TOTAL_WORDS, 1);
            updateFrequencyMap(KEY_WORD_FREQ, word.toLowerCase().trim());
        });
    }

    public void recordCorrection(String typo, String fixed) {
        asyncExecutor.execute(() -> {
            addLong(KEY_CORRECTIONS, 1);
            if (typo != null && !typo.isEmpty()) {
                String charKey = typo.substring(0, 1).toLowerCase();
                updateFrequencyMap(KEY_MISTYPED_KEYS, charKey);
            }
        });
    }

    private void addLong(String key, long val) {
        prefs.edit().putLong(key, prefs.getLong(key, 0) + val).apply();
    }

    private void updateFrequencyMap(String prefKey, String item) {
        runSafely("Updating frequency map for " + prefKey, () -> {
            JSONObject obj = new JSONObject(prefs.getString(prefKey, "{}"));
            obj.put(item, obj.optInt(item, 0) + 1);
            prefs.edit().putString(prefKey, obj.toString()).apply();
        });
    }

    private void updateDailyActivity() {
        runSafely("Updating daily activity", () -> {
            String date = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
            JSONObject obj = new JSONObject(prefs.getString(KEY_DAILY_STATS, "{}"));
            obj.put(date, obj.optInt(date, 0) + 1);
            prefs.edit().putString(KEY_DAILY_STATS, obj.toString()).apply();
        });
    }

    private void updateHourlyActivity() {
        runSafely("Updating hourly activity", () -> {
            String date = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
            String hour = new SimpleDateFormat("HH", Locale.US).format(new Date());
            String prefKey = KEY_HOURLY_STATS_PREFIX + date;
            
            JSONObject obj = new JSONObject(prefs.getString(prefKey, "{}"));
            obj.put(hour, obj.optInt(hour, 0) + 1);
            prefs.edit().putString(prefKey, obj.toString()).apply();
        });
    }

    private void incrementDailySessionCount() {
        String key = "sessions_" + new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        addLong(key, 1);
    }

    // Helper methods for Dashboard
    public long getTotalKeys() { return prefs.getLong(KEY_TOTAL_KEYS, 0); }
    public long getTotalWords() { return prefs.getLong(KEY_TOTAL_WORDS, 0); }
    public long getCorrections() { return prefs.getLong(KEY_CORRECTIONS, 0); }
    public long getUsageMinutes() { return prefs.getLong(KEY_USAGE_TIME, 0) / 60000; }
    public int getWpm() {
        long mins = getUsageMinutes();
        return mins > 0 ? (int)(getTotalWords() / mins) : 0;
    }
    public float getAccuracy() {
        long total = getTotalKeys();
        if (total == 0) return 100;
        return Math.max(0, (1.0f - (float)prefs.getLong(KEY_BACKSPACE_COUNT, 0) / total) * 100);
    }

    public Map<String, Integer> getTopWords(int limit) { return getTopItems(KEY_WORD_FREQ, limit); }
    public Map<String, Integer> getTopLetters(int limit) { return getTopItems(KEY_LETTER_FREQ, limit); }
    public Map<String, Integer> getMistypedLetters(int limit) { return getTopItems(KEY_MISTYPED_KEYS, limit); }

    public Map<String, Integer> getAllLearnedWords() {
        Map<String, Integer> map = new HashMap<>();
        try {
            JSONObject obj = new JSONObject(prefs.getString(KEY_WORD_FREQ, "{}"));
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                if (k != null && !k.trim().isEmpty()) {
                    map.put(k, obj.getInt(k));
                }
            }
        } catch (Exception e) {
            recordError("Getting all learned words", e);
        }
        return map;
    }

    public Map<String, Integer> getDailyActivity() {
        Map<String, Integer> map = new TreeMap<>();
        try {
            JSONObject obj = new JSONObject(prefs.getString(KEY_DAILY_STATS, "{}"));
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                map.put(k, obj.getInt(k));
            }
        } catch (Exception e) {
            recordError("Getting daily activity", e);
        }
        return map;
    }

    public int[] getHourlyActivity() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        return getHourlyActivityForDate(today);
    }

    public int[] getYesterdayHourlyActivity() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, -1);
        String yesterday = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.getTime());
        return getHourlyActivityForDate(yesterday);
    }

    private int[] getHourlyActivityForDate(String date) {
        int[] hours = new int[24];
        try {
            String prefKey = KEY_HOURLY_STATS_PREFIX + date;
            JSONObject obj = new JSONObject(prefs.getString(prefKey, "{}"));
            for (int i = 0; i < 24; i++) {
                String key = String.format(Locale.US, "%02d", i);
                hours[i] = obj.optInt(key, 0);
            }
        } catch (Exception e) {
            recordError("Getting hourly activity for " + date, e);
        }
        return hours;
    }

    private Map<String, Integer> getTopItems(String prefKey, int limit) {
        Map<String, Integer> map = new HashMap<>();
        try {
            JSONObject obj = new JSONObject(prefs.getString(prefKey, "{}"));
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                if (k == null || k.trim().isEmpty()) continue;
                map.put(k, obj.getInt(k));
            }
        } catch (Exception e) {
            recordError("Getting top items for " + prefKey, e);
        }
        List<Map.Entry<String, Integer>> list = new ArrayList<>(map.entrySet());
        list.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        Map<String, Integer> result = new LinkedHashMap<>();
        for (int i = 0; i < Math.min(limit, list.size()); i++) result.put(list.get(i).getKey(), list.get(i).getValue());
        return result;
    }

    public long getHesitation() { return prefs.getLong(KEY_HESITATION, 0); }
    public long getBackspaceCount() { return prefs.getLong(KEY_BACKSPACE_COUNT, 0); }
    public long getRapidPressCount() { return prefs.getLong(KEY_RAPID_PRESS, 0); }
    public long getLongestSession() { return prefs.getLong(KEY_LONGEST_SESSION, 0); }

    public void recordKeyPress(String label, boolean ignored) {
        recordKeyPress(label);
    }

    public void startSession() {
        onStartInput();
    }

    public void endSession(int keys, int corrections) {
        onFinishInput();
    }
}



