package com.laki.keyboard.utils.ui;

import com.laki.keyboard.utils.Variables;

public class ColorGenerator {
    // SET THIS TO FALSE THAT REMOVE ALL COLORING AT ONCE
    public static final boolean ENABLE_COLORING = false;

    private static final int[] COLORS = {
        0xFFFF4444, // Red
        0xFFFFBB33, // Yellow
        0xFF99CC00, // Green
        0xFFFF4081, // Pink
        0xFF33B5E5, // Blue
        0xFFFF8800, // Orange
        0xFFAA66CC  // Purple
    };

    /**
     * Returns a color from the palette based on position.
     * If coloring is disabled, returns the standard accent color.
     */
    public static int getColor(int position) {
        if (!ENABLE_COLORING) return Variables.COLOR_ACCENT;
        return COLORS[position % COLORS.length];
    }

    /**
     * Returns a semi-transparent background color based on the main color.
     */
    public static int getBoxColor(int color) {
        if (!ENABLE_COLORING) return (color & 0x22FFFFFF);
        return (color & 0x00FFFFFF) | 0x22000000;
    }
}
