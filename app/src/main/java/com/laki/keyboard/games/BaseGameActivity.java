package com.laki.keyboard.games;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;

import com.laki.keyboard.games.dialog.core.CustomCanvasDialogBox;
import com.laki.keyboard.games.stats.StatsManager;
import com.laki.keyboard.ui.activity.BaseActivity;
import com.laki.keyboard.utils.helpers.ScreenshotUtils;

import java.util.Locale;

public abstract class BaseGameActivity extends BaseActivity {
    protected GameDatabase gameDatabase;
    protected long seconds = 0;
    protected boolean isPaused = false;
    protected int score = 0;
    
    private final Handler timerHandler = new Handler(Looper.getMainLooper());
    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isPaused && !isGameOver()) {
                seconds++;
                onTimerTick(seconds);
                saveGameProgress();
            }
            timerHandler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        gameDatabase = new GameDatabase(this);
    }

    protected void startTimer() {
        timerHandler.removeCallbacks(timerRunnable);
        timerHandler.postDelayed(timerRunnable, 1000);
    }

    protected void stopTimer() {
        timerHandler.removeCallbacks(timerRunnable);
    }

    protected String formatTime(long totalSeconds) {
        long m = totalSeconds / 60;
        long s = totalSeconds % 60;
        return String.format(Locale.US, "%02d:%02d", m, s);
    }

    protected void recordStats(boolean win) {
        StatsManager.getInstance().updateStats(this, getGameId(), win, seconds, score, getDifficulty());
    }

    protected void showGameOverDialog(String title, String gameType, boolean win) {
        isPaused = true;
        recordStats(win);
        
        CustomCanvasDialogBox.show(this, title, String.valueOf(score), formatTime(seconds), gameType, action -> {
            if ("play_again".equals(action)) {
                onPlayAgain();
            } else if ("share".equals(action)) {
                ScreenshotUtils.shareScreenshot(this, getWindow().getDecorView().getRootView(), gameType, String.valueOf(score));
            } else {
                finish();
            }
        });
    }

    protected void showPauseDialog(String gameType) {
        isPaused = true;
        CustomCanvasDialogBox.show(this, "PAUSED", String.valueOf(score), formatTime(seconds), gameType, action -> {
            if ("share".equals(action)) {
                ScreenshotUtils.shareScreenshot(this, getWindow().getDecorView().getRootView(), gameType, String.valueOf(score));
                return;
            }
            isPaused = false;
            if ("play_again".equals(action)) {
                onPlayAgain();
            } else {
                finish();
            }
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        isPaused = true;
        saveGameProgress();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!isGameOver()) {
            isPaused = false;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopTimer();
    }

    protected abstract void onTimerTick(long seconds);
    protected abstract void saveGameProgress();
    protected abstract boolean isGameOver();
    protected abstract void onPlayAgain();
    protected abstract String getGameId();
    protected String getDifficulty() { return null; }
}
