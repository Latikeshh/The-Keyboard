package com.laki.keyboard.models;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.PopupWindow;

import com.laki.keyboard.base.BaseLakiComponent;
import com.laki.keyboard.ui.glass.qwea0.GlassMaterial;
import com.laki.keyboard.ui.glass.qwea0.LiquidGlassView;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.Variables;
import com.laki.keyboard.utils.ui.icon.Icons;

import java.util.List;

public class KeyShow extends BaseLakiComponent {

    private final PopupWindow popupWindow;
    private final PopupView popupView;
    private final int[] location = new int[2];
    private static final KeyShow logger = new KeyShow();

    public KeyShow() {
        this.popupWindow = null;
        this.popupView = null;
    }

    public KeyShow(Context context) {
        popupView = new PopupView(context);
        popupWindow = new PopupWindow(popupView, -2, -2);
        popupWindow.setTouchable(false);
        popupWindow.setFocusable(false);
        popupWindow.setClippingEnabled(false);
        popupWindow.setAnimationStyle(0);
        popupWindow.setBackgroundDrawable(null);
    }

    public void showKey(Key key, View anchor, RectF keyBounds, int bgColor, int textColor) {
        showKeyWithOptions(key, anchor, keyBounds, bgColor, textColor, null);
    }

    public void showKeyWithOptions(Key key, View anchor, RectF keyBounds, int bgColor, int textColor, List<String> options) {
        try {
            if (key == null || (key.type != Key.Type.CHARACTER)) {
                hide();
                return;
            }

            popupView.setData(key, keyBounds.width(), keyBounds.height(), bgColor, textColor, options);
            popupView.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);

            int pw = popupView.getMeasuredWidth();
            int ph = popupView.getMeasuredHeight();

            anchor.getLocationInWindow(location);
            
            int keyCenterX = location[0] + (int) keyBounds.centerX();
            int topY = location[1] + (int) keyBounds.top;

            int count = (options != null) ? options.size() + 1 : 1;
            float itemW = pw / (float) count;
            
            // Gboard logic: Adjust popup position based on key screen position
            float screenWidth = anchor.getContext().getResources().getDisplayMetrics().widthPixels;
            float keyX = location[0] + keyBounds.left;
            
            int x;
            if (options != null && !options.isEmpty()) {
                if (keyX < screenWidth / 3f) {
                    x = (int) (location[0] + keyBounds.left);
                    popupView.setNeckPosition(itemW / 2f);
                } else if (keyX > screenWidth * 2f / 3f) {
                    x = (int) (location[0] + keyBounds.right - pw);
                    popupView.setNeckPosition(pw - itemW / 2f);
                } else {
                    x = keyCenterX - (int)(pw / 2f);
                    popupView.setNeckPosition(pw / 2f);
                }
            } else {
                x = keyCenterX - (int)(pw / 2f);
                popupView.setNeckPosition(pw / 2f);
            }

            int y = topY - ph - (int)(15 * Variables.density);

            if (popupWindow.isShowing()) {
                popupWindow.update(x, y, pw, ph);
            } else {
                popupWindow.showAtLocation(anchor, Gravity.NO_GRAVITY, x, y);
            }
            popupView.invalidate();
        } catch (Exception e) {
            logger.recordError("Showing key popup", e);
        }
    }

    public String updateSelection(float touchX, float touchY, View anchor) {
        try {
            anchor.getLocationInWindow(location);
            int[] popupLoc = new int[2];
            popupView.getLocationInWindow(popupLoc);
            
            float relativeX = (location[0] + touchX) - popupLoc[0];
            return popupView.updateSelection(relativeX);
        } catch (Exception e) {
            logger.recordError("Updating selection in popup", e);
            return null;
        }
    }

    public void hide() {
        try {
            if (popupWindow != null && popupWindow.isShowing()) {
                popupWindow.dismiss();
            }
        } catch (Exception e) {
            logger.recordError("Hiding key popup", e);
        }
    }

    private static class PopupView extends LiquidGlassView {
        public List<String> options;
        private Key key;
        private float kw, kh;
        private int bgColor, textColor;
        private int selectedIndex = 0;
        private float neckCenterX;

        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint selectPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF rect = new RectF();
        private final RectF optionRect = new RectF();

        public PopupView(Context context) {
            super(context);
            bgPaint.setStyle(Paint.Style.FILL);
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTypeface(Typeface.DEFAULT_BOLD);
            selectPaint.setStyle(Paint.Style.FILL);
        }

        public void setData(Key key, float kw, float kh, int bgColor, int textColor, List<String> options) {
            this.key = key;
            this.kw = kw;
            this.kh = kh;
            this.bgColor = bgColor;
            this.textColor = textColor;
            this.options = options;
            this.selectedIndex = 0;

            boolean isGlassPopup = "liquid_glass".equalsIgnoreCase(Method.getKeyClr()) || "glass".equalsIgnoreCase(Method.getKeyClr()) || "#glass".equalsIgnoreCase(Method.getKeyClr());
            if (isGlassPopup) {
                setEnableDynamicBackground(true);
                setMaterial(GlassMaterial.REGULAR);
                setCornerRadius(12f * Variables.density);
                setRefractionHeight(12f * Variables.density);
                setBevelWidth(24f * Variables.density);
                setDispersionStrength(0.12f);
                setEnableSensorHighlight(true);
                setEnableAdaptiveTint(true);
                setPressScale(0.95f);
            }
        }

        public void setNeckPosition(float x) {
            this.neckCenterX = x;
        }

        public String updateSelection(float relativeX) {
            int count = (options != null) ? options.size() + 1 : 1;
            float itemW = getMeasuredWidth() / (float) count;
            
            int newIndex = (int) (relativeX / itemW);
            if (newIndex < 0) newIndex = 0;
            if (newIndex >= count) newIndex = count - 1;
            
            if (selectedIndex != newIndex) {
                selectedIndex = newIndex;
                invalidate();
            }
            
            if (selectedIndex == 0) return key.label;
            return options.get(selectedIndex - 1);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int count = (options != null) ? options.size() + 1 : 1;
            int w = (int) (kw * 0.9f * count);
            int h = (int) (kh * 1.6f);
            setMeasuredDimension(w, h);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            try {
                if (key == null) return;

                boolean isGlassPopup = "liquid_glass".equalsIgnoreCase(Method.getKeyClr()) || "glass".equalsIgnoreCase(Method.getKeyClr()) || "#glass".equalsIgnoreCase(Method.getKeyClr());

                if (isGlassPopup) {
                    super.onDraw(canvas);
                } else {
                    float pw = getWidth();
                    float ph = getHeight();
                    float bubbleH = ph * 0.7f;
                    float radius = 10 * Variables.density;
                    rect.set(0, 0, pw, bubbleH);

                    bgPaint.setColor(bgColor);
                    path.reset();
                    path.addRoundRect(rect, radius, radius, Path.Direction.CW);

                    float neckBottomWidth = kw * 0.8f;
                    float nbLeft = neckCenterX - neckBottomWidth / 2f;
                    float nbRight = neckCenterX + neckBottomWidth / 2f;

                    path.moveTo(nbLeft, ph);
                    path.lineTo(nbRight, ph);
                    path.lineTo(neckCenterX + radius, bubbleH);
                    path.lineTo(neckCenterX - radius, bubbleH);
                    path.close();

                    canvas.drawPath(path, bgPaint);
                }

                float pw = getWidth();
                float ph = getHeight();
                int count = (options != null) ? options.size() + 1 : 1;
                float itemW = pw / count;
                float bubbleH = ph * 0.7f;
                float radius = 10 * Variables.density;

                if (options != null && !options.isEmpty()) {
                    selectPaint.setColor(isGlassPopup ? 0x604285F4 : Method.adjustColor(bgColor, 1.2f, 0.8f));
                    optionRect.set(selectedIndex * itemW + 4, 4, (selectedIndex + 1) * itemW - 4, bubbleH - 4);
                    canvas.drawRoundRect(optionRect, radius * 0.8f, radius * 0.8f, selectPaint);
                }

                textPaint.setColor(isGlassPopup ? Color.WHITE : textColor);
                if (isGlassPopup) {
                    textPaint.setShadowLayer(2 * Variables.density, 0, Variables.density, 0x66000000);
                } else {
                    textPaint.clearShadowLayer();
                }
                textPaint.setTextSize(bubbleH * 0.5f);

                float ty = bubbleH / 2 - ((textPaint.descent() + textPaint.ascent()) / 2);
                
                if (key.hasIcon()) {
                    Icons.setTint(isGlassPopup ? Color.WHITE : textColor);
                    rect.set(0, 0, itemW, bubbleH);
                    Icons.draw(canvas, key.icon, rect);
                    Icons.clearTint();
                } else {
                    canvas.drawText(key.label, itemW / 2f, ty, textPaint);
                }
                
                if (options != null) {
                    for (int i = 0; i < options.size(); i++) {
                        float tx = (i + 1) * itemW + itemW / 2f;
                        canvas.drawText(options.get(i), tx, ty, textPaint);
                    }
                }
            } catch (Exception e) {
                logger.recordError("Drawing KeyShow popup", e);
            }
        }
    }
}

