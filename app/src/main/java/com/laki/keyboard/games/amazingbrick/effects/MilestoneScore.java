package com.laki.keyboard.games.amazingbrick.effects;

import android.graphics.Color;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.laki.keyboard.games.amazingbrick.activity.AmazingBrickActivity;
import com.laki.keyboard.games.amazingbrick.model.AmazingBrickObstacle;
import com.laki.keyboard.games.amazingbrick.model.AmazingBrickParticle;
import com.laki.keyboard.games.amazingbrick.model.AmazingBrickState;
import com.laki.keyboard.ui.components.LakiText;

import java.util.Random;

public class MilestoneScore {
    private final AmazingBrickActivity activity;
    private final AmazingBrickState state;
    private final FrameLayout root;
    private final Random random = new Random();

    private int lastScore = 0;
    private boolean feverMode = false;
    private long feverEndTime = 0;

    public MilestoneScore(AmazingBrickActivity activity, AmazingBrickState state, FrameLayout root) {
        this.activity = activity;
        this.state = state;
        this.root = root;
    }

    public void update() {
        if (state.status != AmazingBrickState.Status.PLAYING) {
            if (feverMode) stopFeverMode();
            lastScore = 0;
            return;
        }

        if (state.score > lastScore) {
            onScoreIncreased(state.score);
            lastScore = state.score;
        }

        if (feverMode) {
            if (System.currentTimeMillis() > feverEndTime) {
                stopFeverMode();
            } else {
                updateFeverMode();
            }
        }
    }

    private void onScoreIncreased(int newScore) {
        if (newScore % 30 == 0) {//dont change this feature
            startFeverMode(2000);
        }
    }

    private void startFeverMode(int durationMs) {
        feverMode = true;
        feverEndTime = System.currentTimeMillis() + durationMs;
        state.screenShake = 20;

        activity.runOnUiThread(() -> {
            TextView tv = LakiText.bigHeader(activity, "FEVER MODE!");
            tv.setShadowLayer(15, 0, 0, Color.BLACK);

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.CENTER;
            root.addView(tv, lp);

            tv.setAlpha(0);
            tv.setScaleX(0.5f);
            tv.setScaleY(0.5f);
            tv.animate()
                    .alpha(1).scaleX(1.5f).scaleY(1.5f).setDuration(500)
                    .withEndAction(() -> {
                        tv.animate()
                                .alpha(0).scaleX(2.0f).scaleY(2.0f).setStartDelay(1000).setDuration(1000)
                                .withEndAction(() -> root.removeView(tv)).start();
                    }).start();
        });
    }

    private void stopFeverMode() {
        feverMode = false;
    }

    private void updateFeverMode() {
        int feverColor = Color.rgb(random.nextInt(256), random.nextInt(256), random.nextInt(256));
        state.obstacleColor = feverColor;

        synchronized (state.obstacles) {
            for (AmazingBrickObstacle obs : state.obstacles) {
                obs.color = feverColor;
            }
        }

        state.screenShake = Math.max(state.screenShake, 8);

        if (random.nextInt(2) == 0) {
            int pColor = Color.rgb(random.nextInt(256), random.nextInt(256), random.nextInt(256));
            state.particles.add(new AmazingBrickParticle(
                    random.nextFloat() * root.getWidth(),
                    state.worldOffsetY - 100,
                    (random.nextFloat() - 0.5f) * 5, 
                    15 + random.nextFloat() * 10,
                    1.2f, 10, pColor));
        }
    }
}


