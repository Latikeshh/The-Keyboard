package com.laki.keyboard.managers;

import android.content.Context;
import android.content.SharedPreferences;

import com.laki.keyboard.base.BaseLakiComponent;
import com.laki.keyboard.core.SymSpellSingleton;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Manages keyboard statistics. Word frequencies are persisted in UserDictionaryDatabase
 * while session-specific stats (corrections, usage time) are in SharedPreferences.
 */
public class StatsManager extends BaseLakiComponent {
    private static StatsManager instance;
    private final SharedPreferences prefs;
    private final UserDictionaryDatabase dictionaryDb;
    private final Map<String, Integer> letterFrequency = new HashMap<>();
    private int correctionsCount = 0;
    private long totalUsageTimeMs = 0;
    private long lastStartTime = 0;

    private StatsManager(Context context) {
        prefs = context.getSharedPreferences("laki_stats", Context.MODE_PRIVATE);
        dictionaryDb = UserDictionaryDatabase.getInstance(context);
        loadStats();
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new StatsManager(context);
        }
    }

    public static StatsManager getInstance() {
        return instance;
    }
    /**
     * Records a word. Now uses the centralized SQLite database for persistence.
     */
    public synchronized void recordWord(String word) {
        runSafely("Recording word: " + word, () -> {
            if (word == null || word.trim().isEmpty()) return;
            String cleanWord = word.toLowerCase().trim();
            // Persist in SQLite
            dictionaryDb.learnWord(cleanWord);
            // Update SymSpell if it's ready
            if (SymSpellSingleton.isReady()) {
                SymSpellSingleton.learnWord(cleanWord);
            }
        });
    }

    public synchronized void recordKeyPress(String label) {
        if (label == null || label.length() != 1) return;
        String letter = label.toLowerCase();
        if (Character.isLetter(letter.charAt(0))) {
            letterFrequency.put(letter, letterFrequency.getOrDefault(letter, 0) + 1);
            // Removed saveStats() from here to prevent UI lag on every key press.
            // Stats will be saved at the end of the session.
        }
    }
    
    public synchronized void recordCorrection() {
        correctionsCount++;
        // Removed saveStats() from here to prevent UI lag.
    }

    public synchronized void startUsageSession() {
        lastStartTime = System.currentTimeMillis();
    }

    public synchronized void endUsageSession() {
        if (lastStartTime > 0) {
            totalUsageTimeMs += (System.currentTimeMillis() - lastStartTime);
            lastStartTime = 0;
            saveStats();
        }
    }

    private void saveStats() {
        runSafely("Saving stats to prefs", () -> {
            JSONObject stats = new JSONObject();
            JSONObject letters = new JSONObject();
            for (Map.Entry<String, Integer> entry : letterFrequency.entrySet()) {
                letters.put(entry.getKey(), entry.getValue());
            }
            stats.put("letters", letters);
            stats.put("corrections", correctionsCount);
            stats.put("usage_time", totalUsageTimeMs);

            prefs.edit().putString("data", stats.toString()).apply();
        });
    }

    private void loadStats() {
        runSafely("Loading stats from prefs", () -> {
            String data = prefs.getString("data", null);
            if (data == null) return;

            JSONObject stats = new JSONObject(data);
            JSONObject letters = stats.optJSONObject("letters");
            if (letters != null) {
                Iterator<String> keys = letters.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    letterFrequency.put(key, letters.getInt(key));
                }
            }
            correctionsCount = stats.optInt("corrections", 0);
            totalUsageTimeMs = stats.optLong("usage_time", 0);
        });
    }
}



