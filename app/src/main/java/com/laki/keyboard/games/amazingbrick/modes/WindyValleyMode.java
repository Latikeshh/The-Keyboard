package com.laki.keyboard.games.amazingbrick.modes;

import android.graphics.Canvas;
import android.graphics.Color;
import com.laki.keyboard.games.amazingbrick.model.AmazingBrickState;
import com.laki.keyboard.games.amazingbrick.modes.visuals.WindVisuals;
import java.util.Random;

public class WindyValleyMode implements GameMode {
    private final float windForce = 0.33f; // Better balanced
    private boolean windRight = true;
    private int lastScore = 0;
    private final Random random = new Random();
    private final WindVisuals visuals = new WindVisuals();

    @Override
    public int getBackgroundColor() {
        return 0xFFFFFFFF; // Light sky blue
    }

    @Override
    public int getUiColor() {
        return Color.BLACK;
    }

    @Override
    public float getDifficultyScale() {
        return 1.0f;
    }

    @Override
    public void onDrawBackground(Canvas canvas, int width, int height) {
        canvas.drawColor(getBackgroundColor());
    }

    @Override
    public void onDrawOverlay(Canvas canvas, AmazingBrickState state, int width, int height) {
        // Update and draw the wind visualization
        visuals.update(width, height, windRight);
        visuals.draw(canvas, width, height, windRight);
    }

    @Override
    public void spawnExtraObstacles(AmazingBrickState state, float nextGateY, float spacing, int currentThemeColor) {
    }

    @Override
    public void onPhysicsUpdate(AmazingBrickState state) {
        // Change wind direction when score increases
        if (state.score > lastScore) {
            windRight = random.nextBoolean();
            lastScore = state.score;
        }

        // Apply constant horizontal wind drift
        if (windRight) {
            state.player.vx += windForce;
        } else {
            state.player.vx -= windForce;
        }
    }

    @Override
    public String getName() {
        return "WINDY VALLEY";
    }

    @Override
    public String getDescription() {
        return "Drifting winds push you sideways";
    }

    @Override
    public int getPrimaryColor() {
        return 0xFF03A9F4; // Wind Blue
    }
}


