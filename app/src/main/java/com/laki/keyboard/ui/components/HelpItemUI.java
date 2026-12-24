package com.laki.keyboard.ui.components;

import static com.laki.keyboard.ui.components.LakiLayout.MATCH;
import static com.laki.keyboard.ui.components.LakiLayout.WRAP;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.Variables;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.IconView;

public class HelpItemUI {
    public CardView root;
    public IconView ivIcon, ivArrow;
    public TextView tvTitle, tvDescription, tvShowcase;
    public LinearLayout expandableLayout;

    public static HelpItemUI build(Context context) {
        HelpItemUI ui = new HelpItemUI();
        
        // Wrap everything in a CardView
        ui.root = LakiLayout.card(context, MATCH, WRAP);
        ui.root.setCardBackgroundColor(0xFF1C1C1E);
        ui.root.setRadius(Method.dpToPx(context, 16));
        RecyclerView.LayoutParams rootParams = new RecyclerView.LayoutParams(MATCH, WRAP);
        int margin = Method.dpToPx(context, 12);
        rootParams.setMargins(margin, margin/2, margin, margin/2);
        ui.root.setLayoutParams(rootParams);

        LinearLayout mainVertical = LakiLayout.add(ui.root, LakiLayout.vertical(context, MATCH, WRAP), MATCH, WRAP);
        
        LinearLayout headerRow = LakiLayout.add(mainVertical, LakiLayout.horizontal(context, MATCH, WRAP), MATCH, WRAP);
        LakiView.padding(headerRow, 16);
        LakiView.gravity(headerRow, Gravity.CENTER_VERTICAL);

        // Icon
        ui.ivIcon = LakiLayout.add(headerRow, LakiIcon.accent(context, IconType.HINT), Variables.AppIcons, Variables.AppIcons);
        LakiParams.margin(ui.ivIcon, 0, 0, 16, 0);

        // Title
        ui.tvTitle = LakiLayout.add(headerRow, LakiText.header(context, ""), 0, WRAP);
        LakiParams.weight(ui.tvTitle, 1.0f);

        // Arrow Icon
        ui.ivArrow = LakiLayout.add(headerRow, LakiIcon.custom(context, IconType.DOWN, 24, Color.GRAY), 24, 24);

        // Expandable Part
        ui.expandableLayout = LakiLayout.add(mainVertical, LakiLayout.vertical(context, MATCH, WRAP), MATCH, WRAP);
        LakiView.padding(ui.expandableLayout, 16, 0, 16, 16);
        ui.expandableLayout.setVisibility(View.GONE);

        ui.tvDescription = LakiLayout.add(ui.expandableLayout, LakiText.body(context, ""), MATCH, WRAP);
        LakiParams.margin(ui.tvDescription, 0, 0, 0, 12);

        ui.tvShowcase = LakiLayout.add(ui.expandableLayout, LakiText.create(context, "", 0xFF4CAF50, 12, true), WRAP, WRAP);
        Method.applyRoundedBg(ui.tvShowcase, 0x1A4CAF50, 8);
        LakiView.padding(ui.tvShowcase, 12, 6, 12, 6);

        return ui;
    }
}
