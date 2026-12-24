package com.laki.keyboard.utils.bubble.svg;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;

public class Layer {
    @ColorInt public final int fillColor;
    @NonNull public final String pathData;
    public final float translateX;
    public final float translateY;

    public Layer(@ColorInt int fillColor, @NonNull String pathData) {
        this(fillColor, pathData, 0f, 0f);
    }

    public Layer(@ColorInt int fillColor, @NonNull String pathData, float translateX, float translateY) {
        this.fillColor = fillColor;
        this.pathData = pathData;
        this.translateX = translateX;
        this.translateY = translateY;
    }
}
