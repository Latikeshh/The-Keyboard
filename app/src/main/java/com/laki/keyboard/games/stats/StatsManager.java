package com.laki.keyboard.games.stats;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class StatsManager {
    private static StatsManager instance;
    private final StatsRepository repository;
    private Map<String, GameStats> statistics = new HashMap<>();
    private boolean isLoaded = false;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface InitCallback {
        void onInitialized();
    }

    private StatsManager() {
        repository = new StatsRepository();
    }

    public static synchronized StatsManager getInstance() {
        if (instance == null) {
            instance = new StatsManager();
        }
        return instance;
    }

    public void init(Context context) {
        init(context, null);
    }

    public void init(Context context, InitCallback callback) {
        if (isLoaded) {
            if (callback != null) callback.onInitialized();
            return;
        }
        repository.loadStats(context, stats -> {
            if (stats != null) {
                statistics = stats;
                cleanupRemovedGames(context);
            }
            isLoaded = true;
            if (callback != null) {
                mainHandler.post(callback::onInitialized);
            }
        });
    }

    private void cleanupRemovedGames(Context context) {
        boolean changed = false;
        List<String> supported = Arrays.asList(StatsConstants.SUPPORTED_GAMES);
        Iterator<Map.Entry<String, GameStats>> it = statistics.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, GameStats> entry = it.next();
            if (!supported.contains(entry.getKey())) {
                it.remove();
                changed = true;
            }
        }
        if (changed) {
            repository.saveStats(context, statistics);
        }
    }

    public synchronized void updateStats(Context context, String gameType, boolean win, long timeTaken) {
        updateStats(context, gameType, win, timeTaken, 0, null);
    }

    public synchronized void updateStats(Context context, String gameType, boolean win, long timeTaken, int score, String difficulty) {
        GameStats stats = statistics.get(gameType);
        if (stats == null) {
            stats = new GameStats();
            statistics.put(gameType, stats);
        }
        stats.update(win, timeTaken, score, difficulty);
        repository.saveStats(context, statistics);
    }

    public synchronized void updateScoreOnly(Context context, String gameType, int score) {
        GameStats stats = statistics.get(gameType);
        if (stats == null) {
            stats = new GameStats();
            statistics.put(gameType, stats);
        }
        stats.updateScoreOnly(score);
        repository.saveStats(context, statistics);
    }

    public GameStats getStats(String gameType) {
        return statistics.getOrDefault(gameType, new GameStats());
    }
    
    public Map<String, GameStats> getAllStats() {
        return new HashMap<>(statistics);
    }
}
