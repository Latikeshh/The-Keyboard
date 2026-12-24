package com.laki.keyboard.games.stats;

import com.google.gson.annotations.SerializedName;
import java.util.HashMap;
import java.util.Map;

public class GameStats {
    @SerializedName("played")
    public int totalGamesPlayed = 0;
    @SerializedName("won")
    public int gamesWon = 0;
    @SerializedName("lost")
    public int gamesLost = 0;
    @SerializedName("best_time")
    public long bestTime = 0; // in seconds
    @SerializedName("total_time")
    public long totalTimePlayed = 0; // in seconds
    @SerializedName("current_streak")
    public int currentStreak = 0;
    @SerializedName("best_streak")
    public int bestStreak = 0;
    
    // New fields for WordBoard specifically
    @SerializedName("best_score")
    public int bestScore = 0;
    @SerializedName("total_score")
    public long totalScore = 0;
    
    // Support for multiple difficulties/modes
    @SerializedName("difficulty_stats")
    public Map<String, GameStats> difficultyStats = new HashMap<>();

    public void update(boolean win, long timeTaken) {
        update(win, timeTaken, 0, null);
    }

    public void update(boolean win, long timeTaken, int score, String difficulty) {
        totalGamesPlayed++;
        totalTimePlayed += timeTaken;
        totalScore += score;
        
        if (score > bestScore) {
            bestScore = score;
        }
        
        if (win) {
            gamesWon++;
            currentStreak++;
            if (currentStreak > bestStreak) {
                bestStreak = currentStreak;
            }
            if (bestTime == 0 || timeTaken < bestTime) {
                bestTime = timeTaken;
            }
        } else {
            gamesLost++;
            currentStreak = 0;
        }

        if (difficulty != null) {
            GameStats subStats = difficultyStats.get(difficulty);
            if (subStats == null) {
                subStats = new GameStats();
                difficultyStats.put(difficulty, subStats);
            }
            subStats.update(win, timeTaken, score, null); // Don't recurse infinitely
        }
    }

    public void updateScoreOnly(int score) {
        if (score > bestScore) {
            bestScore = score;
        }
    }

    public long getAverageTime() {
        if (totalGamesPlayed == 0) return 0;
        return totalTimePlayed / totalGamesPlayed;
    }

    public float getWinPercentage() {
        if (totalGamesPlayed == 0) return 0f;
        return (float) gamesWon / totalGamesPlayed * 100f;
    }
}
