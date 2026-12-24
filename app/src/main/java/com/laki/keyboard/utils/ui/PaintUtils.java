package com.laki.keyboard.utils.ui;

import android.content.Context;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import com.laki.keyboard.utils.Method;

/**
 * Global utility for centralized Paint configurations and Drawing helpers.
 * Optimized for Laki Keyboard & Games.
 */
public class PaintUtils {

    // --- Common Colors ---
    public static final int COLOR_TRANSPARENT = Color.TRANSPARENT;
    public static final int COLOR_WHITE = Color.WHITE;
    public static final int COLOR_BLACK = Color.BLACK;
    public static final int COLOR_ACCENT = 0xFF4285F4;
    public static final int COLOR_CARD_BG_DARK = 0xFF1C1C1E;
    public static final int COLOR_GLASS_BORDER = 0x33FFFFFF;
    
    // --- Standard Typefaces ---
    public static final Typeface TF_NORMAL = Typeface.create("sans-serif", Typeface.NORMAL);
    public static final Typeface TF_MEDIUM = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    public static final Typeface TF_BOLD = Typeface.create("sans-serif-bold", Typeface.BOLD);
    public static final Typeface TF_BLACK = Typeface.create("sans-serif-black", Typeface.NORMAL);

    /**
     * Resets and configures a paint for anti-aliased filling.
     */
    public static void setupFillPaint(Paint paint, int color) {
        paint.reset();
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
    }

    /**
     * Configures a paint for anti-aliased stroking with DP-based width.
     */
    public static void setupStrokePaint(Context context, Paint paint, int color, float widthDp) {
        paint.reset();
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(color);
        paint.setStrokeWidth(Method.dpToPx(context, widthDp));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
    }

    /**
     * Configures a text paint with DP-based size and specific typeface.
     */
    public static void setupTextPaint(Context context, Paint paint, int color, float sizeDp, Typeface tf, Paint.Align align) {
        paint.reset();
        paint.setAntiAlias(true);
        paint.setColor(color);
        paint.setTextSize(Method.dpToPx(context, sizeDp));
        paint.setTypeface(tf);
        paint.setTextAlign(align);
    }

    /**
     * Applies a LinearGradient to the paint.
     */
    public static void setGradient(Paint paint, float x1, float y1, float x2, float y2, int[] colors, Shader.TileMode mode) {
        paint.setShader(new LinearGradient(x1, y1, x2, y2, colors, null, mode));
    }

    /**
     * Applies a shadow layer.
     */
    public static void applyShadow(Context context, Paint paint, float radiusDp, float dxDp, float dyDp, int shadowColor) {
        paint.setShadowLayer(
            Method.dpToPx(context, radiusDp),
            Method.dpToPx(context, dxDp),
            Method.dpToPx(context, dyDp),
            shadowColor
        );
    }

    /**
     * Applies a BlurMaskFilter for glow effects.
     */
    public static void applyGlow(Context context, Paint paint, float radiusDp, int color) {
        paint.setColor(color);
        paint.setMaskFilter(new BlurMaskFilter(Method.dpToPx(context, radiusDp), BlurMaskFilter.Blur.NORMAL));
    }

    /**
     * Standard helper to draw a rounded rect with shadow.
     */
    public static void drawRoundedBox(Context context, Canvas canvas, RectF rect, float radiusDp, Paint paint, int color, boolean hasShadow) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        if (hasShadow) {
            applyShadow(context, paint, 12, 0, 6, 0x99000000);
        }
        float r = Method.dpToPx(context, radiusDp);
        canvas.drawRoundRect(rect, r, r, paint);
        paint.clearShadowLayer();
    }
}
