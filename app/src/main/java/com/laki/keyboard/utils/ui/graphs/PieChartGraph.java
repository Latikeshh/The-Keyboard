package com.laki.keyboard.utils.ui.graphs;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.SweepGradient;

import com.laki.keyboard.base.BaseLakiComponent;
import com.laki.keyboard.utils.ui.PaintUtils;
import com.laki.keyboard.utils.ui.graphs.components.GraphUtils;

/**
 * Pie Chart Graph - displays accuracy metrics with professional rendering.
 * Features shadow effects, smooth animations, and enhanced typography.
 */
public class PieChartGraph extends BaseLakiComponent {

    private static final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG | Paint.DITHER_FLAG);
    private static final PieChartGraph logger = new PieChartGraph();

    public static void draw(Canvas canvas, RectF bounds, float correct, float error, float density) {
        try {
            float total = correct + error;
            if (total == 0) {
                GraphUtils.drawNoData(canvas, bounds, "Accuracy metrics pending...", density);
                return;
            }
            
            float cx = bounds.centerX();
            float cy = bounds.centerY();
            float radius = Math.min(bounds.width(), bounds.height()) / 2 - 20 * density;
            float correctAngle = (correct / total) * 360f;
            
            // Draw shadow
            drawShadow(canvas, cx, cy, radius, density);
            
            // Draw background circle
            paint.setColor(GraphUtils.COLOR_CARD_BG);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(cx, cy, radius, paint);
            
            // Draw correct segment with gradient
            drawArcSegment(canvas, cx, cy, radius, -90, correctAngle, GraphUtils.COLOR_BLUE, density);
            
            // Draw error segment
            paint.setColor(GraphUtils.COLOR_ORANGE);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawArc(new RectF(cx - radius, cy - radius, cx + radius, cy + radius),
                    -90 + correctAngle, 360 - correctAngle, true, paint);
            
            // Draw center white circle for donut effect
            paint.setColor(0xFF1E1E21);
            float innerRadius = radius / 2.5f;
            canvas.drawCircle(cx, cy, innerRadius, paint);
            
            // Draw stats text
            drawStatsText(canvas, cx, cy, innerRadius, correct, error, density);
            
            // Draw percentage labels
            drawPercentageLabels(canvas, cx, cy, radius, correctAngle, correct, error, total, density);
            
        } catch (Exception e) { 
            logger.recordError("Pie Chart", e); 
        }
    }
    
    private static void drawShadow(Canvas canvas, float cx, float cy, float radius, float density) {
        paint.setColor(0x3B000000);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(cx, cy + 3 * density, radius + 2 * density, paint);
    }
    
    private static void drawArcSegment(Canvas canvas, float cx, float cy, float radius, float startAngle, float sweepAngle, int color, float density) {
        // Gradient fill
        int[] colors = {color, adjustAlpha(color, 200)};
        float[] positions = {0f, 1f};
        
        paint.setShader(new SweepGradient(cx, cy, colors, positions));
        paint.setColor(color);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawArc(new RectF(cx - radius, cy - radius, cx + radius, cy + radius),
                startAngle, sweepAngle, true, paint);
        paint.setShader(null);
        
        // Border
        paint.setColor(adjustAlpha(color, 100));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.5f * density);
        canvas.drawArc(new RectF(cx - radius, cy - radius, cx + radius, cy + radius),
                startAngle, sweepAngle, true, paint);
    }
    
    private static void drawStatsText(Canvas canvas, float cx, float cy, float radius, float correct, float error, float density) {
        float total = correct + error;
        float accuracy = (correct / total) * 100f;
        
        PaintUtils.setupTextPaint(null, paint, Color.WHITE, 20f, PaintUtils.TF_BOLD, Paint.Align.CENTER);
        paint.setTextSize(18 * density);
        canvas.drawText(String.format("%.1f%%", accuracy), cx, cy - 6 * density, paint);
        
        PaintUtils.setupTextPaint(null, paint, GraphUtils.COLOR_TEXT_DIM, 12f, PaintUtils.TF_NORMAL, Paint.Align.CENTER);
        paint.setTextSize(10 * density);
        canvas.drawText("Accuracy", cx, cy + 8 * density, paint);
    }
    
    private static void drawPercentageLabels(Canvas canvas, float cx, float cy, float radius, float correctAngle, float correct, float error, float total, float density) {
        // Correct percentage label
        float correctPercent = (correct / total) * 100f;
        float correctLabelAngle = (float) Math.toRadians(-90 + correctAngle / 2);
        float correctX = cx + (radius * 0.65f) * (float) Math.cos(correctLabelAngle);
        float correctY = cy + (radius * 0.65f) * (float) Math.sin(correctLabelAngle);
        
        PaintUtils.setupTextPaint(null, paint, Color.WHITE, 11f, PaintUtils.TF_BOLD, Paint.Align.CENTER);
        paint.setTextSize(10 * density);
        canvas.drawText(String.format("%.0f%%", correctPercent), correctX, correctY, paint);
        
        // Error percentage label
        float errorPercent = 100f - correctPercent;
        float errorLabelAngle = (float) Math.toRadians(-90 + correctAngle + (360 - correctAngle) / 2);
        float errorX = cx + (radius * 0.65f) * (float) Math.cos(errorLabelAngle);
        float errorY = cy + (radius * 0.65f) * (float) Math.sin(errorLabelAngle);
        
        paint.setColor(GraphUtils.COLOR_TEXT_DIM);
        canvas.drawText(String.format("%.0f%%", errorPercent), errorX, errorY, paint);
    }
    
    private static int adjustAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (alpha << 24);
    }
}
