package com.laki.keyboard.games.amazingbrick.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;

import com.laki.keyboard.games.amazingbrick.effects.FloatingBrick;
import com.laki.keyboard.utils.ui.PaintUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AmazingBrickMenuView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint buttonPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint accentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF startButtonRect = new RectF();
    private final List<RectF> colorButtons = new ArrayList<>();
    private final int[] colors = {Color.BLACK, Color.RED, Color.GREEN, Color.BLUE, Color.MAGENTA, Color.CYAN};
    
    private int highscore = 0;
    private int selectedColor = Color.BLACK;
    private OnMenuListener listener;
    
    // For background animation
    private final List<FloatingBrick> floatingBricks = new ArrayList<>();
    private final Random random = new Random();

    public interface OnMenuListener {
        void onOpenModeMenu();
        void onColorSelected(int color);
    }

    public AmazingBrickMenuView(Context context) {
        super(context);
        initBackground();
    }

    private void initBackground() {
        for (int i = 0; i < 15; i++) {
            floatingBricks.add(new FloatingBrick());
        }
    }

    public void setHighscore(int score) {
        this.highscore = score;
        invalidate();
    }

    public void setSelectedColor(int color) {
        this.selectedColor = color;
        invalidate();
    }

    public void setListener(OnMenuListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        updateAndDrawBackground(canvas);
        drawUI(canvas);
        
        invalidate(); // For background animation
    }

    private void updateAndDrawBackground(Canvas canvas) {
        PaintUtils.setupFillPaint(buttonPaint, PaintUtils.COLOR_TRANSPARENT);
        PaintUtils.setGradient(
                buttonPaint,
                0,
                0,
                getWidth(),
                getHeight(),
                new int[]{0xFFF4F9FF, 0xFFEAF4FF, 0xFFF8FCFF},
                Shader.TileMode.CLAMP
        );
        canvas.drawRect(0, 0, getWidth(), getHeight(), buttonPaint);
        buttonPaint.setShader(null);

        accentPaint.setShader(new RadialGradient(
                getWidth() * 0.5f,
                getHeight() * 0.58f,
                Math.max(getWidth(), getHeight()) * 0.42f,
                new int[]{0x1824C8FF, 0x00000000},
                new float[]{0f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawCircle(getWidth() * 0.5f, getHeight() * 0.58f, Math.max(getWidth(), getHeight()) * 0.42f, accentPaint);
        accentPaint.setShader(null);

        PaintUtils.setupFillPaint(paint, PaintUtils.COLOR_TRANSPARENT);
        for (FloatingBrick brick : floatingBricks) {
            brick.update(getWidth(), getHeight());
            paint.setColor(brick.color);
            paint.setAlpha(18);
            canvas.save();
            canvas.rotate(brick.rotation, brick.x + brick.size / 2, brick.y + brick.size / 2);
            canvas.drawRect(brick.x, brick.y, brick.x + brick.size, brick.y + brick.size, paint);
            canvas.restore();
        }
    }

    private void drawUI(Canvas canvas) {
        float cx = getWidth() / 2f;
        float h = getHeight();

        // 1. Modern Title Styling
        PaintUtils.setupTextPaint(getContext(), paint, 0xFF183246, h * 0.08f / getResources().getDisplayMetrics().density, PaintUtils.TF_BLACK, Paint.Align.CENTER);
        paint.setShadowLayer(8, 0, 4, Color.argb(40, 0, 0, 0));
        canvas.drawText("AMAZING", cx, h * 0.15f, paint);
        canvas.drawText("BRICK", cx, h * 0.23f, paint);
        paint.clearShadowLayer();

        // 2. Highscore Display
        PaintUtils.setupTextPaint(getContext(), paint, 0xFF6C8191, h * 0.025f / getResources().getDisplayMetrics().density, PaintUtils.TF_MEDIUM, Paint.Align.CENTER);
        canvas.drawText("BEST SCORE", cx, h * 0.35f, paint);
        
        PaintUtils.setupTextPaint(getContext(), paint, 0xFF183246, h * 0.07f / getResources().getDisplayMetrics().density, PaintUtils.TF_BLACK, Paint.Align.CENTER);
        canvas.drawText(String.valueOf(highscore), cx, h * 0.43f, paint);

        // 3. Hero Start Button
        float btnW = getWidth() * 0.75f;
        float btnH = h * 0.08f;
        float btnRadius = 30f;
        float btnY = h * 0.55f;
        startButtonRect.set(cx - btnW / 2, btnY, cx + btnW / 2, btnY + btnH);
        drawHeroButton(canvas, startButtonRect, btnRadius, "START GAME");

        // 4. Color Selection Section
        float colorSectionY = h * 0.82f;
        PaintUtils.setupTextPaint(getContext(), paint, PaintUtils.COLOR_BLACK, h * 0.022f / getResources().getDisplayMetrics().density, PaintUtils.TF_MEDIUM, Paint.Align.CENTER);
        canvas.drawText("CHOOSE YOUR STYLE", cx, colorSectionY, paint);

        float size = h * 0.06f;
        float spacing = h * 0.02f;
        float totalW = (size * colors.length) + (spacing * (colors.length - 1));
        float startX = cx - totalW / 2f;
        float colorY = colorSectionY + h * 0.03f;

        colorButtons.clear();
        for (int i = 0; i < colors.length; i++) {
            RectF rect = new RectF(startX + i * (size + spacing), colorY, 
                                   startX + i * (size + spacing) + size, colorY + size);
            colorButtons.add(rect);

            // Draw shadow for color squares
            PaintUtils.setupFillPaint(paint, Color.argb(30, 0, 0, 0));
            canvas.drawRoundRect(rect.left, rect.top + 4, rect.right, rect.bottom + 4, 16, 16, paint);

            PaintUtils.setupFillPaint(paint, colors[i]);
            canvas.drawRoundRect(rect, 16, 16, paint);

            if (selectedColor == colors[i]) {
                PaintUtils.setupStrokePaint(getContext(), paint, 0xFFFF7675, 3f);
                canvas.drawRoundRect(rect, 16, 16, paint);
            }
        }
    }

    private void drawHeroButton(Canvas canvas, RectF rect, float radius, String label) {
        PaintUtils.setupFillPaint(buttonPaint, 0xFF7ABFEA);
        PaintUtils.applyShadow(getContext(), buttonPaint, 11f, 0f, 5f, Color.argb(34, 36, 114, 173));
        canvas.drawRoundRect(rect.left, rect.top + 9, rect.right, rect.bottom + 9, radius, radius, buttonPaint);
        buttonPaint.clearShadowLayer();

        PaintUtils.setupFillPaint(buttonPaint, PaintUtils.COLOR_TRANSPARENT);
        PaintUtils.setGradient(
                buttonPaint,
                rect.left,
                rect.top,
                rect.right,
                rect.bottom,
                new int[]{0xFFBEE8FF, 0xFF8FD0F7, 0xFF5CAFE5},
                Shader.TileMode.CLAMP
        );
        canvas.drawRoundRect(rect, radius, radius, buttonPaint);
        buttonPaint.setShader(null);

        PaintUtils.setupFillPaint(accentPaint, 0xFFF3FBFF);
        canvas.drawRoundRect(rect.left + 6, rect.top + 6, rect.right - 6, rect.top + 14, radius, radius, accentPaint);

        PaintUtils.setupFillPaint(accentPaint, PaintUtils.COLOR_TRANSPARENT);
        PaintUtils.setGradient(
                accentPaint,
                rect.left,
                rect.top,
                rect.right,
                rect.top,
                new int[]{0x00FFFFFF, 0x2BFFFFFF, 0x00FFFFFF},
                Shader.TileMode.CLAMP
        );
        canvas.save();
        canvas.clipRect(rect.left + 8, rect.top + 8, rect.right - 8, rect.top + rect.height() * 0.36f);
        canvas.drawRoundRect(rect, radius, radius, accentPaint);
        canvas.restore();
        accentPaint.setShader(null);

        PaintUtils.setupStrokePaint(getContext(), strokePaint, 0xFF428CC0, 1.5f);
        canvas.drawRoundRect(rect, radius, radius, strokePaint);

        float chipWidth = rect.height() * 0.72f;
        RectF chipRect = new RectF(rect.left + 18, rect.centerY() - chipWidth / 2, rect.left + 18 + chipWidth, rect.centerY() + chipWidth / 2);
        PaintUtils.setupFillPaint(buttonPaint, 0xFF2D85C4);
        canvas.drawRoundRect(chipRect, chipWidth / 2, chipWidth / 2, buttonPaint);
        PaintUtils.setupStrokePaint(getContext(), strokePaint, 0xFFCFF1FF, 1f);
        canvas.drawRoundRect(chipRect, chipWidth / 2, chipWidth / 2, strokePaint);

        PaintUtils.setupTextPaint(getContext(), paint, 0xFF123650, rect.height() * 0.3f / getResources().getDisplayMetrics().density, PaintUtils.TF_BLACK, Paint.Align.CENTER);
        paint.setShadowLayer(6, 0, 2, Color.argb(18, 19, 54, 80));
        canvas.drawText(label, rect.centerX() + rect.height() * 0.18f, rect.centerY() - rect.height() * 0.03f + paint.getTextSize() / 2.9f, paint);
        paint.clearShadowLayer();

        PaintUtils.setupTextPaint(getContext(), paint, 0xCC355B74, rect.height() * 0.16f / getResources().getDisplayMetrics().density, PaintUtils.TF_MEDIUM, Paint.Align.CENTER);
        canvas.drawText("Tap to choose your mode", rect.centerX() + rect.height() * 0.18f, rect.bottom - rect.height() * 0.16f, paint);

        PaintUtils.setupTextPaint(getContext(), paint, PaintUtils.COLOR_WHITE, chipRect.height() * 0.42f / getResources().getDisplayMetrics().density, PaintUtils.TF_BLACK, Paint.Align.CENTER);
        canvas.drawText(">", chipRect.centerX(), chipRect.centerY() + paint.getTextSize() / 3.2f, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            float x = event.getX();
            float y = event.getY();

            if (startButtonRect.contains(x, y)) {
                if (listener != null) listener.onOpenModeMenu();
                return true;
            }

            for (int i = 0; i < colorButtons.size(); i++) {
                if (colorButtons.get(i).contains(x, y)) {
                    selectedColor = colors[i];
                    if (listener != null) listener.onColorSelected(selectedColor);
                    invalidate();
                    return true;
                }
            }
        }
        return super.onTouchEvent(event);
    }
}


