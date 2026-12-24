package com.laki.keyboard.ui.toolbar;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

import com.laki.keyboard.managers.AppThemeManager;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.helpers.LakiLogger;
import com.laki.keyboard.utils.helpers.Safe;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.Icons;

public class MenuIconView extends View {
    public static final int MODE_MENU = 0;
    public static final int MODE_BACK = 1;
    private int mode = MODE_MENU;

    private Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF iconDrawRect = new RectF();
    private float density;

    private int iconColor;
    private int dividerColor;
    private boolean longPressHandled = false;

    private final Runnable longPressRunnable = new Runnable() {
        @Override
        public void run() {
            if (performLongClick()) {
                longPressHandled = true;
            }
        }
    };

    public MenuIconView(Context context) {
        super(context);
        try {
            density = context.getResources().getDisplayMetrics().density;
            updateColors();
        } catch (Exception e) {
            LakiLogger.e("Error in MenuIconView constructor", e);
        }
    }

    public void setMode(int mode) {
        this.mode = mode;
        invalidate();
    }

    public void updateColors() {
        updateColors(null);
    }

    public void updateColors(AppThemeManager.ThemeColors theme) {
        try {
            boolean isGlassMode = "liquid_glass".equalsIgnoreCase(Method.getKeyClr()) || "glass".equalsIgnoreCase(Method.getKeyClr()) || "#glass".equalsIgnoreCase(Method.getKeyClr()) || "#glass".equalsIgnoreCase(Method.getBgClr());
            if (isGlassMode) {
                iconColor = Color.WHITE;
                dividerColor = 0x40FFFFFF;
            } else {
                iconColor = Method.textclr();
                int bgColor = Safe.run(() -> {
                    String bg = Method.getBgClr().split(",")[0];
                    return Color.parseColor(bg);
                }, Color.BLACK);
                if (Math.abs(Color.luminance(iconColor) - Color.luminance(bgColor)) < 0.15) {
                    iconColor = Method.getContrastColor(bgColor);
                }
                dividerColor = Method.isDark(bgColor) ? 0xFF3C4043 : 0xFFE0E0E0;
            }
            invalidate();
        } catch (Exception e) {
            LakiLogger.e("Error in updateColors of MenuIconView", e);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        try {
            super.onDraw(canvas);

            // Fixed visual icon size (22dp)
            float visualSize = 22 * density;
            // Icons.draw scales to 50% of the rect size, so we pass visualSize * 2
            float rectSize = visualSize * 2;

            iconDrawRect.set(
                getWidth()/2f - rectSize/2f,
                getHeight()/2f - rectSize/2f,
                getWidth()/2f + rectSize/2f,
                getHeight()/2f + rectSize/2f
            );

            boolean isGlassMode = "liquid_glass".equalsIgnoreCase(Method.getKeyClr()) || "glass".equalsIgnoreCase(Method.getKeyClr()) || "#glass".equalsIgnoreCase(Method.getKeyClr());
            if (isGlassMode) {
                RectF glassRect = new RectF(3 * density, 3 * density, getWidth() - 3 * density, getHeight() - 3 * density);
                com.laki.keyboard.ui.glass.LiquidGlassUtils.drawLiquidGlassKey(getContext(), canvas, glassRect, 16f, isPressed(), true);
            }


            Icons.setTint(isGlassMode ? Color.WHITE : iconColor);
            if (mode == MODE_BACK) {
                Icons.draw(canvas, IconType.LEFT, iconDrawRect);
            } else {
                Icons.draw(canvas, IconType.MENU, iconDrawRect);
            }
            Icons.clearTint();

            if (!isGlassMode) {
                paint.setColor(dividerColor);
                paint.setStrokeWidth(1 * density);
                float dividerHeight = getHeight() * 0.4f;
                canvas.drawLine(getWidth() - 1, (getHeight() - dividerHeight)/2,
                               getWidth() - 1, (getHeight() + dividerHeight)/2, paint);
            }

        } catch (Exception e) {
            LakiLogger.e("Error in onDraw of MenuIconView", e);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        try {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    longPressHandled = false;
                    postDelayed(longPressRunnable, 350); // Mini longpress duration
                    return true;
                case MotionEvent.ACTION_UP:
                    removeCallbacks(longPressRunnable);
                    if (!longPressHandled) {
                        performClick();
                    }
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    removeCallbacks(longPressRunnable);
                    return true;
            }
        } catch (Exception e) {
            LakiLogger.e("Error in onTouchEvent of MenuIconView", e);
        }
        return super.onTouchEvent(event);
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
    public boolean performClick() {
        return super.performClick();
    }

    @Override
    public boolean performLongClick() {
        return super.performLongClick();
    }
}
