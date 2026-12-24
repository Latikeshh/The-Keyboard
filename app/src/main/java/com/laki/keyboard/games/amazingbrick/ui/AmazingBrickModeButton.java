package com.laki.keyboard.games.amazingbrick.ui;

import android.graphics.RectF;

import com.laki.keyboard.games.amazingbrick.modes.GameMode;

final class AmazingBrickModeButton {
    final RectF rect = new RectF();
    final GameMode mode;

    AmazingBrickModeButton(GameMode mode) {
        this.mode = mode;
    }
}
