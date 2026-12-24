package com.laki.keyboard.games.stats;

import static com.laki.keyboard.ui.components.LakiLayout.MATCH;
import static com.laki.keyboard.ui.components.LakiLayout.WRAP;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;

import androidx.annotation.Nullable;

import com.laki.keyboard.ui.activity.BaseActivity;
import com.laki.keyboard.ui.components.LakiLayout;
import com.laki.keyboard.ui.components.LakiParams;
import com.laki.keyboard.ui.components.LakiText;
import com.laki.keyboard.ui.components.LakiView;

import java.util.Map;

public class StatsActivity extends BaseActivity {

    private LinearLayout container;
    private StatsManager statsManager;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        statsManager = StatsManager.getInstance();
        setupUI();
        
        showLoading(true);
        statsManager.init(this, () -> {
            showLoading(false);
            loadStats();
        });
    }

    private void setupUI() {
        // Universal LakiLayout structure to minimize LOC
        ScrollView scroll = LakiLayout.scroll(this, MATCH, MATCH);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);

        FrameLayout root = LakiLayout.add(scroll, LakiLayout.frame(this, MATCH, MATCH), MATCH, MATCH);
        container = LakiLayout.add(root, LakiLayout.vertical(this, MATCH, WRAP), MATCH, WRAP);
        LakiView.padding(container, 20, 8, 20, 40);

        progressBar = LakiLayout.add(root, new ProgressBar(this), WRAP, WRAP);
        LakiParams.gravity(progressBar, Gravity.CENTER);
        progressBar.setVisibility(View.GONE);

        setLakiContentView(scroll, "Game Statistics", "Your journey to mastery");
    }

    private void showLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        container.setAlpha(loading ? 0.0f : 1.0f);
    }

    private void loadStats() {
        container.removeAllViews();
        Map<String, GameStats> all = statsManager.getAllStats();
        
        GameStats overall = new GameStats();
        for (GameStats s : all.values()) {
            overall.totalGamesPlayed += s.totalGamesPlayed;
            overall.gamesWon += s.gamesWon;
            overall.gamesLost += s.gamesLost;
            overall.totalTimePlayed += s.totalTimePlayed;
            overall.totalScore += s.totalScore;
            overall.bestScore = Math.max(overall.bestScore, s.bestScore);
            if (overall.bestTime == 0 || (s.bestTime > 0 && s.bestTime < overall.bestTime)) overall.bestTime = s.bestTime;
        }

        addSection("GLOBAL MASTERY");
        addCard("Global Performance", overall, 0xFF6C63FF);

        addSection("WORD BOARD");
        GameStats wb = statsManager.getStats(StatsConstants.GAME_WORDBOARD);
        addCard("Total WordBoard", wb, 0xFF00B0FF);
        
        if (wb.difficultyStats != null) {
            for (Map.Entry<String, GameStats> entry : wb.difficultyStats.entrySet()) {
                String m = entry.getKey();
                int c = m.equalsIgnoreCase("Hard") ? 0xFFFF5252 : m.equalsIgnoreCase("Medium") ? 0xFFFFD740 : 0xFF69F0AE;
                addCard("WordBoard: " + m.toUpperCase(), entry.getValue(), c);
            }
        }

        addSection("AMAZING BRICK");
        addCard("Total Amazing Brick", statsManager.getStats(StatsConstants.GAME_AMAZINGBRICK), 0xFF22D3EE);
    }

    private void addSection(String title) {
        LakiLayout.add(container, LakiView.padding(LakiText.sectionTitle(this, title), 4, 24, 0, 12), MATCH, WRAP);
    }

    private void addCard(String title, GameStats stats, int color) {
        StatsCardView card = LakiLayout.add(container, new StatsCardView(this), MATCH, WRAP);
        LakiParams.margin(card, 0, 0, 0, 16);
        card.setData(title, stats, color);
    }
}
