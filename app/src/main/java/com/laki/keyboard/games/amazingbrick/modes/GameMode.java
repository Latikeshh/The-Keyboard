package com.laki.keyboard.games.amazingbrick.modes;

import android.graphics.Canvas;
import com.laki.keyboard.games.amazingbrick.model.AmazingBrickState;

public interface GameMode {
    int getBackgroundColor();
    int getUiColor();
    float getDifficultyScale();
    void onDrawBackground(Canvas canvas, int width, int height);
    void onDrawOverlay(Canvas canvas, AmazingBrickState state, int width, int height);
    void spawnExtraObstacles(AmazingBrickState state, float nextGateY, float spacing, int currentThemeColor);
    void onPhysicsUpdate(AmazingBrickState state); // New method for mode-specific physics
    String getName();
    String getDescription();
    int getPrimaryColor();
}


