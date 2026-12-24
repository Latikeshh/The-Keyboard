package com.laki.keyboard.ui.toolbar;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import com.laki.keyboard.managers.AppThemeManager;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.Icons;

import java.util.ArrayList;
import java.util.List;

public class CustomToolbar extends View {

    private Paint textPaint;
    private int textColor;
    private String title = "Clipboard";
    private float density;
    
    private final List<ToolbarIcon> rightIcons = new ArrayList<>();
    private final RectF iconDrawRect = new RectF();

    public interface OnCustomToolbarEventListener {
        void onActionClick(String action);
    }

    private OnCustomToolbarEventListener listener;

    public CustomToolbar(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        density = getResources().getDisplayMetrics().density;
        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        updateColors();
    }

    public void setTitle(String title) {
        this.title = title;
        rightIcons.clear();
        if ("Clipboard".equals(title)) {
            rightIcons.add(new ToolbarIcon(IconType.CLEAR_ALL, "clear_all"));
        } else if ("Dictionary Manager".equals(title)) {
            rightIcons.add(new ToolbarIcon(IconType.DOWNLOAD, "import_file"));
            rightIcons.add(new ToolbarIcon(IconType.CLEAR_ALL, "clear_all"));
        }
        invalidate();
    }

    public void setOnCustomToolbarEventListener(OnCustomToolbarEventListener listener) {
        this.listener = listener;
    }

    public void updateColors() {
        updateColors(null);
    }

    public void updateColors(AppThemeManager.ThemeColors theme) {
        boolean isGlass = "liquid_glass".equalsIgnoreCase(Method.getKeyClr()) || "glass".equalsIgnoreCase(Method.getKeyClr()) || "#glass".equalsIgnoreCase(Method.getKeyClr()) || "#glass".equalsIgnoreCase(Method.getBgClr());
        if (isGlass) {
            textColor = Color.WHITE;
            textPaint.setShadowLayer(3f * density, 0, 1.5f * density, 0xAA000000);
        } else {
            textColor = Method.textclr();
            textPaint.clearShadowLayer();
            
            String bgClrStr = Method.getBgClr().split(",")[0];
            int bgColor = Color.parseColor(bgClrStr);
            
            if (Math.abs(Color.luminance(textColor) - Color.luminance(bgColor)) < 0.15) {
                textColor = Method.getContrastColor(bgColor);
            }
        }

        invalidate();
    }


    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        layoutIcons();
    }

    private void layoutIcons() {
        float touchAreaSize = getHeight();
        float currentX = getWidth() - 4 * density; 
        
        for (ToolbarIcon icon : rightIcons) {
            icon.bounds.set(currentX - touchAreaSize, 0, currentX, touchAreaSize);
            currentX -= touchAreaSize;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        
        textPaint.setColor(textColor);
        textPaint.setTextSize(17 * density);
        textPaint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        textPaint.setTextAlign(Paint.Align.LEFT);
        
        float x = 12 * density; 
        float y = getHeight() / 2f - (textPaint.descent() + textPaint.ascent()) / 2;
        
        canvas.drawText(title, x, y, textPaint);
        
        Icons.setTint(textColor);
        float halfRectSize = 26 * density;
        
        for (ToolbarIcon icon : rightIcons) {
            iconDrawRect.set(
                icon.bounds.centerX() - halfRectSize,
                icon.bounds.centerY() - halfRectSize,
                icon.bounds.centerX() + halfRectSize,
                icon.bounds.centerY() + halfRectSize
            );
            Icons.draw(canvas, icon.icon, iconDrawRect);
        }
        Icons.clearTint();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_UP) {
            float x = event.getX();
            float y = event.getY();
            for (ToolbarIcon icon : rightIcons) {
                if (icon.bounds.contains(x, y)) {
                    if (listener != null) {
                        listener.onActionClick(icon.action);
                    }
                    return true;
                }
            }
            performClick();
        }
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    private static class ToolbarIcon {
        IconType icon;
        String action;
        RectF bounds = new RectF();
        ToolbarIcon(IconType icon, String action) {
            this.icon = icon;
            this.action = action;
        }
    }
}


