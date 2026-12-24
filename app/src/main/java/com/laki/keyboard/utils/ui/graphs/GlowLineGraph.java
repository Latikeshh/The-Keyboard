package com.laki.keyboard.utils.ui.graphs;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

import com.laki.keyboard.base.BaseLakiComponent;
import com.laki.keyboard.utils.ui.graphs.components.GraphUtils;

import java.util.List;

/**
 * Glow Line Graph - displays data with professional glowing line effects.
 * Features multi-layer glow, smooth curves, and dynamic animations.
 */
public class GlowLineGraph extends BaseLakiComponent {

    private static final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG | Paint.DITHER_FLAG);
    private static final GlowLineGraph logger = new GlowLineGraph();

    public static void draw(Canvas canvas, RectF bounds, List<Integer> data, float progress, int color, float density) {
        try {
            if (data == null || data.size() < 2) {
                GraphUtils.drawNoData(canvas, bounds, "No history yet.", density);
                return;
            }
            
            float gx = bounds.left + 10 * density;
            float gy = bounds.top + 10 * density;
            float gw = bounds.width() - 20 * density;
            float gh = bounds.height() - 20 * density;
            
            int max = 1;
            for (int v : data) if (v > max) max = v;
            
            // Create smooth path with Catmull-Rom interpolation
            Path smoothPath = createSmoothPath(data, gx, gy, gw, gh, max, progress);
            
            if (smoothPath != null) {
                // Draw multiple glow layers for professional effect
                drawGlowLayers(canvas, smoothPath, color, progress, density);
                
                // Draw main line with rounded caps
                drawMainLine(canvas, smoothPath, color, density, progress);
                
                // Draw data point indicators
                drawPointIndicators(canvas, data, gx, gy, gw, gh, max, progress, color, density);
                
                // Draw animated shimmer effect
                drawShimmerEffect(canvas, smoothPath, progress, density);
            }
            
        } catch (Exception e) { 
            logger.recordError("Glow Graph", e); 
        }
    }
    
    private static Path createSmoothPath(List<Integer> data, float gx, float gy, float gw, float gh, int max, float progress) {
        Path path = new Path();
        float step = gw / (data.size() - 1);
        
        for (int i = 0; i < data.size(); i++) {
            float x = gx + i * step;
            float y = gy + gh - (data.get(i) / (float) max * gh * progress);
            
            if (i == 0) {
                path.moveTo(x, y);
            } else {
                // Smooth Bezier interpolation
                float px = gx + (i - 1) * step;
                float py = gy + gh - (data.get(i - 1) / (float) max * gh * progress);
                
                float nextX = (i + 1 < data.size()) ? gx + (i + 1) * step : x;
                float nextY = (i + 1 < data.size()) ? gy + gh - (data.get(i + 1) / (float) max * gh * progress) : y;
                
                float ctrl1x = px + (x - px) * 0.33f;
                float ctrl1y = py + (y - py) * 0.33f;
                float ctrl2x = x - (nextX - x) * 0.33f;
                float ctrl2y = y - (nextY - y) * 0.33f;
                
                path.cubicTo(ctrl1x, ctrl1y, ctrl2x, ctrl2y, x, y);
            }
        }
        return path;
    }
    
    private static void drawGlowLayers(Canvas canvas, Path path, int color, float progress, float density) {
        // Layer 1: Outer glow (largest, most transparent)
        paint.setColor(color);
        paint.setAlpha((int)(30 * progress));
        paint.setStrokeWidth(20 * density);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        canvas.drawPath(path, paint);
        
        // Layer 2: Mid glow
        paint.setAlpha((int)(60 * progress));
        paint.setStrokeWidth(12 * density);
        canvas.drawPath(path, paint);
        
        // Layer 3: Inner glow
        paint.setAlpha((int)(90 * progress));
        paint.setStrokeWidth(6 * density);
        canvas.drawPath(path, paint);
    }
    
    private static void drawMainLine(Canvas canvas, Path path, int color, float density, float progress) {
        paint.setColor(color);
        paint.setAlpha(255);
        paint.setStrokeWidth(2.5f * density);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        canvas.drawPath(path, paint);
        
        // Add highlight line for 3D effect
        if (progress > 0.6f) {
            paint.setColor(Color.WHITE);
            paint.setAlpha((int)(100 * progress));
            paint.setStrokeWidth(1 * density);
            canvas.drawPath(path, paint);
        }
    }
    
    private static void drawPointIndicators(Canvas canvas, List<Integer> data, float gx, float gy, float gw, float gh, int max, float progress, int color, float density) {
        if (progress < 0.7f) return;
        
        float step = gw / (data.size() - 1);
        int pointsToShow = Math.min(data.size(), (int)(progress * data.size()));
        
        for (int i = 0; i < pointsToShow; i++) {
            float x = gx + i * step;
            float y = gy + gh - (data.get(i) / (float) max * gh * progress);
            
            // Glow circle
            paint.setColor(color);
            paint.setAlpha((int)(60 * progress));
            paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(x, y, 7 * density, paint);
            
            // Bright center
            paint.setColor(Color.WHITE);
            paint.setAlpha(255);
            canvas.drawCircle(x, y, 3 * density, paint);
            
            // Color ring
            paint.setColor(color);
            paint.setAlpha(200);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1 * density);
            canvas.drawCircle(x, y, 4.5f * density, paint);
        }
    }
    
    private static void drawShimmerEffect(Canvas canvas, Path path, float progress, float density) {
        if (progress < 0.8f) return;
        
        long time = System.currentTimeMillis() % 2000;
        float shimmerOffset = (time / 2000f) * 20 * density;
        
        paint.setColor(Color.WHITE);
        paint.setAlpha((int)(40 * Math.sin(time / 500f)));
        paint.setStrokeWidth(0.5f * density);
        paint.setStyle(Paint.Style.STROKE);
        canvas.drawPath(path, paint);
    }
}
