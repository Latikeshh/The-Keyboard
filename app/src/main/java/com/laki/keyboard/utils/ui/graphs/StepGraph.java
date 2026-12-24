package com.laki.keyboard.utils.ui.graphs;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;

import com.laki.keyboard.base.BaseLakiComponent;
import com.laki.keyboard.utils.ui.PaintUtils;

import java.util.List;

/**
 * Step Graph - displays step-wise data progression with professional styling.
 * Features gradient fills, smooth animations, and enhanced visibility.
 */
public class StepGraph extends BaseLakiComponent {

    private static final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG | Paint.DITHER_FLAG);
    private static final StepGraph logger = new StepGraph();

    public static void draw(Canvas canvas, RectF bounds, List<Float> data, float progress, int color, float density) {
        try {
            if (data == null || data.isEmpty()) return;
            
            float gx = bounds.left + 15 * density;
            float gy = bounds.top + 10 * density;
            float gw = bounds.width() - 30 * density;
            float gh = bounds.height() - 25 * density;
            
            // Draw background grid
            drawGrid(canvas, gx, gy, gw, gh, density);
            
            // Draw step path with gradient fill
            drawStepPath(canvas, data, gx, gy, gw, gh, progress, color, density);
            
            // Draw baseline
            drawBaseline(canvas, gx, gy + gh, gx + gw, gy + gh, density);
            
            // Draw step value indicators
            drawStepIndicators(canvas, data, gx, gy, gw, gh, progress, color, density);
            
        } catch (Exception e) { 
            logger.recordError("Step Graph", e); 
        }
    }
    
    private static void drawGrid(Canvas canvas, float gx, float gy, float gw, float gh, float density) {
        paint.setColor(0x15FFFFFF);
        paint.setStrokeWidth(0.5f * density);
        paint.setStyle(Paint.Style.STROKE);
        
        // Horizontal grid lines
        for (int i = 0; i <= 5; i++) {
            float y = gy + (i / 5f) * gh;
            canvas.drawLine(gx, y, gx + gw, y, paint);
        }
        
        // Vertical grid lines
        for (int i = 0; i <= 4; i++) {
            float x = gx + (i / 4f) * gw;
            canvas.drawLine(x, gy, x, gy + gh, paint);
        }
    }
    
    private static void drawStepPath(Canvas canvas, List<Float> data, float gx, float gy, float gw, float gh, float progress, int color, float density) {
        float step = gw / Math.max(1, data.size() - 1);
        
        // Build fill path
        Path fillPath = new Path();
        fillPath.moveTo(gx, gy + gh);
        
        for (int i = 0; i < data.size(); i++) {
            float vx = gx + i * step;
            float vy = gy + gh - (data.get(i) / 100f * gh * progress);
            
            if (i == 0) {
                fillPath.lineTo(vx, vy);
            } else {
                // Step path: go horizontal first, then vertical
                fillPath.lineTo(vx, gy + gh - (data.get(i - 1) / 100f * gh * progress));
                fillPath.lineTo(vx, vy);
            }
        }
        
        fillPath.lineTo(gx + gw, gy + gh);
        fillPath.close();
        
        // Draw gradient fill
        drawGradientFill(canvas, fillPath, gy, gy + gh, color, density);
        
        // Draw main step line with glow
        drawStepLine(canvas, data, gx, gy, gw, gh, progress, color, density);
    }
    
    private static void drawGradientFill(Canvas canvas, Path path, float topY, float bottomY, int color, float density) {
        int[] fillColors = {(color & 0x00FFFFFF) | 0x50000000, (color & 0x00FFFFFF) | 0x10000000};
        paint.setShader(new LinearGradient(0, topY, 0, bottomY, fillColors, null, Shader.TileMode.CLAMP));
        paint.setStyle(Paint.Style.FILL);
        canvas.drawPath(path, paint);
        paint.setShader(null);
    }
    
    private static void drawStepLine(Canvas canvas, List<Float> data, float gx, float gy, float gw, float gh, float progress, int color, float density) {
        float step = gw / Math.max(1, data.size() - 1);
        Path linePath = new Path();
        
        for (int i = 0; i < data.size(); i++) {
            float vx = gx + i * step;
            float vy = gy + gh - (data.get(i) / 100f * gh * progress);
            
            if (i == 0) {
                linePath.moveTo(vx, vy);
            } else {
                float prevY = gy + gh - (data.get(i - 1) / 100f * gh * progress);
                linePath.lineTo(vx, prevY);
                linePath.lineTo(vx, vy);
            }
        }
        
        // Draw glow
        paint.setColor(color);
        paint.setAlpha(50);
        paint.setStrokeWidth(6 * density);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        canvas.drawPath(linePath, paint);
        
        // Draw main line
        paint.setColor(color);
        paint.setAlpha(255);
        paint.setStrokeWidth(2.5f * density);
        canvas.drawPath(linePath, paint);
    }
    
    private static void drawBaseline(Canvas canvas, float x1, float y1, float x2, float y2, float density) {
        paint.setColor(0x3AFFFFFF);
        paint.setStrokeWidth(1 * density);
        paint.setStyle(Paint.Style.STROKE);
        canvas.drawLine(x1, y1, x2, y2, paint);
    }
    
    private static void drawStepIndicators(Canvas canvas, List<Float> data, float gx, float gy, float gw, float gh, float progress, int color, float density) {
        if (progress < 0.7f) return;
        
        float step = gw / Math.max(1, data.size() - 1);
        
        for (int i = 0; i < data.size(); i += Math.max(1, data.size() / 5)) {
            float vx = gx + i * step;
            float vy = gy + gh - (data.get(i) / 100f * gh * progress);
            
            // Value label background
            String valueStr = String.format("%.0f", data.get(i));
            paint.setTextSize(8 * density);
            float textWidth = paint.measureText(valueStr);
            
            paint.setColor(0x801E1E21);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawRoundRect(vx - textWidth / 2 - 3 * density, vy - 14 * density, vx + textWidth / 2 + 3 * density, vy - 3 * density, 2 * density, 2 * density, paint);
            
            // Value text
            paint.setColor(Color.WHITE);
            PaintUtils.setupTextPaint(null, paint, Color.WHITE, 8f, PaintUtils.TF_BOLD, Paint.Align.CENTER);
            paint.setTextSize(8 * density);
            canvas.drawText(valueStr, vx, vy - 6 * density, paint);
            
            // Point indicator
            paint.setColor(color);
            paint.setAlpha(150);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(vx, vy, 4 * density, paint);
            
            paint.setColor(Color.WHITE);
            paint.setAlpha(255);
            canvas.drawCircle(vx, vy, 1.5f * density, paint);
        }
    }
}
