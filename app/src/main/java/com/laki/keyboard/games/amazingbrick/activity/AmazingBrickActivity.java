package com.laki.keyboard.games.amazingbrick.activity;

import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.activity.OnBackPressedCallback;

import com.laki.keyboard.games.BaseGameActivity;
import com.laki.keyboard.games.amazingbrick.effects.Achievement;
import com.laki.keyboard.games.amazingbrick.effects.HighScoreNotify;
import com.laki.keyboard.games.amazingbrick.effects.MilestoneScore;
import com.laki.keyboard.games.amazingbrick.engine.AmazingBrickEngine;
import com.laki.keyboard.games.amazingbrick.features.ShieldFeature;
import com.laki.keyboard.games.amazingbrick.model.AmazingBrickState;
import com.laki.keyboard.games.amazingbrick.modes.GameMode;
import com.laki.keyboard.games.amazingbrick.systems.AmazingBrickPhysics;
import com.laki.keyboard.games.amazingbrick.ui.AmazingBrickMenuView;
import com.laki.keyboard.games.amazingbrick.ui.AmazingBrickModeMenuView;
import com.laki.keyboard.games.amazingbrick.ui.AmazingBrickView;
import com.laki.keyboard.games.dialog.config.GameDialogConfig;
import com.laki.keyboard.games.dialog.core.CustomCanvasDialogBox;
import com.laki.keyboard.games.stats.GameStats;
import com.laki.keyboard.games.stats.StatsConstants;
import com.laki.keyboard.games.stats.StatsManager;
import com.laki.keyboard.utils.helpers.ScreenshotUtils;

public class AmazingBrickActivity extends BaseGameActivity {
    private FrameLayout root;
    private AmazingBrickView gameView;
    private AmazingBrickMenuView menuView;
    private AmazingBrickModeMenuView modeMenuView;
    private AmazingBrickState gameState;
    private AmazingBrickEngine gameEngine;
    private AmazingBrickPhysics gamePhysics;
    private SharedPreferences prefs;
    private HighScoreNotify highScoreNotify;
    private MilestoneScore milestoneScore;
    private ShieldFeature shieldFeature;
    private Achievement achievement;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("AmazingBrickPrefs", MODE_PRIVATE);
        gameState = new AmazingBrickState();
        // Load persistent data
        gameState.playerColor = prefs.getInt("playerColor", Color.BLACK);
        gamePhysics = new AmazingBrickPhysics();
        gameEngine = new AmazingBrickEngine(gameState, gamePhysics);
        // Initialize Views
        gameView = new AmazingBrickView(this);
        gameView.setState(gameState);
        gameView.setVisibility(View.GONE);
        menuView = new AmazingBrickMenuView(this);
        menuView.setSelectedColor(gameState.playerColor);
        modeMenuView = new AmazingBrickModeMenuView(this);
        modeMenuView.setVisibility(View.GONE);
        StatsManager.getInstance().init(this, () -> {
            GameStats stats = StatsManager.getInstance().getStats(StatsConstants.GAME_AMAZINGBRICK);
            gameState.highscore = stats.bestScore;
            menuView.setHighscore(gameState.highscore);
        });
        root = new FrameLayout(this);
        root.setBackgroundColor(Color.WHITE);
        root.addView(gameView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(menuView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(modeMenuView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);
        // Initialize Effects and Features
        highScoreNotify = new HighScoreNotify(this, gameState, root);
        milestoneScore = new MilestoneScore(this, gameState, root);
        shieldFeature = new ShieldFeature(this, gameState, root);
        achievement = new Achievement(this, gameState, root);
        // Main Menu Listener
        menuView.setListener(new AmazingBrickMenuView.OnMenuListener() {
            @Override
            public void onOpenModeMenu() {
                switchToModeMenu();
            }
            @Override
            public void onColorSelected(int color) {
                gameState.playerColor = color;
                prefs.edit().putInt("playerColor", color).apply();
            }
        });
        // Mode Menu Listener
        modeMenuView.setListener(new AmazingBrickModeMenuView.OnModeSelectedListener() {
            @Override
            public void onModeSelected(GameMode mode) {
                gameState.gameMode = mode;
                switchToGame();
            }
            @Override
            public void onBack() {
                switchToMenu();
            }
        });
        // Gameplay Touch Listener
        gameView.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                if (gameState.status == AmazingBrickState.Status.START) {
                    startTimer();
                }
                gameEngine.onTap(event.getX(), gameView.getWidth());
                return true;
            }
            return false;
        });

        gameEngine.setOnGameEventListener(new AmazingBrickEngine.OnGameEventListener() {
            @Override
            public void onUpdate() {
                highScoreNotify.update();
                milestoneScore.update();
                shieldFeature.update();
                achievement.update();
                gameView.invalidate();
            }

            @Override
            public void onGameOver(int score) {
                AmazingBrickActivity.this.score = score;
                
                // Only update the score, don't count the game as played
                StatsManager.getInstance().updateScoreOnly(
                    AmazingBrickActivity.this, 
                    StatsConstants.GAME_AMAZINGBRICK, 
                    score
                );

                GameStats stats = StatsManager.getInstance().getStats(StatsConstants.GAME_AMAZINGBRICK);
                gameState.highscore = stats.bestScore;
                menuView.setHighscore(gameState.highscore);

                runOnUiThread(() -> showGameOverDialog("CRASHED!", "AmazingBrick", false));
            }
        });

        // Modern Back Press Handling
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (modeMenuView.getVisibility() == View.VISIBLE) {
                    switchToMenu();
                } else if (gameState.status != AmazingBrickState.Status.MENU) {
                    switchToMenu();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void switchToModeMenu() {
        menuView.setVisibility(View.GONE);
        modeMenuView.setVisibility(View.VISIBLE);
        gameView.setVisibility(View.GONE);
    }

    private void switchToGame() {
        menuView.setVisibility(View.GONE);
        modeMenuView.setVisibility(View.GONE);
        gameView.setVisibility(View.VISIBLE);
        
        // Wait for layout to ensure width/height are available
        gameView.post(() -> {
            int width = gameView.getWidth();
            int height = gameView.getHeight();
            if (width > 0 && height > 0) {
                gamePhysics.setScreenSize(width, height);
                gameState.reset();
                gameState.status = AmazingBrickState.Status.START;
                resetGamePosition(width, height);
                gameEngine.start();
            }
        });
    }

    private void switchToMenu() {
        modeMenuView.setVisibility(View.GONE);
        gameView.setVisibility(View.GONE);
        menuView.setVisibility(View.VISIBLE);
        gameState.status = AmazingBrickState.Status.MENU;
        gameEngine.stop();
    }

    private void resetGamePosition(int width, int height) {
        gameState.player.reset(); // Clear velocities and trail
        gameState.player.x = width / 2f - gameState.player.width / 2f;
        gameState.player.y = height * 0.72f;
        gameState.worldOffsetY = 0;
        gameState.targetWorldOffsetY = 0;
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (gameState.status == AmazingBrickState.Status.PLAYING) {
            gameEngine.start();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        gameEngine.stop();
    }

    @Override
    protected void onTimerTick(long seconds) {
    }

    @Override
    protected void saveGameProgress() {
    }

    @Override
    protected boolean isGameOver() {
        return gameState.status == AmazingBrickState.Status.GAME_OVER;
    }

    @Override
    protected void onPlayAgain() {
        seconds = 0;
        gameState.reset();
        gameState.status = AmazingBrickState.Status.START;
        resetGamePosition(gameView.getWidth(), gameView.getHeight());
        isPaused = false;
        gameEngine.start();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_DEL) { // Handling Backspace
            if (gameState.status != AmazingBrickState.Status.MENU) {
                switchToMenu();
                return true;
            }
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void recordStats(boolean win) {
        // Override to stop counting games played, only update high score
        StatsManager.getInstance().updateScoreOnly(this, getGameId(), score);
    }

    @Override
    protected void showGameOverDialog(String title, String gameType, boolean win) {
        isPaused = true;
        recordStats(win);

        String subtitle = score >= gameState.highscore
                ? "New personal best. The tower is yours."
                : "Sharp run. Launch again and climb past your best.";

        GameDialogConfig config = GameDialogConfig.create(title, String.valueOf(score), formatTime(seconds), gameType)
                .buildUpon()
                .setSubtitle(subtitle)
                .setScoreLabel("HEIGHT")
                .setTimeLabel("SURVIVED")
                .setPrimaryActionLabel("FLY AGAIN")
                .setSecondaryActionLabel("MENU")
                .setAccentColor(0xFF22D3EE)
                .setAccentColorDark(0xFF0E7490)
                .setSurfaceColor(0xFF08161A)
                .setSurfaceHighlightColor(0xFF13313A)
                .setOutlineColor(0x7A67E8F9)
                .setBackgroundGlowColor(0x4422D3EE)
                .build();

        CustomCanvasDialogBox.show(this, config, action -> {
            if ("play_again".equals(action)) {
                onPlayAgain();
            } else if ("share".equals(action)) {
                ScreenshotUtils.shareScreenshot(this, gameView, "Amazing Brick", String.valueOf(score));
            } else {
                switchToMenu();
            }
        });
    }

    @Override
    protected String getGameId() {
        return StatsConstants.GAME_AMAZINGBRICK;
    }
}
