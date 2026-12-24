package com.laki.keyboard.utils.bubble.svg;

import androidx.annotation.NonNull;

import java.util.List;

public class SvgCase {
    public final float viewportWidth;
    public final float viewportHeight;
    @NonNull public final List<Layer> layers;

    public SvgCase(float viewportWidth, float viewportHeight, @NonNull List<Layer> layers) {
        this.viewportWidth = viewportWidth;
        this.viewportHeight = viewportHeight;
        this.layers = layers;
    }
}
