package com.laki.keyboard.utils.ui.graphs.components;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;

import com.laki.keyboard.utils.ui.PaintUtils;

/**
 * Shared utilities and constants for all graph types.
 */
public class GraphUtils {

    // Color constants
    public static final int COLOR_BLUE = 0xFF4285F4;
    public static final int COLOR_PURPLE = 0xFFA020F0;
    public static final int COLOR_ORANGE = 0xFFFF8C00;
    public static final int COLOR_CYAN = 0xFF00FFFF;
    public static final int COLOR_CARD_BG = 0xFF121214;
    public static final int COLOR_TEXT_DIM = 0xFFB0B0B5;

    private static final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);

    /**
     * Draw a "no data" placeholder message on the canvas.
     *
     * @param canvas  The canvas to draw on
     * @param bounds  The bounds for drawing
     * @param msg     The message to display
     * @param density Screen density
     */
    public static void drawNoData(Canvas canvas, RectF bounds, String msg, float density) {
        PaintUtils.setupTextPaint(null, paint, Color.WHITE, 15f, PaintUtils.TF_MEDIUM, Paint.Align.CENTER);
        paint.setTextSize(15 * density);
        canvas.drawText(msg, bounds.centerX(), bounds.centerY(), paint);
    }
}
