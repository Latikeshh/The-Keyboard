package com.laki.keyboard.ui.components;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;

import com.laki.keyboard.utils.ui.PaintUtils;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.Icons;

import java.util.List;

/**
 * Premium Canvas renderer for "What's New" dialog.
 * Leverages PaintUtils for centralized, high-performance drawing.
 */
public class WhatsNewRenderer {
    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint textPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Paint accentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF tempRect = new RectF();
    private final float dp;

    public WhatsNewRenderer(float dp) {
        this.dp = dp;
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeCap(Paint.Cap.ROUND);
    }

    public void drawBackgroundDim(Canvas canvas, float w, float h) {
        PaintUtils.setupFillPaint(bgPaint, 0xCC000000);
        canvas.drawRect(0, 0, w, h, bgPaint);
    }

    public void drawDialogBody(Canvas canvas, RectF dialogRect, int accentColor) {
        // 1. Shadow/Glow
        PaintUtils.applyShadow(null, bgPaint, 30, 0, 10, 0xAA000000);
        bgPaint.setColor(0xFF0F0F12);
        canvas.drawRoundRect(dialogRect, 28 * dp, 28 * dp, bgPaint);
        bgPaint.clearShadowLayer();

        // 2. Glass Gradient
        int[] glassColors = {0xFF202025, 0xFF121216, 0xFF08080A};
        PaintUtils.setGradient(bgPaint, dialogRect.left, dialogRect.top, dialogRect.right, dialogRect.bottom, glassColors, Shader.TileMode.CLAMP);
        canvas.drawRoundRect(dialogRect, 28 * dp, 28 * dp, bgPaint);
        bgPaint.setShader(null);

        // 3. Border
        PaintUtils.setupStrokePaint(null, borderPaint, accentColor, 1.5f);
        borderPaint.setStrokeWidth(1.5f * dp);
        borderPaint.setAlpha(60);
        canvas.drawRoundRect(dialogRect, 28 * dp, 28 * dp, borderPaint);
    }

    public void drawHeader(Canvas canvas, RectF dialogRect, String title, int accentColor) {
        float centerX = dialogRect.centerX();
        float topY = dialogRect.top + 40 * dp;

        // Icon Glow
        PaintUtils.setupFillPaint(accentPaint, accentColor);
        accentPaint.setAlpha(20);
        canvas.drawCircle(centerX, topY, 40 * dp, accentPaint);
        
        Icons.setTint(accentColor);
        float headerIconSize = 28 * dp;
        tempRect.set(centerX - headerIconSize, topY - headerIconSize, centerX + headerIconSize, topY + headerIconSize);
        Icons.draw(canvas, IconType.STAR, tempRect);
        Icons.clearTint();

        PaintUtils.setupTextPaint(null, textPaint, Color.WHITE, 24f, PaintUtils.TF_BLACK, Paint.Align.CENTER);
        textPaint.setTextSize(24 * dp);
        canvas.drawText(title, centerX, topY + 60 * dp, textPaint);
        
        // Divider
        accentPaint.setAlpha(40);
        canvas.drawLine(dialogRect.left + 40 * dp, topY + 80 * dp, dialogRect.right - 40 * dp, topY + 80 * dp, accentPaint);
    }

    public float calculateTotalHeight(List<Feature> features, float dialogWidth) {
        float headerHeight = 130 * dp; 
        float buttonSectionHeight = 100 * dp; 
        
        float padding = 32 * dp;
        float iconSize = 32 * dp;
        float maxTextWidth = dialogWidth - (padding * 2 + iconSize + 16 * dp);
        
        float featuresHeight = 0;
        textPaint.setTextSize(13 * dp);
        textPaint.setTypeface(PaintUtils.TF_NORMAL);

        for (Feature feature : features) {
            StaticLayout layout = StaticLayout.Builder.obtain(feature.description, 0, feature.description.length(), textPaint, (int) maxTextWidth)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(2 * dp, 1.0f)
                    .build();
            
            featuresHeight += Math.max(iconSize, layout.getHeight() + 28 * dp) + 32 * dp;
        }
        
        return headerHeight + featuresHeight + buttonSectionHeight;
    }

    public float drawFeatureList(Canvas canvas, RectF dialogRect, List<Feature> features, float startY) {
        float currentY = startY;
        float padding = 32 * dp;
        float iconSize = 32 * dp;
        float textX = dialogRect.left + padding + iconSize + 16 * dp;
        float maxTextWidth = dialogRect.width() - (padding * 2 + iconSize + 16 * dp);

        for (Feature feature : features) {
            Icons.setTint(feature.color);
            tempRect.set(dialogRect.left + padding, currentY, dialogRect.left + padding + iconSize, currentY + iconSize);
            Icons.draw(canvas, feature.icon, tempRect);
            Icons.clearTint();

            PaintUtils.setupTextPaint(null, textPaint, Color.WHITE, 15f, PaintUtils.TF_BOLD, Paint.Align.LEFT);
            textPaint.setTextSize(15 * dp);
            canvas.drawText(feature.title, textX, currentY + 20 * dp, textPaint);

            textPaint.setTypeface(PaintUtils.TF_NORMAL);
            textPaint.setTextSize(13 * dp);
            textPaint.setColor(0xBBFFFFFF);
            
            StaticLayout layout = StaticLayout.Builder.obtain(feature.description, 0, feature.description.length(), textPaint, (int) maxTextWidth)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(2 * dp, 1.0f)
                    .build();
            
            canvas.save();
            canvas.translate(textX, currentY + 28 * dp);
            layout.draw(canvas);
            canvas.restore();

            currentY += Math.max(iconSize, layout.getHeight() + 28 * dp) + 32 * dp;
        }
        return currentY;
    }

    public void drawButton(Canvas canvas, RectF rect, String text, int color, float scale) {
        canvas.save();
        canvas.scale(scale, scale, rect.centerX(), rect.centerY());
        
        bgPaint.setColor(color);
        PaintUtils.applyShadow(null, bgPaint, 15, 0, 5, (color & 0x66FFFFFF));
        canvas.drawRoundRect(rect, 15 * dp, 15 * dp, bgPaint);
        bgPaint.clearShadowLayer();

        PaintUtils.setupTextPaint(null, textPaint, Color.WHITE, 16f, PaintUtils.TF_BLACK, Paint.Align.CENTER);
        textPaint.setTextSize(16 * dp);
        float textY = rect.centerY() - (textPaint.descent() + textPaint.ascent()) / 2;
        canvas.drawText(text, rect.centerX(), textY, textPaint);
        
        canvas.restore();
    }

    public static class Feature {
        public String title;
        public String description;
        public IconType icon;
        public int color;

        public Feature(String title, String description, IconType icon, int color) {
            this.title = title;
            this.description = description;
            this.icon = icon;
            this.color = color;
        }
    }
}
