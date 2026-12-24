package com.laki.keyboard.games.amazingbrick.effects;

import android.graphics.Color;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.laki.keyboard.games.amazingbrick.activity.AmazingBrickActivity;
import com.laki.keyboard.games.amazingbrick.model.AmazingBrickParticle;
import com.laki.keyboard.games.amazingbrick.model.AmazingBrickState;
import com.laki.keyboard.ui.components.LakiText;

import java.util.Random;

public class HighScoreNotify {
    private final AmazingBrickActivity activity;
    private final AmazingBrickState state;
    private final FrameLayout root;
    private final Random random = new Random();
    
    private boolean highscoreReached = false;
    private int originalHighscore = -1;
    private int lastScore = 0;

    public HighScoreNotify(AmazingBrickActivity activity, AmazingBrickState state, FrameLayout root) {
        this.activity = activity;
        this.state = state;
        this.root = root;
    }

    public void update() {
        if (state.status != AmazingBrickState.Status.PLAYING) {
            highscoreReached = false;
            lastScore = 0;
            originalHighscore = state.highscore;
            return;
        }

        if (state.score > lastScore) {
            onScoreIncreased(state.score);
            lastScore = state.score;
        }
    }

    private void onScoreIncreased(int newScore) {
        if (originalHighscore > 0 && newScore > originalHighscore && !highscoreReached) {
            highscoreReached = true;
            showNewBestNotification();
        }
    }

    private void showNewBestNotification() {
        activity.runOnUiThread(() -> {
            TextView tv = LakiText.bigHeader(activity, "NEW BEST!");
            tv.setTextColor(Color.parseColor("#FFD700")); // Gold
            tv.setShadowLayer(10, 0, 0, Color.BLACK);
            
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
            
            float playerScreenY = state.player.y - state.worldOffsetY;
            lp.topMargin = (int) (playerScreenY - 150);
            
            root.addView(tv, lp);

            tv.setAlpha(0);
            tv.setScaleX(0.5f);
            tv.setScaleY(0.5f);
            tv.animate()
                    .alpha(1).scaleX(1.2f).scaleY(1.2f).translationYBy(-100)
                    .setDuration(500)
                    .withEndAction(() -> {
                        tv.animate()
                                .alpha(0).translationYBy(-200).setStartDelay(1000).setDuration(800)
                                .withEndAction(() -> root.removeView(tv)).start();
                    }).start();
        });
        
        for (int i = 0; i < 50; i++) {
            float vx = (random.nextFloat() - 0.5f) * 28f;
            float vy = (random.nextFloat() - 0.5f) * 28f;
            state.particles.add(new AmazingBrickParticle(
                    state.player.x + state.player.width/2,
                    state.player.y + state.player.height/2,
                    vx, vy, 1.8f, 14, 0xFFFFD700));
        }
        state.screenShake = 30;
    }
}


