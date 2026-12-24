package com.laki.keyboard.games.amazingbrick.modes;

import android.graphics.Canvas;
import android.graphics.Color;
import com.laki.keyboard.games.amazingbrick.model.AmazingBrickState;

public class NormalMode implements GameMode {
    @Override
    public int getBackgroundColor() {
        return Color.WHITE;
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
    }

    @Override
    public void spawnExtraObstacles(AmazingBrickState state, float nextGateY, float spacing, int currentThemeColor) {
    }

    @Override
    public void onPhysicsUpdate(AmazingBrickState state) {
    }

    @Override
    public String getName() {
        return "NORMAL";
    }

    @Override
    public String getDescription() {
        return "Classic Experience";
    }

    @Override
    public int getPrimaryColor() {
        return Color.BLACK;
    }
}


