package com.laki.keyboard.ui.components;

import android.content.Context;
import android.graphics.Color;
import android.widget.LinearLayout;

import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.Variables;
import com.laki.keyboard.utils.ui.ColorGenerator;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.IconView;

/**
 * Centralized factory for IconView instances to reduce boilerplate when adding icons.
 */
public class LakiIcon {

    /**
     * Standard 30dp white icon.
     */
    public static IconView normal(Context context, IconType type) {
        return create(context, type, Variables.AppIcons, Color.WHITE);
    }

    /**
     * Standard 30dp accent-colored icon.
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
}


