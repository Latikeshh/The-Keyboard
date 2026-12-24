package com.laki.keyboard.ui.views;

import android.content.Context;
import android.graphics.Canvas;
import android.util.AttributeSet;
import android.view.MotionEvent;

import com.laki.keyboard.managers.OverallShared;
import com.laki.keyboard.models.Key;
import com.laki.keyboard.ui.canvas.BaseCanvasView;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.helpers.LakiLogger;
import com.laki.keyboard.utils.ui.icon.IconType;

import java.util.ArrayList;
import java.util.List;

public class NumberCanvasView extends BaseCanvasView {

    private final List<Key> keys = new ArrayList<>();
    private int keyColor;
    private int textColor;
    private int specialKeyColor;
    private int stateLayerColor;
    private boolean showBorders = true;
    private Key currentPressedKey = null;
    private OverallShared prefs;
    private String spaceBar = " ";

    public interface OnNumberEventListener {
        void onNumberKey(Key key);
    }

    private OnNumberEventListener listener;

    public NumberCanvasView(Context context, AttributeSet attrs) {
        super(context, attrs);
        try {
            prefs = OverallShared.getInstance(context);
            updateColors();
        } catch (Exception e) {
            LakiLogger.e("Error in NumberCanvasView constructor", e);
        }
    }

    public void setOnNumberEventListener(OnNumberEventListener listener) {
        this.listener = listener;
    }

    @Override
    public void updateColors() {
        try {
            keyColor = getPrimaryColor();
            textColor = getTextColor();
            showBorders = showKeyBorders();
            spaceBar = prefs.getString("s_text", " ");
            specialKeyColor = getSecondaryColor();
            stateLayerColor = getStateLayerColor(keyColor);
            layoutKeys(getWidth(), getHeight());
            invalidate();
        } catch (Exception e) {
            LakiLogger.e("Error in updateColors of NumberCanvasView", e);
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        try {
            super.onSizeChanged(w, h, oldw, oldh);
            layoutKeys(w, h);
        } catch (Exception e) {
            LakiLogger.e("Error in onSizeChanged of NumberCanvasView", e);
        }
    }

    private void layoutKeys(int width, int height) {
        try {
            keys.clear();
            if (width <= 0 || height <= 0) return;
            float rowHeight = height / 4f;
            float colWidth = width / 4f;

            // Row 1: 1, 2, 3, -
            addKey("1", '1', Key.Type.CHARACTER, 0, 0, colWidth, rowHeight);
            addKey("2", '2', Key.Type.CHARACTER, colWidth, 0, colWidth, rowHeight);
            addKey("3", '3', Key.Type.CHARACTER, colWidth * 2, 0, colWidth, rowHeight);
            addKey("-", '-', Key.Type.CHARACTER, colWidth * 3, 0, colWidth, rowHeight);

            // Row 2: 4, 5, 6, Space
            addKey("4", '4', Key.Type.CHARACTER, 0, rowHeight, colWidth, rowHeight);
            addKey("5", '5', Key.Type.CHARACTER, colWidth, rowHeight, colWidth, rowHeight);
            addKey("6", '6', Key.Type.CHARACTER, colWidth * 2, rowHeight, colWidth, rowHeight);
            addKey(spaceBar, 32, Key.Type.CHARACTER, colWidth * 3, rowHeight, colWidth, rowHeight);

            // Row 3: 7, 8, 9, Backspace
            addKey("7", '7', Key.Type.CHARACTER, 0, rowHeight * 2, colWidth, rowHeight);
            addKey("8", '8', Key.Type.CHARACTER, colWidth, rowHeight * 2, colWidth, rowHeight);
            addKey("9", '9', Key.Type.CHARACTER, colWidth * 2, rowHeight * 2, colWidth, rowHeight);
            addKey("DEL", -5, Key.Type.BACKSPACE, colWidth * 3, rowHeight * 2, colWidth, rowHeight, IconType.BACKSPACE);

            // Row 4: , , 0, . , Enter
            addKey(",", ',', Key.Type.CHARACTER, 0, rowHeight * 3, colWidth, rowHeight);
            addKey("0", '0', Key.Type.CHARACTER, colWidth, rowHeight * 3, colWidth, rowHeight);
            addKey(".", '.', Key.Type.CHARACTER, colWidth * 2, rowHeight * 3, colWidth, rowHeight);
            addKey("DONE", 10, Key.Type.ENTER, colWidth * 3, rowHeight * 3, colWidth, rowHeight, IconType.ENTER);

            removeAllViews();
        } catch (Exception e) {
            LakiLogger.e("Error in layoutKeys of NumberCanvasView", e);
        }
    }

    private void addKey(String label, int code, Key.Type type, float x, float y, float w, float h) {
        addKey(label, code, type, x, y, w, h, null);
    }

    private void addKey(String label, int code, Key.Type type, float x, float y, float w, float h, IconType icon) {
        try {
            Key key = new Key(label, code, type, icon);
            key.bounds.set(x, y, x + w, y + h);
            keys.add(key);
        } catch (Exception e) {
            LakiLogger.e("Error in addKey of NumberCanvasView", e);
        }
    }

    @Override
    protected void onSafeDraw(Canvas canvas) {
        try {
            for (Key key : keys) {
                drawKey(canvas, key);
            }
        } catch (Exception e) {
            LakiLogger.e("Error in onSafeDraw of NumberCanvasView", e);
        }
    }

    private void drawKey(Canvas canvas, Key key) {
        try {
            boolean isGlass = "liquid_glass".equalsIgnoreCase(Method.getKeyClr()) || "glass".equalsIgnoreCase(Method.getKeyClr()) || "#glass".equalsIgnoreCase(Method.getKeyClr());
            int kColor = isSpecialKey(key) ? specialKeyColor : keyColor;
            int tColor = isGlass ? com.laki.keyboard.ui.glass.LiquidGlassUtils.COLOR_GLASS_TEXT : (showBorders ? Method.getContrastColor(kColor) : textColor);

            if (isGlass) {
                if (key.isPressed) {
                    canvas.save();
                    canvas.scale(0.95f, 0.95f, key.bounds.centerX(), key.bounds.centerY());
                }
                com.laki.keyboard.ui.glass.LiquidGlassUtils.drawLiquidGlassKey(
                    getContext(), canvas, key.bounds, 16f, key.isPressed, isSpecialKey(key)
                );
            } else {
                drawRoundedKey(canvas, key.bounds, kColor, key.isPressed, stateLayerColor, showBorders);
            }

            if (key.hasIcon()) {
                drawKeyIcon(canvas, key.bounds, key.icon, tColor);
            } else {
                float textSizeFactor = key.label.length() > 3 ? 0.25f : 0.4f;
                drawKeyText(canvas, key.bounds, key.label, tColor, textSizeFactor);
            }

            if (isGlass && key.isPressed) {
                canvas.restore();
            }
        } catch (Exception e) {
            LakiLogger.e("Error in drawKey of NumberCanvasView", e);
        }
    }

    private boolean isSpecialKey(Key key) {
        return key.type != Key.Type.CHARACTER && key.type != Key.Type.SPACE;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        try {
            com.example.liquidglass.LightSourceController.INSTANCE.register(this);
        } catch (Exception ignored) {}
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        try {
            com.example.liquidglass.LightSourceController.INSTANCE.unregister(this);
        } catch (Exception ignored) {}
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        float x = event.getX();
        float y = event.getY();
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                for (Key key : keys) {
                    if (key.bounds.contains(x, y)) {
                        key.isPressed = true;
                        currentPressedKey = key;
                        invalidate();
                        break;
                    }
                }
                break;
            case MotionEvent.ACTION_UP:
                if (currentPressedKey != null) {
                    if (listener != null) listener.onNumberKey(currentPressedKey);
                }
                for (Key k : keys) k.isPressed = false;
                currentPressedKey = null;
                invalidate();
                performClick();
                break;
            case MotionEvent.ACTION_CANCEL:
                for (Key k : keys) k.isPressed = false;
                currentPressedKey = null;
                invalidate();
                break;
        }
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}
