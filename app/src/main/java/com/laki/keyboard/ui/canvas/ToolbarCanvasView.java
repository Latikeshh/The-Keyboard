package com.laki.keyboard.ui.canvas;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;

import com.laki.keyboard.managers.AppThemeManager;
import com.laki.keyboard.ui.theme.KawaiiThemeRenderer;
import com.laki.keyboard.ui.theme.SuaveWhiteThemeRenderer;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.Variables;
import com.laki.keyboard.utils.helpers.LakiLogger;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.IconView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ToolbarCanvasView extends LinearLayout {

    private final List<FrameLayout> containers = new ArrayList<>();
    private final int MAX_SLOTS = 5;
    private int iconColor;
    private int stateLayerColor;
    private float density;
    
    private IconView activeIconView = null;

    // Hardcoded toolbar icons
    private final List<IconType> toolbarIcons = Arrays.asList(
            IconType.LANGUAGE, IconType.CLIPBOARD, IconType.CURSOR, IconType.RESIZER, IconType.SETTING
    );

    public interface OnToolbarEventListener {
        void onIconClick(IconType icon);
    }

    private OnToolbarEventListener listener;

    public ToolbarCanvasView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        setOrientation(HORIZONTAL);
        setWeightSum(MAX_SLOTS);
        setWillNotDraw(false);
        density = getResources().getDisplayMetrics().density;
        
        for (int i = 0; i < MAX_SLOTS; i++) {
            FrameLayout container = new FrameLayout(getContext());
            LayoutParams lp = new LayoutParams(0, LayoutParams.MATCH_PARENT, 1.0f);
            container.setLayoutParams(lp);
            container.setTag(i);
            
            addView(container);
            containers.add(container);
        }
        
        updateColors();
        refreshIcons();
    }

    public void refreshIcons() {
        try {
            for (FrameLayout container : containers) {
                container.removeAllViews();
            }

            for (int i = 0; i < Math.min(toolbarIcons.size(), MAX_SLOTS); i++) {
                IconType type = toolbarIcons.get(i);
                if (type == null) continue;

                IconView iconView = new IconView(getContext());
                iconView.setIcon(type);
                iconView.setIconColor(iconColor);
                iconView.setIconPadding((int) (Variables.KeyboardIcons * 0.25f)); // Dynamic padding based on size
                iconView.setStateLayerColor(stateLayerColor);
                iconView.setLayoutParams(new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

                containers.get(i).addView(iconView);
            }
        } catch (Exception e) {
            LakiLogger.e("Error in refreshIcons", e);
        }
    }

    public void updateColors() {
        updateColors(null);
    }

    public void updateColors(AppThemeManager.ThemeColors theme) {
        try {
            if (KawaiiThemeRenderer.isKawaiiTheme()) {
                iconColor = KawaiiThemeRenderer.COLOR_CHARCOAL;
            } else if (SuaveWhiteThemeRenderer.isSuaveWhiteTheme()) {
                iconColor = Color.parseColor("#FFFFFF");
            } else {
                iconColor = Method.textclr();
                String bgClrStr = Method.getBgClr().split(",")[0];
                int bgColor = Color.parseColor(bgClrStr);
                
                if (Math.abs(Color.luminance(iconColor) - Color.luminance(bgColor)) < 0.15) {
                    iconColor = Method.getContrastColor(bgColor);
                }
            }

            String bgClrStr2 = Method.getBgClr().split(",")[0];
            int bgColor2 = Color.parseColor(bgClrStr2);
            stateLayerColor = Color.luminance(bgColor2) > 0.5 ? 
                    Color.argb(31, 0, 0, 0) : Color.argb(31, 255, 255, 255);
            refreshIcons();
            invalidate();
        } catch (Exception e) {
            LakiLogger.e("Error in updateColors", e);
        }
    }


    @Override
    protected void dispatchDraw(@NonNull Canvas canvas) {
        if (KawaiiThemeRenderer.isKawaiiTheme() || SuaveWhiteThemeRenderer.isSuaveWhiteTheme()) {
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setStyle(Paint.Style.FILL);
            for (int i = 0; i < containers.size(); i++) {
                FrameLayout container = containers.get(i);
                if (container.getChildCount() > 0) {
                    RectF rect = new RectF(container.getLeft() + 4f, container.getTop() + 4f, container.getRight() - 4f, container.getBottom() - 4f);
                    float radius = 12f * density;

                    // 3D Shadow
                    paint.setColor(KawaiiThemeRenderer.COLOR_SHADOW);
                    RectF shadowRect = new RectF(rect);
                    shadowRect.offset(0, 2f * density);
                    canvas.drawRoundRect(shadowRect, radius, radius, paint);

                    // Background color
                    if (KawaiiThemeRenderer.isKawaiiTheme()) {
                        String name = toolbarIcons.size() > i && toolbarIcons.get(i) != null ? toolbarIcons.get(i).name() : "icon";
                        int pastel = KawaiiThemeRenderer.getPastelColorForLabel(name);
                        paint.setColor(pastel);
                    } else {
                        paint.setColor(SuaveWhiteThemeRenderer.COLOR_KEY_BG);
                    }
                    canvas.drawRoundRect(rect, radius, radius, paint);

                    // Highlight
                    paint.setColor(KawaiiThemeRenderer.COLOR_HIGHLIGHT);
                    RectF hiRect = new RectF(rect.left + 3f, rect.top + 3f, rect.right - 3f, rect.top + rect.height() * 0.4f);
                    canvas.drawRoundRect(hiRect, radius * 0.7f, radius * 0.7f, paint);
                }
            }
        }
        super.dispatchDraw(canvas);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        return true; 
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                activeIconView = findIconAt(x, y);
                if (activeIconView != null) {
                    activeIconView.setPressed(true);
                }
                break;

            case MotionEvent.ACTION_MOVE:
                if (activeIconView != null) {
                    Rect hitRect = new Rect();
                    activeIconView.getHitRect(hitRect);
                    View parent = (View) activeIconView.getParent();
                    if (parent != null) hitRect.offset(parent.getLeft(), parent.getTop());

                    if (!hitRect.contains((int)x, (int)y)) {
                        activeIconView.setPressed(false);
                    }
                }
                break;

            case MotionEvent.ACTION_UP:
                if (activeIconView != null) {
                    Rect hitRect = new Rect();
                    activeIconView.getHitRect(hitRect);
                    View parent = (View) activeIconView.getParent();
                    if (parent != null) hitRect.offset(parent.getLeft(), parent.getTop());

                    if (hitRect.contains((int)x, (int)y)) {
                        if (listener != null) listener.onIconClick(activeIconView.getIcon());
                    }
                    activeIconView.setPressed(false);
                    activeIconView = null;
                }
                performClick();
                invalidate();
                break;

            case MotionEvent.ACTION_CANCEL:
                if (activeIconView != null) {
                    activeIconView.setPressed(false);
                    activeIconView = null;
                }
                invalidate();
                break;
        }
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    private IconView findIconAt(float x, float y) {
        for (FrameLayout container : containers) {
            Rect outRect = new Rect();
            container.getHitRect(outRect);
            if (outRect.contains((int)x, (int)y)) {
                if (container.getChildCount() > 0 && container.getChildAt(0) instanceof IconView) {
                    return (IconView) container.getChildAt(0);
                }
            }
        }
        return null;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
    }

    public void setOnToolbarEventListener(OnToolbarEventListener listener) {
        this.listener = listener;
    }
}