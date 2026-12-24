package com.laki.keyboard.games.dialog.render;

import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.RectF;
import android.graphics.Shader;

import com.laki.keyboard.games.dialog.config.GameDialogConfig;
import com.laki.keyboard.ui.views.BubbleView;
import com.laki.keyboard.utils.ui.PaintUtils;
import com.laki.keyboard.utils.ui.icon.Icons;

import java.util.Locale;

final class ContentRenderer {
    private final RenderResources r;

    ContentRenderer(RenderResources resources) {
        this.r = resources;
    }

    void drawHeaderIcon(Canvas canvas, RectF iconRect, GameDialogConfig config, float introProgress) {
        float cx = iconRect.centerX();
        float cy = iconRect.centerY();
        r.glowPaint.setColor(config.accentColor);
        r.glowPaint.setAlpha((int) (48 * introProgress));
        r.glowPaint.setMaskFilter(new BlurMaskFilter(16 * r.dp, BlurMaskFilter.Blur.NORMAL));
        canvas.drawCircle(cx, cy, iconRect.width() * 0.48f, r.glowPaint);
        r.glowPaint.setMaskFilter(null);

        r.chipPaint.setShader(new LinearGradient(
                iconRect.left,
                iconRect.top,
                iconRect.right,
                iconRect.bottom,
                new int[]{config.surfaceHighlightColor, config.surfaceColor},
                null,
                Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(iconRect, 26 * r.dp, 26 * r.dp, r.chipPaint);
        r.chipPaint.setShader(null);

        r.borderPaint.setColor(config.outlineColor);
        r.borderPaint.setStrokeWidth(1.2f * r.dp);
        canvas.drawRoundRect(iconRect, 26 * r.dp, 26 * r.dp, r.borderPaint);

        r.tempRect.set(iconRect.left + 15 * r.dp, iconRect.top + 15 * r.dp, iconRect.right - 15 * r.dp, iconRect.bottom - 15 * r.dp);
        Icons.setTint(config.accentColor);
        Icons.draw(canvas, config.iconType, r.tempRect);
        Icons.clearTint();
    }

    void drawTitle(Canvas canvas, String title, float centerX, float y, GameDialogConfig config) {
        // Auto-format game name: insert spaces before capitals (AmazingBrick -> Amazing Brick) 
        // and replace underscores/hyphens with spaces.
        String displayTitle = config.gameType
                .replaceAll("([a-z])([A-Z])", "$1 $2")
                .replace('_', ' ')
                .replace('-', ' ')
                .trim()
                .toUpperCase(Locale.US);

        float titleHeight = 28 * r.dp;
        float titleWidth = 260 * r.dp;
        r.tempRect.set(centerX - titleWidth / 2f, y - titleHeight * 0.85f, centerX + titleWidth / 2f, y + titleHeight * 0.15f);
        
        r.glowPaint.setColor(config.backgroundGlowColor);
        r.glowPaint.setAlpha(35);
        r.glowPaint.setMaskFilter(new BlurMaskFilter(12 * r.dp, BlurMaskFilter.Blur.NORMAL));
        canvas.drawRoundRect(r.tempRect, 14 * r.dp, 14 * r.dp, r.glowPaint);
        r.glowPaint.setMaskFilter(null);

        r.textPaint.reset();
        r.textPaint.setAntiAlias(true);
        r.textPaint.setColor(config.textPrimaryColor);
        r.textPaint.setStyle(android.graphics.Paint.Style.FILL);
        // Reduced gap ratio to 0.04f for a tighter, professional look
        BubbleView.drawBubbleGlyphText(canvas, r.tempRect, displayTitle, r.textPaint, Color.TRANSPARENT, 0.04f, 0.92f, 0.026f);
    }

    void drawSubtitle(Canvas canvas, String subtitle, float centerX, float y, float width, GameDialogConfig config) {
        if (subtitle == null || subtitle.isEmpty()) {
            return;
        }
        r.textPaint.setTextAlign(android.graphics.Paint.Align.CENTER);
        r.textPaint.setTextSize(12 * r.dp);
        r.textPaint.setColor(config.textSecondaryColor);
        r.textPaint.setTypeface(PaintUtils.TF_NORMAL);
        RenderMath.drawMultilineCenteredText(canvas, r.textPaint, subtitle, centerX, y, width, 16 * r.dp);
    }

    void drawStatBlock(Canvas canvas, RectF rect, String label, String value, GameDialogConfig config, boolean highlight) {
        r.chipPaint.setShader(new LinearGradient(
                rect.left,
                rect.top,
                rect.right,
                rect.bottom,
                new int[]{RenderMath.withAlpha(config.surfaceHighlightColor, 240), RenderMath.withAlpha(config.surfaceColor, 230)},
                null,
                Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(rect, 22 * r.dp, 22 * r.dp, r.chipPaint);
        r.chipPaint.setShader(null);

        r.borderPaint.setStrokeWidth(1 * r.dp);
        r.borderPaint.setColor(highlight ? config.accentColor : config.outlineColor);
        r.borderPaint.setAlpha(highlight ? 90 : 70);
        canvas.drawRoundRect(rect, 22 * r.dp, 22 * r.dp, r.borderPaint);

        float labelY = rect.top + 25 * r.dp;
        r.textPaint.setTextAlign(android.graphics.Paint.Align.LEFT);
        r.textPaint.setTextSize(10 * r.dp);
        r.textPaint.setColor(config.textSecondaryColor);
        r.textPaint.setTypeface(PaintUtils.TF_BOLD);
        canvas.drawText(label, rect.left + 16 * r.dp, labelY, r.textPaint);

        r.tempRect.set(
                rect.left + 14 * r.dp,
                rect.top + 34 * r.dp,
                rect.right - 14 * r.dp,
                rect.bottom - 10 * r.dp
        );
        r.textPaint.reset();
        r.textPaint.setAntiAlias(true);
        r.textPaint.setColor(config.textPrimaryColor);
        r.textPaint.setStyle(android.graphics.Paint.Style.FILL);
        // Reduced gap to 0.03f for stats to make them more compact
        BubbleView.drawBubbleGlyphText(canvas, r.tempRect, value, r.textPaint, Color.TRANSPARENT, 0.03f, 0.94f, 0.026f);

        if (highlight) {
            r.bgPaint.setColor(RenderMath.withAlpha(config.accentColor, 38));
            r.tempRect.set(rect.left + 16 * r.dp, rect.bottom - 13 * r.dp, rect.left + 62 * r.dp, rect.bottom - 9 * r.dp);
            canvas.drawRoundRect(r.tempRect, 8 * r.dp, 8 * r.dp, r.bgPaint);
        }
    }

    void drawButton(Canvas canvas, RectF rect, String text, GameDialogConfig config, boolean isPrimary, float scale) {
        canvas.save();
        canvas.scale(scale, scale, rect.centerX(), rect.centerY());

        if (isPrimary) {
            PaintUtils.applyShadow(null, r.bgPaint, 18, 0, 8, RenderMath.withAlpha(config.accentColor, 120));
            r.bgPaint.setShader(new LinearGradient(
                    rect.left,
                    rect.top,
                    rect.right,
                    rect.bottom,
                    new int[]{config.accentColor, config.accentColorDark},
                    null,
                    Shader.TileMode.CLAMP
            ));
        } else {
            r.bgPaint.setColor(config.secondaryButtonColor);
            r.bgPaint.setShader(null);
        }

        canvas.drawRoundRect(rect, 18 * r.dp, 18 * r.dp, r.bgPaint);
        r.bgPaint.setShader(null);
        r.bgPaint.clearShadowLayer();

        r.borderPaint.setStrokeWidth(1 * r.dp);
        r.borderPaint.setColor(isPrimary ? RenderMath.withAlpha(0xFFFFFFFF, 90) : config.outlineColor);
        r.borderPaint.setAlpha(140);
        canvas.drawRoundRect(rect, 18 * r.dp, 18 * r.dp, r.borderPaint);

        r.textPaint.setTextAlign(android.graphics.Paint.Align.CENTER);
        r.textPaint.setColor(isPrimary ? config.primaryButtonTextColor : config.secondaryButtonTextColor);
        r.textPaint.setTextSize(isPrimary ? 15 * r.dp : 13 * r.dp);
        r.textPaint.setTypeface(PaintUtils.TF_BOLD);
        float textY = rect.centerY() - (r.textPaint.descent() + r.textPaint.ascent()) / 2f;
        canvas.drawText(text, rect.centerX(), textY, r.textPaint);
        canvas.restore();
    }
}
