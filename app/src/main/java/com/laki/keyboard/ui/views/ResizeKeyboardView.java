package com.laki.keyboard.ui.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.Variables;
import com.laki.keyboard.utils.ui.PaintUtils;

public class ResizeKeyboardView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF doneButton = new RectF();
    private final RectF resetButton = new RectF();
    private final float density = Variables.density;
    private final int minH = (int) (150 * density);
    private final int maxH = (int) (450 * density);
    private final float handleTouchArea = 60 * density;

    private int currentKeyboardHeight;
    private float lastY;

    public interface OnResizeListener {
        void onHeightChanged(int newHeight);
        void onResizeDone();
        void onResizeReset();
    }

    private OnResizeListener listener;

    public ResizeKeyboardView(Context context) {
        super(context);
        init();
    }

    public ResizeKeyboardView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        PaintUtils.setupTextPaint(getContext(), textPaint, Color.WHITE, 14f, PaintUtils.TF_BOLD, Paint.Align.CENTER);
    }

    public void setOnResizeListener(OnResizeListener listener) {
        this.listener = listener;
    }

    public void setCurrentHeight(int height) {
        this.currentKeyboardHeight = height;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // 1. Subtle dimming
        canvas.drawColor(0x77000000);

        // 2. Main selection frame
        PaintUtils.setupStrokePaint(getContext(), paint, Variables.COLOR_ACCENT, 2.5f);
        float frameMargin = 4 * density;
        canvas.drawRect(frameMargin, frameMargin, getWidth() - frameMargin, getHeight() - frameMargin, paint);

        // 3. Handles
        paint.setStyle(Paint.Style.FILL);
        float dotRadius = 6 * density;
        canvas.drawCircle(getWidth() / 2f, frameMargin, dotRadius, paint);
        canvas.drawCircle(getWidth() / 2f, getHeight() - frameMargin, dotRadius, paint);
        canvas.drawCircle(frameMargin, getHeight() / 2f, dotRadius, paint);
        canvas.drawCircle(getWidth() - frameMargin, getHeight() / 2f, dotRadius, paint);

        // 4. Instruction Text
        textPaint.setTextSize(Method.dpToPx(getContext(), 16f));
        PaintUtils.applyShadow(getContext(), textPaint, 4f, 0, 0, Color.BLACK);
        canvas.drawText("Resize Keyboard", getWidth() / 2f, getHeight() / 2f - 45 * density, textPaint);
        textPaint.clearShadowLayer();

        // 5. Buttons
        float btnW = 110 * density;
        float btnH = 42 * density;
        float spacing = 20 * density;
        float centerY = getHeight() / 2f + 15 * density;

        resetButton.set(getWidth() / 2f - btnW - spacing / 2f, centerY - btnH / 2f,
                       getWidth() / 2f - spacing / 2f, centerY + btnH / 2f);
        PaintUtils.setupFillPaint(paint, 0xFF333333);
        canvas.drawRoundRect(resetButton, btnH / 2f, btnH / 2f, paint);
        textPaint.setTextSize(Method.dpToPx(getContext(), 14f));
        canvas.drawText("RESET", resetButton.centerX(), resetButton.centerY() + 5 * density, textPaint);

        doneButton.set(getWidth() / 2f + spacing / 2f, centerY - btnH / 2f,
                      getWidth() / 2f + btnW + spacing / 2f, centerY + btnH / 2f);
        PaintUtils.setupFillPaint(paint, Variables.COLOR_ACCENT);
        canvas.drawRoundRect(doneButton, btnH / 2f, btnH / 2f, paint);
        canvas.drawText("DONE", doneButton.centerX(), doneButton.centerY() + 5 * density, textPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                lastY = event.getRawY();
                return true;

            case MotionEvent.ACTION_MOVE:
                float currentRawY = event.getRawY();
                float dy = currentRawY - lastY;
                if (y < handleTouchArea) {
                    int newHeight = currentKeyboardHeight - (int) dy;
                    if (newHeight >= minH && newHeight <= maxH) {
                        currentKeyboardHeight = newHeight;
                        if (listener != null) listener.onHeightChanged(currentKeyboardHeight);
                        lastY = currentRawY;
                        invalidate();
                    }
                }
                return true;

            case MotionEvent.ACTION_UP:
                if (doneButton.contains(x, y)) {
                    if (listener != null) listener.onResizeDone();
                    performClick();
                } else if (resetButton.contains(x, y)) {
                    if (listener != null) listener.onResizeReset();
                    performClick();
                }
                return true;
        }
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}
