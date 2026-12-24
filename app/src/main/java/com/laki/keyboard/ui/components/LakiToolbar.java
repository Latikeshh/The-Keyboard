package com.laki.keyboard.ui.components;

import static com.laki.keyboard.ui.components.LakiLayout.MATCH;
import static com.laki.keyboard.ui.components.LakiLayout.WRAP;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.Variables;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.IconView;

import org.jetbrains.annotations.NotNull;

/**
 * Enhanced reusable Toolbar component for Laki Keyboard.
 * Fully refactored using universal Laki components for maximum LOC reduction.
 */
public class LakiToolbar {

    public static @NotNull LinearLayout create(Context context, String title, @Nullable String subtitle, boolean showBack, @Nullable IconType rightIcon, @Nullable View.OnClickListener rightListener) {
        
        // Root Container (Toolbar + Divider)
        LinearLayout wrapper = LakiLayout.vertical(context, MATCH, WRAP);
        wrapper.setBackgroundColor(0xFF1C1C1E); // Apply background to wrapper for status bar bleed

        // 1. Root Horizontal Toolbar
        LinearLayout toolbar = LakiLayout.add(wrapper, LakiLayout.horizontal(context, MATCH, 72), MATCH, 72);
        LakiView.gravity(toolbar, Gravity.CENTER_VERTICAL);
        toolbar.setBackgroundColor(0xFF1C1C1E);
        LakiView.padding(toolbar, 12, 0, 12, 0);

        // 2. Left: Back Button
        if (showBack) {
            IconView ivBack = LakiLayout.add(toolbar, LakiIcon.accent(context, IconType.BACK), Variables.AppIcons, Variables.AppIcons);
            LakiView.padding(ivBack, 8);
            Method.applyRipple(ivBack, Color.WHITE);
            if (context instanceof android.app.Activity) {
                ivBack.setOnClickListener(v -> ((android.app.Activity) context).onBackPressed());
            }
        }

        // 3. Center: Text Container (Title + Subtitle)
        LinearLayout textContainer = LakiLayout.add(toolbar, LakiLayout.vertical(context, 0, WRAP), 0, WRAP);
        LakiParams.weight(textContainer, 1.0f);
        LakiView.gravity(textContainer, Gravity.CENTER_VERTICAL);
        LakiParams.margin(textContainer, showBack ? 12 : 16, 0, 8, 0);
        
        LakiLayout.add(textContainer, LakiText.create(context, title, Color.WHITE, 20, true), MATCH, WRAP);

        if (subtitle != null && !subtitle.isEmpty()) {
            LakiLayout.add(textContainer, LakiText.create(context, subtitle, 0xCCFFFFFF, 13), MATCH, WRAP);
        }

        // 4. Right: Optional Action Button
        if (rightIcon != null) {
            IconView ivRight = LakiLayout.add(toolbar, LakiIcon.accent(context, rightIcon), Variables.AppIcons, Variables.AppIcons);
            LakiView.padding(ivRight, 8);
            Method.applyRipple(ivRight, Color.WHITE);
            if (rightListener != null) {
                ivRight.setOnClickListener(rightListener);
            }
        }

        // 5. Bottom Divider
        LakiLayout.add(wrapper, new View(context), MATCH, 1).setBackgroundColor(0x1AFFFFFF);
        return wrapper;
    }

    public static @NotNull LinearLayout standard(android.app.Activity activity, String title) {
        return create(activity, title, null, true, null, null);
    }
}
