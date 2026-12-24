package com.laki.keyboard.ui.views;

import android.graphics.Path;
import android.graphics.RectF;

final class BubbleGlyphRun {
    final Path path;
    final RectF bounds;

    BubbleGlyphRun(Path path, RectF bounds) {
        this.path = path;
        this.bounds = bounds;
    }
}
