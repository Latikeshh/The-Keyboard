package com.laki.keyboard.utils.ui.graphs;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;

import com.laki.keyboard.utils.Variables;
import com.laki.keyboard.utils.ui.PaintUtils;
import com.laki.keyboard.utils.ui.graphs.components.HeatBox;

/**
 * Professional Heat Map Graph - Modern, responsive 24-hour activity visualization.
 * Features: gradient legend, peak indicators, statistical summaries, smooth scaling.
 * Optimized for both full-size and compact displays with professional design.
 */
public class HeatMapGraph {
    private static final float REGULAR_BOX_WIDTH_DP = 18f;
    private static final float REGULAR_BOX_HEIGHT_DP = 24f;
    private static final float COMPACT_BOX_WIDTH_DP = 14f;
    private static final float COMPACT_BOX_HEIGHT_DP = 18f;
    private static final float REGULAR_TOP_CONTENT_GAP_DP = 16f;
    private static final float COMPACT_TOP_CONTENT_GAP_DP = 8f;
    private static final float REGULAR_ROW_GAP_DP = 22f;
    private static final float COMPACT_ROW_GAP_DP = 12f;

    private static final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG | Paint.DITHER_FLAG);

    // Overload for single data array
    public static void draw(Canvas canvas, RectF bounds, int[] data, float progress, int color, float density) {
        draw(canvas, bounds, data, null, progress, color, density);
    }

    // Main draw method with title support
    public static void draw(Canvas canvas, RectF bounds, int[] data, String title, float progress, int color, float density) {
        // Handle missing data by drawing empty boxes
        if (data == null) {
            data = new int[24];
        }
        
        // Ensure data has 24 entries
        if (data.length < 24) {
            int[] padded = new int[24];
            System.arraycopy(data, 0, padded, 0, data.length);
            data = padded;
        }
        
        if (bounds.width() <= 0 || bounds.height() <= 0) return;

        // Detect if we're in a constrained space
        boolean isCompact = bounds.height() < 120 * density;
        
        float leftMargin = (isCompact ? 6 : 14) * density;
        float rightMargin = (isCompact ? 6 : 14) * density;
        float topMargin = (isCompact ? 4 : 16) * density;
        float titleHeight = title != null ? (isCompact ? 18 : 36) * density : 0;
        float statsHeight = !isCompact ? 28 * density : 0;
        
        float availableWidth = bounds.width() - leftMargin - rightMargin;
        float gap = (isCompact ? 2.5f : 3.5f) * density;
        float targetBoxW = (isCompact ? COMPACT_BOX_WIDTH_DP : REGULAR_BOX_WIDTH_DP) * density;
        float boxW = Math.min(targetBoxW, (availableWidth - 11 * gap) / 12f);
        
        float labelHeight = (isCompact ? 9 : 15) * density;
        float topContentGap = (isCompact ? COMPACT_TOP_CONTENT_GAP_DP : REGULAR_TOP_CONTENT_GAP_DP) * density;
        float rowGap = (isCompact ? COMPACT_ROW_GAP_DP : REGULAR_ROW_GAP_DP) * density;
        float bottomMargin = (isCompact ? 4 : 12) * density;
        
        // Calculate vertical space used by non-box elements
        float fixedVerticalSpace = labelHeight * 2 + rowGap + bottomMargin + topMargin + titleHeight + statsHeight + topContentGap;
        float targetBoxH = (isCompact ? COMPACT_BOX_HEIGHT_DP : REGULAR_BOX_HEIGHT_DP) * density;
        float boxH = Math.min(targetBoxH, (bounds.height() - fixedVerticalSpace) / 2f);
        
        // Ensure minimum visibility for boxes
        if (boxH < 8 * density) boxH = 8 * density;
        if (boxW < 8 * density) boxW = 8 * density;
        
        float gridWidth = boxW * 12 + gap * 11;
        float startX = bounds.left + leftMargin + Math.max(0, (availableWidth - gridWidth) / 2f);
        float startY = bounds.top + topMargin + titleHeight + statsHeight + topContentGap;
        
        if (title != null) {
            drawTitle(canvas, startX, bounds.top + (isCompact ? 14 * density : 22 * density), title, isCompact, density);
        }
        
        // Calculate statistics
        int max = 1, min = Integer.MAX_VALUE, sum = 0, peakHour = 0, peakValue = 0;
        for (int i = 0; i < 24; i++) {
            if (data[i] > max) max = data[i];
            if (data[i] < min) min = data[i];
            sum += data[i];
            if (data[i] > peakValue) {
                peakValue = data[i];
                peakHour = i;
            }
        }
        min = min == Integer.MAX_VALUE ? 0 : min;
        
        // Draw stats if not compact
        if (!isCompact && sum > 0) {
            float statsY = bounds.top + topMargin + titleHeight;
            drawStatistics(canvas, startX, statsY, peakHour, sum, max, density);
        }
        
        // Draw intensity legend if not compact
        if (!isCompact) {
            float legendY = bounds.top + topMargin + titleHeight;
            drawLegend(canvas, bounds.right - 80 * density, legendY, max, color, density);
        }
        
        // Draw heatmap boxes
        for (int i = 0; i < 24; i++) {
            int col = i % 12;
            int row = i / 12;
            
            float bx = startX + col * (boxW + gap);
            float by = startY + row * (boxH + labelHeight + rowGap);
            
            if (by > bounds.bottom - 2 * density) continue;
            
            float intensity = (float) data[i] / max;
            
            HeatBox.draw(canvas, bx, by, boxW, boxH, intensity, progress, color, density);
            
            if (!isCompact || i % 2 == 0) {
                drawLabel(canvas, bx, by, boxW, boxH, Variables.HOUR_LABELS[i], isCompact, density);
            }
        }
    }
    
    private static void drawTitle(Canvas canvas, float x, float y, String title, boolean isCompact, float density) {
        paint.reset();
        paint.setAntiAlias(true);
        paint.setColor(Color.WHITE);
        paint.setTextSize((isCompact ? 11 : 14) * density);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextAlign(Paint.Align.LEFT);
        canvas.drawText(title, x, y, paint);
    }

    private static void drawLabel(Canvas canvas, float bx, float by, float boxW, float boxH, String label, boolean isCompact, float density) {
        paint.reset();
        paint.setAntiAlias(true);
        paint.setColor(0x90FFFFFF);
        paint.setTextSize((isCompact ? 6f : 7.5f) * density);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(PaintUtils.TF_NORMAL != null ? PaintUtils.TF_NORMAL : Typeface.DEFAULT);
        canvas.drawText(label, bx + boxW / 2, by + boxH + (isCompact ? 8 : 11) * density, paint);
    }
    
    private static void drawStatistics(Canvas canvas, float x, float y, int peakHour, int total, int max, float density) {
        float statBoxHeight = 24 * density;
        float statBoxWidth = 55 * density;
        float gap = 8 * density;
        
        // Peak Hour box
        drawStatBox(canvas, x, y, statBoxWidth, statBoxHeight, "PEAK", formatPeakHour(peakHour), 0xFF4CAF50, density);
        
        // Total box
        drawStatBox(canvas, x + statBoxWidth + gap, y, statBoxWidth, statBoxHeight, "TOTAL", String.valueOf(total), 0xFF2196F3, density);
        
        // Average box
        int average = total / 24;
        drawStatBox(canvas, x + (statBoxWidth + gap) * 2, y, statBoxWidth, statBoxHeight, "AVG", String.valueOf(average), 0xFFFF9800, density);
    }
    
    private static void drawStatBox(Canvas canvas, float x, float y, float width, float height, String label, String value, int bgColor, float density) {
        // Background with opacity
        paint.reset();
        paint.setColor((bgColor & 0xFFFFFF) | 0x30000000);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRect(x, y, x + width, y + height, paint);
        
        // Border
        paint.setColor(bgColor);
        paint.setStrokeWidth(1 * density);
        paint.setStyle(Paint.Style.STROKE);
        canvas.drawRect(x, y, x + width, y + height, paint);
        
        // Label text
        paint.reset();
        paint.setColor(0xAA888888);
        paint.setTextSize(5 * density);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Typeface.DEFAULT);
        canvas.drawText(label, x + width / 2, y + 8 * density, paint);
        
        // Value text
        paint.setColor(Color.WHITE);
        paint.setTextSize(9 * density);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText(value, x + width / 2, y + 20 * density, paint);
    }
    
    private static void drawLegend(Canvas canvas, float x, float y, int maxValue, int color, float density) {
        float legendWidth = 70 * density;
        float legendHeight = 18 * density;
        float boxSize = 12 * density;
        float spacing = 2 * density;
        
        // Legend background
        paint.reset();
        paint.setColor(0x20FFFFFF);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRect(x - 5 * density, y, x + legendWidth, y + legendHeight + 6 * density, paint);
        
        // 4 gradient boxes representing intensity levels
        float[] intensities = {0.25f, 0.5f, 0.75f, 1.0f};
        for (int i = 0; i < 4; i++) {
            float cx = x + i * (boxSize + spacing);
            HeatBox.draw(canvas, cx, y, boxSize, boxSize, intensities[i], 1f, color, density);
        }
        
        // Legend label
        paint.reset();
        paint.setColor(0x80FFFFFF);
        paint.setTextSize(5.5f * density);
        paint.setTextAlign(Paint.Align.LEFT);
        canvas.drawText("Intensity", x, y + boxSize + 8 * density, paint);
    }
    
    private static String formatPeakHour(int hour) {
        if (hour == 0) return "12am";
        if (hour < 12) return hour + "am";
        if (hour == 12) return "12pm";
        return (hour - 12) + "pm";
    }
}
