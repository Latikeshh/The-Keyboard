package com.laki.keyboard.games.amazingbrick.ui;

import android.graphics.Color;

final class AmazingBrickModeUiColors {
    private AmazingBrickModeUiColors() {
    }

    static int mixWithWhite(int color, float whiteRatio) {
        return mix(color, 0xFFFFFFFF, whiteRatio);
    }

    static int mix(int colorA, int colorB, float ratioToB) {
        float ratioToA = 1f - ratioToB;
        return Color.argb(
                Math.round(Color.alpha(colorA) * ratioToA + Color.alpha(colorB) * ratioToB),
                Math.round(Color.red(colorA) * ratioToA + Color.red(colorB) * ratioToB),
                Math.round(Color.green(colorA) * ratioToA + Color.green(colorB) * ratioToB),
                Math.round(Color.blue(colorA) * ratioToA + Color.blue(colorB) * ratioToB)
        );
    }

    static int lighten(int color, float factor) {
        return Color.argb(
                Color.alpha(color),
                Math.min(255, Math.round(Color.red(color) * factor)),
                Math.min(255, Math.round(Color.green(color) * factor)),
                Math.min(255, Math.round(Color.blue(color) * factor))
        );
    }

    static int darken(int color, float factor) {
        return Color.argb(
                Color.alpha(color),
                Math.max(0, Math.round(Color.red(color) * factor)),
                Math.max(0, Math.round(Color.green(color) * factor)),
                Math.max(0, Math.round(Color.blue(color) * factor))
        );
    }
}
