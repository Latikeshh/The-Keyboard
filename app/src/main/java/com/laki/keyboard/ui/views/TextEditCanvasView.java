package com.laki.keyboard.ui.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.MotionEvent;

import com.laki.keyboard.models.EditKey;
import com.laki.keyboard.ui.canvas.BaseCanvasView;
import com.laki.keyboard.ui.theme.KawaiiThemeRenderer;
import com.laki.keyboard.ui.theme.SuaveWhiteThemeRenderer;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.ui.PaintUtils;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.Icons;

import java.util.ArrayList;
import java.util.List;

public class TextEditCanvasView extends BaseCanvasView {

    private final List<EditKey> keys = new ArrayList<>();
    private int keyColor;
    private int textColor;
    private int pressedKeyColor;
    private final RectF iconDrawRect = new RectF();

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable backspaceRunnable = new Runnable() {
        @Override
        public void run() {
            try {
                if (listener != null) {
                    listener.onAction("backspace");
                    handler.postDelayed(this, 100);
                }
            } catch (Exception e) {
                logE("Error in backspaceRunnable", e);
            }
        }
    };

    public interface OnTextEditEventListener {
        void onAction(String action);
    }

    private OnTextEditEventListener listener;

    public TextEditCanvasView(Context context, AttributeSet attrs) {
        super(context, attrs);
        try {
            updateColors();
            setupKeys();
        } catch (Exception e) {
            logE("Error in constructor", e);
        }
    }

    @Override
    public void updateColors() {
        try {
            keyColor = getPrimaryColor();
            textColor = getTextColor();
            pressedKeyColor = getSecondaryColor();
            invalidate();
        } catch (Exception e) {
            logE("Error in updateColors", e);
        }
    }

    private void setupKeys() {
        keys.clear();
        keys.add(new EditKey("Select All", "select_all", null));
        keys.add(new EditKey("Copy", "copy", null));
        keys.add(new EditKey("Paste", "paste", null));
        keys.add(new EditKey("Select", "select", null));
        keys.add(new EditKey(null, "up", IconType.UP));
        keys.add(new EditKey(null, "down", IconType.DOWN));
        keys.add(new EditKey(null, "left", IconType.LEFT));
        keys.add(new EditKey(null, "right", IconType.RIGHT));
        keys.add(new EditKey(null, "dleft", IconType.DLEFT));
        keys.add(new EditKey(null, "dright", IconType.DRIGHT));
        keys.add(new EditKey(null, "backspace", IconType.BACKSPACE));
    }

    public void setOnTextEditEventListener(OnTextEditEventListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        try {
            super.onSizeChanged(w, h, oldw, oldh);
            layoutKeys(w, h);
        } catch (Exception e) {
            logE("Error in onSizeChanged", e);
        }
    }

    private void layoutKeys(int width, int height) {
        try {
            float rowH = height / 4f;
            float colW = width / 4f;
            if (keys.isEmpty()) return;

            keys.get(6).bounds.set(0, 0, colW, rowH * 3);
            keys.get(4).bounds.set(colW, 0, colW * 2, rowH);
            keys.get(3).bounds.set(colW, rowH, colW * 2, rowH * 2);
            keys.get(5).bounds.set(colW, rowH * 2, colW * 2, rowH * 3);
            keys.get(7).bounds.set(colW * 2, 0, colW * 3, rowH * 3);
            keys.get(0).bounds.set(colW * 3, 0, colW * 4, rowH);
            keys.get(1).bounds.set(colW * 3, rowH, colW * 4, rowH * 2);
            keys.get(2).bounds.set(colW * 3, rowH * 2, colW * 4, rowH * 3);
            keys.get(8).bounds.set(0, rowH * 3, colW * 1.5f, rowH * 4);
            keys.get(9).bounds.set(colW * 1.5f, rowH * 3, colW * 3, rowH * 4);
            keys.get(10).bounds.set(colW * 3, rowH * 3, colW * 4, rowH * 4);
        } catch (Exception e) {
            logE("Error in layoutKeys", e);
        }
    }

    @Override
    protected void onSafeDraw(Canvas canvas) {
        drawLakiCard(canvas, new RectF(0, 0, getWidth(), getHeight()), Method.getBgClr(), 0);

        for (EditKey key : keys) {
            RectF rect = new RectF(key.bounds);
            rect.inset(dp(4), dp(4));
            
            if (KawaiiThemeRenderer.isKawaiiTheme()) {
                KawaiiThemeRenderer.drawKawaiiButton(canvas, rect, keyPaint, textPaint, key.label, key.icon, getContext(), key.isPressed);
                continue;
            }
            if (SuaveWhiteThemeRenderer.isSuaveWhiteTheme()) {
                SuaveWhiteThemeRenderer.drawSuaveButton(canvas, rect, keyPaint, textPaint, key.label, key.icon, getContext(), key.isPressed);
                continue;
            }

            PaintUtils.setupFillPaint(keyPaint, key.isPressed ? pressedKeyColor : keyColor);
            canvas.drawRoundRect(rect, dp(10), dp(10), keyPaint);

            if (key.label != null) {
                float targetWidth = rect.width() * 0.85f;
                float textSize = 13f;
                textPaint.setTextSize(textSize);
                while (textPaint.measureText(key.label) > targetWidth && textSize > 8.5f) {
                    textSize -= 0.5f;
                    textPaint.setTextSize(textSize);
                }
                PaintUtils.setupTextPaint(getContext(), textPaint, textColor, textSize, PaintUtils.TF_NORMAL, Paint.Align.CENTER);
                float textY = rect.centerY() - (textPaint.descent() + textPaint.ascent()) / 2;
                canvas.drawText(key.label, rect.centerX(), textY, textPaint);
            } else if (key.icon != null) {
                Icons.setTint(textColor);
                iconDrawRect.set(rect.centerX() - dp(22), rect.centerY() - dp(22), rect.centerX() + dp(22), rect.centerY() + dp(22));
                Icons.draw(canvas, key.icon, iconDrawRect);
                Icons.clearTint();
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                for (EditKey key : keys) {
                    if (key.bounds.contains(x, y)) {
                        key.isPressed = true;
                        if ("backspace".equals(key.action)) {
                            if (listener != null) listener.onAction("backspace");
                            handler.postDelayed(backspaceRunnable, 500);
                        }
                    }
                }
                invalidate();
                break;
            case MotionEvent.ACTION_MOVE:
                for (EditKey key : keys) {
                    boolean contained = key.bounds.contains(x, y);
                    if (key.isPressed && !contained && "backspace".equals(key.action)) {
                        handler.removeCallbacks(backspaceRunnable);
                    }
                    key.isPressed = contained;
                }
                invalidate();
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    for (EditKey key : keys) {
                        if (key.isPressed && listener != null && !"backspace".equals(key.action)) {
                            listener.onAction(key.action);
                        }
                    }
                }
                for (EditKey key : keys) key.isPressed = false;
                handler.removeCallbacks(backspaceRunnable);
                invalidate();
                if (event.getAction() == MotionEvent.ACTION_UP) performClick();
                break;
        }
        return true;
    }

    @Override
    public boolean performClick() { return super.performClick(); }
}
