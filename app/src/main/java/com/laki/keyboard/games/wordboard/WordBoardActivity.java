package com.laki.keyboard.games.wordboard;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import com.google.gson.Gson;
import com.laki.keyboard.games.BaseGameActivity;
import com.laki.keyboard.games.dialog.config.GameDialogConfig;
import com.laki.keyboard.games.dialog.core.CustomCanvasDialogBox;
import com.laki.keyboard.games.stats.StatsConstants;
import com.laki.keyboard.utils.helpers.ScreenshotUtils;

import java.util.List;
import java.util.Locale;

public class WordBoardActivity extends BaseGameActivity implements WordSelector.OnSelectionListener {
    private WordBoardEngine engine;
    private WordSelector wordSelector;
    private WordBoardGridView gridView;
    private WordTargetView wordTargetView;
    private TextView tvCurrentWord;
    private TextView tvTimer;
    private TextView tvScore;
    private TextView tvMode;

    private String difficulty = "Easy";
    private long wordTimerSeconds = 30;
    private final Handler countdownHandler = new Handler(Looper.getMainLooper());
    private final Runnable countdownRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isPaused && !isGameOver() && (difficulty.equalsIgnoreCase("Medium") || difficulty.equalsIgnoreCase("Hard"))) {
                wordTimerSeconds--;
                updateTimerText();
                if (wordTimerSeconds <= 0) {
                    onGameOver(false);
                    return;
                }
            }
            countdownHandler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Using separate UI class for LOC reduction
        WordBoardUI ui = WordBoardUI.build(this);
        setContentView(ui.root);
        setupBackButton();

        tvCurrentWord = ui.tvCurrentWord;
        tvTimer = ui.tvTimer;
        tvScore = ui.tvScore;
        tvMode = ui.tvMode;
        gridView = ui.gridView;
        wordTargetView = ui.wordTargetView;

        difficulty = getIntent().getStringExtra("difficulty");
        if (difficulty == null) difficulty = "Easy";

        if (tvMode != null) {
            tvMode.setVisibility(View.VISIBLE);
            tvMode.setText(difficulty.toUpperCase());
        }

        String savedData = gameDatabase.loadGame(getGameId());
        if (getIntent().getBooleanExtra("resume", false) && savedData != null) {
            loadSavedGame(savedData);
        } else {
            gameDatabase.clearSave(getGameId());
            startNewGame();
        }
        
        startTimer();
        if (difficulty.equalsIgnoreCase("Medium") || difficulty.equalsIgnoreCase("Hard")) {
            startCountdown();
        }
    }

    private void startNewGame() {
        if (!difficulty.equalsIgnoreCase("Easy") && engine != null && engine.isGameOver()) {
            wordTimerSeconds = 30;
        } else {
            score = 0;
            seconds = 0;
            wordTimerSeconds = 30;
        }
        
        isPaused = false;
        tvScore.setText("Score: " + score);
        updateTimerText();

        List<String> words = WordBoardEngine.getRandomWords(this, 10);
        engine = new WordBoardEngine(10, 10, words);
        wordSelector = new WordSelector();
        wordSelector.setOnSelectionListener(this);

        gridView.setGrid(engine.getGrid(), wordSelector);
        updateFoundWords();
    }

    private void loadSavedGame(String json) {
        try {
            WordBoardState state = new Gson().fromJson(json, WordBoardState.class);
            this.seconds = state.seconds;
            this.score = state.score;
            this.difficulty = state.difficulty != null ? state.difficulty : "Easy";
            
            if (tvMode != null) tvMode.setText(difficulty.toUpperCase());

            engine = new WordBoardEngine(10, 10, state.words);
            engine.setGrid(state.grid);
            engine.setFoundWords(state.foundWords);
            
            wordSelector = new WordSelector();
            wordSelector.setOnSelectionListener(this);

            gridView.setGrid(engine.getGrid(), wordSelector);
            tvScore.setText("Score: " + score);
            updateTimerText();
            updateFoundWords();
        } catch (Exception e) {
            startNewGame();
        }
    }

    private void startCountdown() {
        countdownHandler.removeCallbacks(countdownRunnable);
        countdownHandler.postDelayed(countdownRunnable, 1000);
    }

    private void updateTimerText() {
        if (difficulty.equalsIgnoreCase("Easy")) {
            tvTimer.setText(formatTime(seconds));
        } else {
            tvTimer.setText(String.format(Locale.US, "00:%02d", wordTimerSeconds));
        }
    }

    @Override
    protected void onTimerTick(long seconds) {
        if (difficulty.equalsIgnoreCase("Easy")) {
            tvTimer.setText(formatTime(seconds));
        }
    }

    @Override
    protected void saveGameProgress() {
        if (engine == null || isGameOver()) return;
        WordBoardState state = new WordBoardState();
        state.grid = engine.getGrid();
        state.words = engine.getWordList();
        state.foundWords = engine.getFoundWords();
        state.seconds = seconds;
        state.score = score;
        state.difficulty = difficulty;
        gameDatabase.saveGame(getGameId(), new Gson().toJson(state));
    }

    @Override
    protected boolean isGameOver() {
        return engine != null && engine.isGameOver() && difficulty.equalsIgnoreCase("Easy");
    }

    private void onGameOver(boolean win) {
        isPaused = true;
        showGameOverDialog(win ? "Excellent!" : "Game Over!", getGameId(), win);
    }

    @Override
    protected void showGameOverDialog(String title, String gameType, boolean win) {
        isPaused = true;
        recordStats(win);

        String timeValue = difficulty.equalsIgnoreCase("Easy")
                ? formatTime(seconds)
                : String.format(Locale.US, "00:%02d", Math.max(0, wordTimerSeconds));
        String subtitle = win
                ? "Board cleared. Your word streak was sharp and fast."
                : "Your run ended here. Take another shot and beat this score.";
        String scoreLabel = difficulty.toUpperCase(Locale.US) + " SCORE";
        String timeLabel = difficulty.equalsIgnoreCase("Easy") ? "ELAPSED" : "TIME LEFT";

        GameDialogConfig config = GameDialogConfig.create(title, String.valueOf(score), timeValue, gameType)
                .buildUpon()
                .setSubtitle(subtitle)
                .setScoreLabel(scoreLabel)
                .setTimeLabel(timeLabel)
                .setPrimaryActionLabel(win ? "NEXT BOARD" : "TRY AGAIN")
                .setSecondaryActionLabel("EXIT")
                .build();

        CustomCanvasDialogBox.show(this, config, action -> {
            if ("play_again".equals(action)) {
                onPlayAgain();
            } else if ("share".equals(action)) {
                ScreenshotUtils.shareScreenshot(this, getWindow().getDecorView().getRootView(), "Word Board", String.valueOf(score));
            } else {
                finish();
            }
        });
    }

    @Override
    protected void onPlayAgain() {
        gameDatabase.clearSave(getGameId());
        startNewGame();
        isPaused = false;
    }

    @Override
    protected String getGameId() {
        return StatsConstants.GAME_WORDBOARD;
    }

    @Override
    protected String getDifficulty() {
        return difficulty;
    }

    @Override
    public void onSelectionChanged(String currentWord) {
        tvCurrentWord.setText(currentWord);
    }

    @Override
    public void onSelectionFinished(String finalWord, List<WordBoardCell> cells) {
        if (engine.isWordValid(finalWord)) {
            for (WordBoardCell cell : cells) cell.isFound = true;
            gridView.addFoundWord(cells);
            score += finalWord.length() * 10;
            tvScore.setText("Score: " + score);
            
            if (!difficulty.equalsIgnoreCase("Easy")) {
                wordTimerSeconds = Math.min(30, wordTimerSeconds + 5);
            }
            
            updateFoundWords();
            
            if (engine.isGameOver()) {
                if (difficulty.equalsIgnoreCase("Easy")) {
                    gameDatabase.clearSave(getGameId());
                    onGameOver(true);
                } else {
                    new Handler(Looper.getMainLooper()).postDelayed(this::startNewGame, 800);
                }
            }
        } else if (difficulty.equalsIgnoreCase("Hard") && finalWord.length() > 0) {
            onGameOver(false);
        }
        
        tvCurrentWord.setText("");
        gridView.invalidate();
    }

    private void updateFoundWords() {
        if (wordTargetView != null && engine != null) {
            wordTargetView.setWords(engine.getWordList(), engine.getFoundWords());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        countdownHandler.removeCallbacks(countdownRunnable);
    }
}
