package com.laki.keyboard.utils.ui.graphs.components;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

import com.laki.keyboard.utils.ui.PaintUtils;

/**
 * HeatBox Component - Represents a single heatmap box
 * Handles rendering of one hour box with intensity coloring and labels
 */
public class HeatBox {

    private static final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG | Paint.DITHER_FLAG);

    /**
     * Draws a single heatmap box with intensity coloring
     */
    public static void draw(Canvas canvas, float x, float y, float width, float height, 
                            float intensity, float progress, int color, float density) {
        // Background box
        paint.setColor(0xFF222224);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(x, y, x + width, y + height, 2.5f * density, 2.5f * density, paint);

        if (intensity > 0) {
            int heatColor = interpolateColor(color, intensity);
            paint.setColor(heatColor);
            paint.setAlpha((int)(255 * progress));
            canvas.drawRoundRect(x, y, x + width, y + height, 2.5f * density, 2.5f * density, paint);

            // Subtle top highlight for glass effect
            paint.setColor(Color.WHITE);
            paint.setAlpha((int)(40 * intensity * progress));
            canvas.drawRoundRect(x, y, x + width, y + height * 0.4f, 2.5f * density, 2.5f * density, paint);

            // Border highlight
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(0.5f * density);
            paint.setColor(Color.WHITE);
            paint.setAlpha((int)(60 * intensity));
            canvas.drawRoundRect(x, y, x + width, y + height, 2.5f * density, 2.5f * density, paint);
            paint.setStyle(Paint.Style.FILL);
        }
    }

    /**
     * Draws the hour label below a heatmap box
     */
    public static void drawLabel(Canvas canvas, float x, float y, float width, float height, 
                                 String label, float density) {
        paint.setColor(0xDDFFFFFF);
        paint.setTextSize(4.5f * density);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(PaintUtils.TF_NORMAL);

        float labelX = x + width / 2;
        float labelY = y + height + 8 * density;

        canvas.drawText(label, labelX, labelY, paint);
    }

    /**
     * Interpolates between base color and target based on intensity
     * Higher intensity = brighter color
     */
    private static int interpolateColor(int baseColor, float intensity) {
        // Linear interpolation towards white/bright for higher intensity
        int r = (int) (((baseColor >> 16) & 0xFF) * (0.3f + 0.7f * intensity));
        int g = (int) (((baseColor >> 8) & 0xFF) * (0.3f + 0.7f * intensity));
        int b = (int) ((baseColor & 0xFF) * (0.3f + 0.7f * intensity));
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }
}
