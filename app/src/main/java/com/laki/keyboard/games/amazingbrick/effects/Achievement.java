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

public class Achievement {
    private final AmazingBrickActivity activity;
    private final AmazingBrickState state;
    private final FrameLayout root;
    private final Random random = new Random();
    private int nextMilestone = 10;
    private int lastScore = 0;

    public Achievement(AmazingBrickActivity activity, AmazingBrickState state, FrameLayout root) {
        this.activity = activity;
        this.state = state;
        this.root = root;
    }

    public void update() {
        if (state.status != AmazingBrickState.Status.PLAYING && state.status != AmazingBrickState.Status.START) {
            nextMilestone = 10;
            lastScore = 0;
            return;
        }

        if (state.score > lastScore) {
            lastScore = state.score;
            if (lastScore >= nextMilestone) {
                showAchievement(nextMilestone);
                // Progression: 10, 20, 40, 80, 160...
                nextMilestone *= 2;
            }
        }
    }

    private void showAchievement(int score) {
        activity.runOnUiThread(() -> {
            TextView tv = LakiText.bigHeader(activity, "GOAL: " + score);
            tv.setTextColor(Color.parseColor("#FFD700")); // Gold
            tv.setShadowLayer(15, 0, 0, Color.BLACK);
            
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
            
            // Calculate screen Y position of the player
            float playerScreenY = state.player.y - state.worldOffsetY;
            // Position it above the player's head
            lp.topMargin = (int) (playerScreenY - 180);
            root.addView(tv, lp);

            // Animate: Pop up, stay, then fade out while moving up
            tv.setAlpha(0);
            tv.setScaleX(0.5f);
            tv.setScaleY(0.5f);
            
            tv.animate()
                    .alpha(1)
                    .scaleX(1.1f)
                    .scaleY(1.1f)
                    .translationYBy(-80)
                    .setDuration(300)
                    .withEndAction(() -> {
                        tv.animate()
                                .alpha(0)
                                .scaleX(1.5f)
                                .scaleY(1.5f)
                                .translationYBy(-120)
                                .setStartDelay(700) // Visible for approx 1 sec total
                                .setDuration(500)
                                .withEndAction(() -> root.removeView(tv))
                                .start();
                    })
                    .start();
        });

        // Add some burst particles for the achievement feel
        for (int i = 0; i < 25; i++) {
            float vx = (random.nextFloat() - 0.5f) * 20f;
            float vy = (random.nextFloat() - 0.5f) * 20f;
            state.particles.add(new AmazingBrickParticle(
                    state.player.x + state.player.width/2,
                    state.player.y + state.player.height/2,
                    vx, vy, 1.5f, 12, Color.parseColor("#FFD700")));
        }
        state.screenShake = 15;
    }
}


