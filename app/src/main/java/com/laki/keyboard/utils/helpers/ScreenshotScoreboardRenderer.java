package com.laki.keyboard.utils.helpers;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Region;
import android.graphics.Shader;

import com.laki.keyboard.ui.views.BubbleView;

public final class ScreenshotScoreboardRenderer {

    private ScreenshotScoreboardRenderer() {
    }

    public static void drawAmazingBrickTopScoreArt(Bitmap bitmap, String scoreText, boolean isHighScore) {
        String labelText = isHighScore ? "HIGH SCORE" : "SCORE";
        drawDynamicScoreboard(bitmap, scoreText, "Amazing Brick", labelText, null, null, null);
    }

    public static void drawAmazingBrickTopScoreArt(Bitmap bitmap, String scoreText, int themeColor, boolean isHighScore) {
        String labelText = isHighScore ? "HIGH SCORE" : "SCORE";
        drawDynamicScoreboard(bitmap, scoreText, "Amazing Brick", labelText, null, null, null);
    }

    public static void drawWordBoardTopScoreArt(Bitmap bitmap, String scoreText, int themeColor, boolean isHighScore) {
        String labelText = isHighScore ? "HIGH SCORE" : "SCORE";
        drawDynamicScoreboard(bitmap, scoreText, "Word Board", labelText, null, null, null);
    }

    public static void drawWordBoardTopScoreArt(Bitmap bitmap, String scoreText, boolean isHighScore) {
        String labelText = isHighScore ? "HIGH SCORE" : "SCORE";
        drawDynamicScoreboard(bitmap, scoreText, "Word Board", labelText, null, null, null);
    }

    public static void drawDynamicScoreboard(
            Bitmap bitmap,
            String scoreText,
            String gameName,
            String labelText,
            int[] labelGradient,
            int[] scoreGradient,
            int[] footerGradient
    ) {
        if (bitmap == null || scoreText == null || gameName == null || labelText == null) return;

        float width = bitmap.getWidth();
        float height = bitmap.getHeight();
        if (width <= 0f || height <= 0f) return;

        Canvas canvas = new Canvas(bitmap);
 
        float cardW = width * 0.60f;
        float cardH = cardW * 1.30f;
        float marginX = width * 0.08f;
        float marginY = width * 0.04f; // Smaller top margin to "move snap upward"
        
        float cardRotation = -5.0f;
        float cardCenterX = marginX + cardW * 0.5f;
        float cardCenterY = marginY + cardH * 0.5f;
        
        RectF polaroidRect = new RectF(marginX, marginY, marginX + cardW, marginY + cardH);
        float innerMargin = cardW * 0.08f;
        // Adjust photo area to be slightly higher on the card
        RectF photoRect = new RectF(
                polaroidRect.left + innerMargin,
                polaroidRect.top + innerMargin,
                polaroidRect.right - innerMargin,
                polaroidRect.bottom - cardH * 0.35f
        );

        // --- 2. DARK OVERLAY WITH HOLE ---
        canvas.save();
        canvas.rotate(cardRotation, cardCenterX, cardCenterY);
        canvas.clipRect(photoRect, Region.Op.DIFFERENCE);
        
        Paint overlayPaint = new Paint();
        overlayPaint.setColor(0xAA000000); 
        canvas.drawRect(-width, -height, width * 2, height * 2, overlayPaint);
        canvas.restore();

        // --- 3. DRAW POLAROID FRAME & CONTENT ---
        canvas.save();
        canvas.rotate(cardRotation, cardCenterX, cardCenterY);
        
        // 3a. Main Polaroid Body with refined shadow
        Paint framePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        framePaint.setColor(Color.WHITE);
        framePaint.setShadowLayer(25f, 8, 8, 0x88000000);
        canvas.drawRoundRect(polaroidRect, 6, 6, framePaint);
        
        // 3b. Photo Hole Recessed Border
        Paint holeBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        holeBorderPaint.setStyle(Paint.Style.STROKE);
        holeBorderPaint.setColor(0x1A000000);
        holeBorderPaint.setStrokeWidth(2f);
        canvas.drawRect(photoRect, holeBorderPaint);

        // 3c. Header Box (Name & Score) - Card Style
        // Increased height to 0.52f to accommodate larger text and more spacing
        RectF headerBg = new RectF(photoRect.left + 12, photoRect.top + 12, photoRect.right - 12, photoRect.top + photoRect.height() * 0.52f);
        Paint whiteBoxPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        whiteBoxPaint.setColor(Color.WHITE);
        whiteBoxPaint.setShadowLayer(10f, 0, 4, 0x33000000);
        canvas.drawRoundRect(headerBg, 8, 8, whiteBoxPaint);
        
        // Subtle Border for Header Box
        Paint innerBorder = new Paint(Paint.ANTI_ALIAS_FLAG);
        innerBorder.setStyle(Paint.Style.STROKE);
        innerBorder.setColor(0xFFF0F0F0);
        innerBorder.setStrokeWidth(1.5f);
        canvas.drawRoundRect(headerBg, 8, 8, innerBorder);

        // Format name to ensure spaces (e.g. AmazingBrick -> AMAZING BRICK)
        String formattedName = gameName.replaceAll("([a-z])([A-Z])", "$1 $2")
                .trim()
                .toUpperCase(java.util.Locale.US);

        float padding = 18;
        float verticalGap = 22; // Significantly increased gap
        float availableH = headerBg.height() - (padding * 2) - verticalGap;
        float rowHeight = availableH / 2f;

        // Game Name - Increased height to match score
        RectF imgTitleRect = new RectF(headerBg.left + 15, headerBg.top + padding, headerBg.right - 15, headerBg.top + padding + rowHeight);
        Paint darkText = new Paint(Paint.ANTI_ALIAS_FLAG);
        darkText.setColor(0xFF1A1A1A);
        // Using consistent padding ratio for uniform look
        BubbleView.drawBubbleGlyphText(canvas, imgTitleRect, formattedName, darkText, Color.TRANSPARENT, 0.04f, 0.92f, 0.04f);

        // Score below Name - Same height as Title
        RectF imgScoreRect = new RectF(headerBg.left + 15, imgTitleRect.bottom + verticalGap, headerBg.right - 15, imgTitleRect.bottom + verticalGap + rowHeight);
        Paint orangePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        orangePaint.setColor(0xFFFF7043); // Deep Coral Orange
        BubbleView.drawBubbleGlyphText(canvas, imgScoreRect, "SCORE : " + scoreText, orangePaint, Color.TRANSPARENT, 0.03f, 0.92f, 0.04f);

        // 3d. Status Label Strip (Physical Ribbon Style)
        float stripH = cardH * 0.12f;
        RectF statusStrip = new RectF(
                polaroidRect.left + innerMargin * 1.5f,
                polaroidRect.bottom - cardH * 0.20f,
                polaroidRect.right - innerMargin * 1.5f,
                polaroidRect.bottom - cardH * 0.20f + stripH
        );
        
        Paint stripPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        int stripColor = labelText.toUpperCase().contains("HIGH") ? 0xFFE91E63 : 0xFFF44336; // Pink or Red
        stripPaint.setColor(stripColor);
        stripPaint.setShadowLayer(6f, 0, 3, 0x44000000);
        canvas.drawRoundRect(statusStrip, 4, 4, stripPaint);

        // Status Text on the Strip (Pure White)
        String statusText = labelText.toUpperCase().contains("HIGH") ? "NEW BEST!" : "GAME OVER";
        Paint statusTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        statusTextPaint.setColor(Color.WHITE);
        BubbleView.drawBubbleGlyphText(canvas, statusStrip, statusText, statusTextPaint, Color.TRANSPARENT, 0.04f, 0.85f, 0.04f);
        
        canvas.restore();
        float footerY = marginY + cardH + 20; 
        RectF footerRect = new RectF(marginX, footerY, marginX + cardW, footerY + height * 0.07f);
        Paint footerTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        footerTextPaint.setColor(Color.WHITE);
        BubbleView.drawBubbleGlyphText(canvas, footerRect, "CAN YOU BEAT ME ?", footerTextPaint, 0xFF000000, 0.04f, 0.9f, 0.04f);
    }
    
    public static void applyGradientToPaint(Paint paint, float y, int[] gradient) {
        if (gradient != null && gradient.length >= 2) {
            Shader shader = new LinearGradient(0, y - 50, 0, y,
                    gradient, null, Shader.TileMode.CLAMP);
            paint.setShader(shader);
        } else if (gradient != null && gradient.length == 1) {
            paint.setColor(gradient[0]);
        }
    }

    public static int[] generateGradientFromColor(int color) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        float h = hsv[0];
        float s = hsv[1];
        float v = hsv[2];
        
        float vBright = Math.min(1.0f, v + 0.4f);
        float vDark = Math.max(0.4f, v - 0.1f);
        
        hsv[0] = h;
        hsv[1] = s * 1.1f;
        hsv[2] = vBright;
        int colorStart = Color.HSVToColor(hsv);
        
        hsv[2] = vDark;
        int colorEnd = Color.HSVToColor(hsv);
        
        return new int[]{colorStart, colorEnd};
    }
}
