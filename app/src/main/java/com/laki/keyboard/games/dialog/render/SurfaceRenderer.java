package com.laki.keyboard.games.dialog.render;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.RectF;
import android.graphics.Shader;

import com.laki.keyboard.games.dialog.config.GameDialogConfig;
import com.laki.keyboard.utils.ui.PaintUtils;

final class SurfaceRenderer {
    private final RenderResources r;

    SurfaceRenderer(RenderResources resources) {
        this.r = resources;
    }

    void draw(Canvas canvas, RectF dialogRect, GameDialogConfig config, float introProgress, float shimmerShift) {
        PaintUtils.applyShadow(null, r.bgPaint, 40, 0, 18, 0xB0000000);
        r.bgPaint.setColor(0xFF080A0F);
        canvas.drawRoundRect(dialogRect, 32 * r.dp, 32 * r.dp, r.bgPaint);
        r.bgPaint.clearShadowLayer();

        r.bgPaint.setShader(new LinearGradient(
                dialogRect.left,
                dialogRect.top,
                dialogRect.right,
                dialogRect.bottom,
                new int[]{config.surfaceHighlightColor, config.surfaceColor, 0xFF090B11},
                new float[]{0f, 0.45f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(dialogRect, 32 * r.dp, 32 * r.dp, r.bgPaint);
        r.bgPaint.setShader(null);

        drawDecorativePattern(canvas, dialogRect);
        drawTopShine(canvas, dialogRect, shimmerShift, introProgress);
        drawAccentStrip(canvas, dialogRect, config);

        r.borderPaint.setAlpha(56);
        r.borderPaint.setStrokeWidth(3 * r.dp);
        r.borderPaint.setColor(config.accentColor);
        canvas.drawRoundRect(dialogRect, 32 * r.dp, 32 * r.dp, r.borderPaint);

        r.borderPaint.setAlpha(200);
        r.borderPaint.setStrokeWidth(1.2f * r.dp);
        r.borderPaint.setColor(config.outlineColor);
        canvas.drawRoundRect(dialogRect, 32 * r.dp, 32 * r.dp, r.borderPaint);
    }

    private void drawTopShine(Canvas canvas, RectF rect, float shimmerShift, float introProgress) {
        float shineWidth = rect.width() * 0.45f;
        float startX = rect.left - shineWidth + ((rect.width() + shineWidth * 2f) * shimmerShift);
        r.tempRect.set(rect.left + 6 * r.dp, rect.top + 6 * r.dp, rect.right - 6 * r.dp, rect.top + 120 * r.dp);
        r.bgPaint.setShader(new LinearGradient(
                startX,
                r.tempRect.top,
                startX + shineWidth,
                r.tempRect.bottom,
                new int[]{0x00FFFFFF, 0x2AFFFFFF, 0x00FFFFFF},
                new float[]{0f, 0.5f, 1f},
                Shader.TileMode.CLAMP
        ));
        r.bgPaint.setAlpha((int) (255 * introProgress));
        canvas.save();
        canvas.clipRect(r.tempRect);
        canvas.drawRoundRect(rect, 32 * r.dp, 32 * r.dp, r.bgPaint);
        canvas.restore();
        r.bgPaint.setShader(null);
        r.bgPaint.setAlpha(255);
    }

    private void drawAccentStrip(Canvas canvas, RectF rect, GameDialogConfig config) {
        r.tempRect.set(rect.left + 18 * r.dp, rect.top + 16 * r.dp, rect.right - 18 * r.dp, rect.top + 20 * r.dp);
        r.bgPaint.setShader(new LinearGradient(
                r.tempRect.left,
                r.tempRect.top,
                r.tempRect.right,
                r.tempRect.top,
                new int[]{0x00FFFFFF, config.accentColor, 0x00FFFFFF},
                new float[]{0f, 0.5f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(r.tempRect, 8 * r.dp, 8 * r.dp, r.bgPaint);
        r.bgPaint.setShader(null);
    }

    private void drawDecorativePattern(Canvas canvas, RectF rect) {
        r.patternPaint.setColor(Color.WHITE);
        r.patternPaint.setAlpha(6);
        canvas.save();
        canvas.clipRect(rect);
        float step = 28 * r.dp;
        for (float i = rect.left - rect.height(); i < rect.right; i += step) {
            canvas.drawLine(i, rect.top, i + rect.height(), rect.bottom, r.patternPaint);
        }
        canvas.restore();
    }
}
