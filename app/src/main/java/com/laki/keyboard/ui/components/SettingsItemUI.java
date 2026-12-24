package com.laki.keyboard.ui.components;

import static com.laki.keyboard.ui.components.LakiLayout.MATCH;
import static com.laki.keyboard.ui.components.LakiLayout.WRAP;

import android.content.Context;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.widget.SwitchCompat;
import androidx.cardview.widget.CardView;

import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.adapters.SettingsViewHolder;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.IconView;

public class SettingsItemUI {
    public static View create(Context context) {
        CardView card = LakiLayout.card(context, MATCH, WRAP);
        card.setRadius(Method.dpToPx(context, 16));
        boolean isGlassTheme = "liquid_glass".equalsIgnoreCase(Method.getKeyClr()) || "glass".equalsIgnoreCase(Method.getKeyClr()) || "#glass".equalsIgnoreCase(Method.getBgClr());
        if (isGlassTheme) {
            card.setCardBackgroundColor(0x25FFFFFF);
        } else {
            card.setCardBackgroundColor(0xFF1C1C1E);
        }

        LinearLayout root = LakiLayout.horizontal(context, MATCH, WRAP);
        LakiParams.gravity(root, Gravity.CENTER_VERTICAL);
        LakiView.padding(root, 16);

        TypedValue outValue = new TypedValue();
        context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outValue, true);
        root.setBackgroundResource(outValue.resourceId);
        root.setClickable(true);
        root.setFocusable(true);

        IconView ivIcon = LakiLayout.add(root, LakiIcon.accent(context, IconType.INFO), WRAP, WRAP);
        LakiParams.margin(ivIcon, 0, 0, 16, 0);

        LinearLayout textContainer = LakiLayout.vertical(context, 0, WRAP);
        LakiLayout.add(root, textContainer, 0, WRAP);
        LakiParams.weight(textContainer, 1f);

        TextView tvTitle = LakiLayout.add(textContainer, LakiText.header(context, ""), MATCH, WRAP);
        TextView tvValue = LakiLayout.add(textContainer, LakiText.subtitle(context, ""), MATCH, WRAP);

        TextView tvLabel = LakiLayout.add(root, LakiText.tiny(context, ""), WRAP, WRAP);
        LakiView.padding(tvLabel, 8, 4, 8, 4);
        LakiParams.margin(tvLabel, 8, 0, 8, 0);
        tvLabel.setTextColor(0xFF4285F4);
        tvLabel.setBackground(Method.getRoundedDrawable(context, 6, 0x1A4285F4));
        tvLabel.setGravity(Gravity.CENTER);

        SwitchCompat itemSwitch = new SwitchCompat(context);
        Method.styleSwitch(itemSwitch);
        itemSwitch.setClickable(false);
        itemSwitch.setFocusable(false);
        LakiLayout.add(root, itemSwitch, WRAP, WRAP);

        // Move the label before the switch if needed, or keep it after text
        // For "right side at middle", adding it to the horizontal root layout is best.

        card.addView(root);

        SettingsViewHolder holder = new SettingsViewHolder();
        holder.tvTitle = tvTitle;
        holder.tvValue = tvValue;
        holder.tvLabel = tvLabel;
        holder.itemSwitch = itemSwitch;
        holder.ivIcon = ivIcon;
        holder.rootLayout = root;
        card.setTag(holder);

        return card;
    }
}
