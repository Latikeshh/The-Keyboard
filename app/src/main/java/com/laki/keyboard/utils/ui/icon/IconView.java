package com.laki.keyboard.utils.ui.icon;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import com.laki.keyboard.R;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.Variables;
import com.laki.keyboard.utils.ui.ColorGenerator;

public class IconView extends View {
    private IconType icon;
    private int iconColor = Color.WHITE;
    private int boxColor = Color.TRANSPARENT;
    private float cornerRadius = 0;
    private int padding = 0;
    private int stateLayerColor = Color.TRANSPARENT;
    private final Paint boxPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF boxRect = new RectF();

    /**
     * Standard white icon based on AppIcons size.
     */
    public static IconView normal(Context context, IconType type) {
        return create(context, type, Variables.AppIcons, Color.WHITE);
    }

    /**
     * Standard accent-colored icon.
     */
    public static IconView accent(Context context, IconType type) {
        return premium(context, type, Variables.AppIcons, Variables.COLOR_ACCENT, Variables.COLOR_ACCENT & 0x22FFFFFF, 10);
    }

    /**
     * Premium styled icon with a colored box background.
     */
    public static IconView premium(Context context, IconType type, int dpSize, int iconColor, int boxColor, int radiusDp) {
        IconView iv = create(context, type, dpSize, iconColor);
        iv.setBoxColor(boxColor);
        iv.setCornerRadius(radiusDp);
        iv.setIconPadding(dpSize / 4);
        return iv;
    }

    /**
     * Colorful icon using ColorGenerator.
     */
    public static IconView colorful(Context context, IconType type, int position) {
        int color = ColorGenerator.getColor(position);
        return premium(context, type, Variables.AppIcons, color, ColorGenerator.getBoxColor(color), 12);
    }

    /**
     * Custom sized and colored icon.
     */
    public static IconView custom(Context context, IconType type, int dpSize, int color) {
        return create(context, type, dpSize, color);
    }

    private static IconView create(Context context, IconType type, int dpSize, int color) {
        IconView iv = new IconView(context);
        iv.setIcon(type);
        iv.setIconColor(color);
        int size = Method.dpToPx(context, dpSize);
        // Use LinearLayout.LayoutParams to support margins when added to vertical/horizontal layouts
        iv.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        return iv;
    }

    public IconView(Context context) {
        super(context);
    }

    public IconView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }

    private void init(Context context, AttributeSet attrs) {
        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.IconView);
            String iconName = a.getString(R.styleable.IconView_iconName);
            if (iconName != null) {
                try {
                    icon = IconType.valueOf(iconName.toUpperCase());
                } catch (Exception ignored) {}
            }
            a.recycle();
        }
    }

    public void setIcon(IconType icon) {
        this.icon = icon;
        invalidate();
    }

    public IconType getIcon() {
        return icon;
    }

    public void setIconColor(int color) {
        this.iconColor = color;
        invalidate();
    }

    public void setBoxColor(int color) {
        this.boxColor = color;
        invalidate();
    }

    public void setCornerRadius(float dp) {
        this.cornerRadius = Method.dpToPx(getContext(), dp);
        invalidate();
    }

    public void setIconPadding(int dp) {
        this.padding = Method.dpToPx(getContext(), dp);
        invalidate();
    }

    public void setStateLayerColor(int color) {
        this.stateLayerColor = color;
        invalidate();
    }

    public void setPressed(boolean pressed) {
        super.setPressed(pressed);
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        // Default size of 24dp if wrap_content is used
        int defaultSize = Method.dpToPx(getContext(), 24);
        int width = resolveSize(defaultSize, widthMeasureSpec);
        int height = resolveSize(defaultSize, heightMeasureSpec);
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (boxColor != Color.TRANSPARENT) {
            boxPaint.setColor(boxColor);
            boxRect.set(0, 0, getWidth(), getHeight());
            canvas.drawRoundRect(boxRect, cornerRadius, cornerRadius, boxPaint);
        }

        if (isPressed() && stateLayerColor != Color.TRANSPARENT) {
            boxPaint.setColor(stateLayerColor);
            boxRect.set(0, 0, getWidth(), getHeight());
            canvas.drawRoundRect(boxRect, cornerRadius, cornerRadius, boxPaint);
        }

        if (icon != null) {
            Icons.setTint(iconColor);
            if (padding > 0) {
                canvas.save();
                canvas.translate(padding, padding);
                Icons.draw(canvas, icon, getWidth() - 2 * padding, getHeight() - 2 * padding);
                canvas.restore();
            } else {
                Icons.draw(canvas, icon, getWidth(), getHeight());
            }
            Icons.clearTint();
        }
    }
}
