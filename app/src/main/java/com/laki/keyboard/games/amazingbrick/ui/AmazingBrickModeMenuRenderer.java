package com.laki.keyboard.games.amazingbrick.ui;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;

import com.laki.keyboard.games.amazingbrick.effects.FloatingBrick;
import com.laki.keyboard.utils.ui.PaintUtils;

import java.util.List;

final class AmazingBrickModeMenuRenderer {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    void drawBackground(Canvas canvas, int width, int height, List<FloatingBrick> floatingBricks) {
        PaintUtils.setupFillPaint(cardPaint, Color.TRANSPARENT);
        cardPaint.setShader(new LinearGradient(
                0,
                0,
                width,
                height,
                new int[]{0xFFF7FBFF, 0xFFF1F8FF, 0xFFFDFEFE},
                new float[]{0f, 0.55f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRect(0, 0, width, height, cardPaint);
        cardPaint.setShader(null);

        PaintUtils.setupFillPaint(paint, Color.TRANSPARENT);
        paint.setShader(new RadialGradient(
                width * 0.5f,
                height * 0.48f,
                Math.max(width, height) * 0.42f,
                new int[]{0x1224C8FF, 0x00000000},
                new float[]{0f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawCircle(width * 0.5f, height * 0.48f, Math.max(width, height) * 0.42f, paint);
        paint.setShader(null);

        PaintUtils.setupFillPaint(paint, Color.TRANSPARENT);
        for (FloatingBrick brick : floatingBricks) {
            brick.update(width, height);
            paint.setColor(brick.color);
            paint.setAlpha(14);
            canvas.save();
            canvas.rotate(brick.rotation, brick.x + brick.size / 2f, brick.y + brick.size / 2f);
            canvas.drawRect(brick.x, brick.y, brick.x + brick.size, brick.y + brick.size, paint);
            canvas.restore();
        }
        paint.setAlpha(255);
    }

    void drawUI(
            Canvas canvas,
            int width,
            int height,
            float scrollY,
            List<AmazingBrickModeButton> modeButtons,
            AmazingBrickModeButton pressedButton,
            RectF backButtonRect,
            boolean isBackButtonPressed
    ) {
        float cx = width / 2f;
        float h = height;

        drawHeader(canvas, cx, h);
        layoutAndDrawModeCards(canvas, width, h, scrollY, modeButtons, pressedButton);
        layoutAndDrawBackButton(canvas, width, h, backButtonRect, isBackButtonPressed);
    }

    private void drawHeader(Canvas canvas, float cx, float h) {
        PaintUtils.setupTextPaint(null, paint, 0xFF183246, h * 0.05f, PaintUtils.TF_BLACK, Paint.Align.CENTER);
        canvas.drawText("SELECT MODE", cx, h * 0.11f, paint);

        PaintUtils.setupFillPaint(paint, 0xFF24B9F2);
        float lineWidth = 60f;
        canvas.drawRoundRect(cx - lineWidth / 2f, h * 0.125f, cx + lineWidth / 2f, h * 0.132f, 4, 4, paint);
    }

    private void layoutAndDrawModeCards(
            Canvas canvas,
            int width,
            float height,
            float scrollY,
            List<AmazingBrickModeButton> modeButtons,
            AmazingBrickModeButton pressedButton
    ) {
        float cx = width / 2f;
        float startY = height * 0.18f + scrollY;
        float cardWidth = width * 0.88f;
        float cardHeight = height * 0.125f;
        float spacing = height * 0.02f;

        for (int i = 0; i < modeButtons.size(); i++) {
            AmazingBrickModeButton button = modeButtons.get(i);
            float top = startY + i * (cardHeight + spacing);
            button.rect.set(cx - cardWidth / 2f, top, cx + cardWidth / 2f, top + cardHeight);

            if (button.rect.bottom > 0 && button.rect.top < height) {
                drawModeCard(canvas, button, button == pressedButton);
            }
        }
    }

    private void layoutAndDrawBackButton(Canvas canvas, int width, float height, RectF backButtonRect, boolean isBackButtonPressed) {
        float cx = width / 2f;
        float backWidth = width * 0.45f;
        float backHeight = height * 0.065f;
        backButtonRect.set(cx - backWidth / 2f, height * 0.88f, cx + backWidth / 2f, height * 0.88f + backHeight);
        drawBackButton(canvas, backButtonRect, isBackButtonPressed);
    }

    private void drawModeCard(Canvas canvas, AmazingBrickModeButton button, boolean isPressed) {
        RectF rect = button.rect;
        float radius = 42f;
        float pressScale = isPressed ? 0.96f : 1.0f;

        canvas.save();
        canvas.scale(pressScale, pressScale, rect.centerX(), rect.centerY());

        int solidTop = AmazingBrickModeUiColors.mixWithWhite(button.mode.getPrimaryColor(), 0.68f);
        int solidBottom = AmazingBrickModeUiColors.mixWithWhite(button.mode.getBackgroundColor(), 0.58f);

        cardPaint.setShadowLayer(isPressed ? 10 : 18, 0, 8, Color.argb(24, 39, 113, 171));
        cardPaint.setShader(new LinearGradient(
                rect.left,
                rect.top,
                rect.right,
                rect.bottom,
                new int[]{
                        solidTop,
                        solidBottom,
                        AmazingBrickModeUiColors.darken(solidBottom, 0.94f)
                },
                new float[]{0f, 0.58f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(rect, radius, radius, cardPaint);
        cardPaint.setShader(null);
        cardPaint.clearShadowLayer();

        paint.setColor(AmazingBrickModeUiColors.mix(button.mode.getPrimaryColor(), 0xFFFFFFFF, 0.1f));
        canvas.save();
        canvas.clipRect(rect.left, rect.top, rect.left + 16, rect.bottom);
        canvas.drawRoundRect(rect, radius, radius, paint);
        canvas.restore();

        PaintUtils.setupStrokePaint(null, strokePaint, AmazingBrickModeUiColors.mix(button.mode.getPrimaryColor(), 0xFFFFFFFF, 0.45f), 2.2f);
        canvas.drawRoundRect(rect, radius, radius, strokePaint);

        PaintUtils.setupFillPaint(paint, 0x90FFFFFF);
        canvas.drawRoundRect(rect.left + 12, rect.top + 10, rect.right - 12, rect.top + 16, 8, 8, paint);

        float textStartX = rect.left + 50;
        int textColor = 0xFF183246;

        PaintUtils.setupTextPaint(null, paint, textColor, rect.height() * 0.28f, PaintUtils.TF_BLACK, Paint.Align.LEFT);
        canvas.drawText(button.mode.getName().toUpperCase(), textStartX, rect.centerY() - 5, paint);

        PaintUtils.setupTextPaint(null, paint, textColor, rect.height() * 0.15f, PaintUtils.TF_MEDIUM, Paint.Align.LEFT);
        paint.setAlpha(175);
        canvas.drawText(button.mode.getDescription(), textStartX, rect.centerY() + rect.height() * 0.25f, paint);
        paint.setAlpha(255);

        PaintUtils.setupStrokePaint(null, paint, AmazingBrickModeUiColors.mix(button.mode.getPrimaryColor(), 0xFF1B4461, 0.28f), 5f);
        paint.setAlpha(255);
        float arrowX = rect.right - 55;
        float arrowY = rect.centerY();
        float arrowSize = 12;
        canvas.drawLine(arrowX - arrowSize, arrowY - arrowSize, arrowX, arrowY, paint);
        canvas.drawLine(arrowX - arrowSize, arrowY + arrowSize, arrowX, arrowY, paint);
        PaintUtils.setupFillPaint(paint, AmazingBrickModeUiColors.mix(button.mode.getPrimaryColor(), 0xFF1B4461, 0.28f));
        paint.setAlpha(255);

        canvas.restore();
    }

    private void drawBackButton(Canvas canvas, RectF backButtonRect, boolean isPressed) {
        float radius = backButtonRect.height() / 2f;
        float pressScale = isPressed ? 0.94f : 1.0f;

        canvas.save();
        canvas.scale(pressScale, pressScale, backButtonRect.centerX(), backButtonRect.centerY());

        cardPaint.setShadowLayer(18, 0, 8, Color.argb(24, 39, 113, 171));
        cardPaint.setShader(new LinearGradient(
                backButtonRect.left,
                backButtonRect.top,
                backButtonRect.right,
                backButtonRect.bottom,
                new int[]{0xFF99D8FF, 0xFF67B8EB},
                null,
                Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(backButtonRect, radius, radius, cardPaint);
        cardPaint.setShader(null);
        cardPaint.clearShadowLayer();

        PaintUtils.setupStrokePaint(null, strokePaint, 0xFF418EC1, 2.5f);
        canvas.drawRoundRect(backButtonRect, radius, radius, strokePaint);

        PaintUtils.setupStrokePaint(null, paint, 0xFF15405C, 4f);
        float arrowX = backButtonRect.left + 45;
        float arrowSize = 8;
        canvas.drawLine(arrowX, backButtonRect.centerY(), arrowX - arrowSize, backButtonRect.centerY(), paint);
        canvas.drawLine(arrowX - arrowSize, backButtonRect.centerY(), arrowX - arrowSize + 6, backButtonRect.centerY() - 6, paint);
        canvas.drawLine(arrowX - arrowSize, backButtonRect.centerY(), arrowX - arrowSize + 6, backButtonRect.centerY() + 6, paint);

        PaintUtils.setupTextPaint(null, paint, 0xFF15405C, backButtonRect.height() * 0.35f, PaintUtils.TF_BLACK, Paint.Align.CENTER);
        canvas.drawText("BACK", backButtonRect.centerX() + 10, backButtonRect.centerY() + paint.getTextSize() / 2.5f, paint);

        canvas.restore();
    }
}
