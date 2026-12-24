package com.laki.keyboard.utils.adapters;

import static com.laki.keyboard.ui.components.LakiLayout.MATCH;
import static com.laki.keyboard.ui.components.LakiLayout.WRAP;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.cardview.widget.CardView;

import com.laki.keyboard.models.ThemeModel;
import com.laki.keyboard.ui.components.LakiLayout;
import com.laki.keyboard.ui.components.LakiParams;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.Variables;

import java.util.List;

public class ThemeAdapter extends BaseAdapter {
    private final Context context;
    private final List<ThemeModel> list;

    public ThemeAdapter(Context context, List<ThemeModel> list) {
        this.context = context;
        this.list = list;
    }

    @Override
    public int getCount() {
        return list.size();
    }

    @Override
    public Object getItem(int position) {
        return list.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ThemeViewHolder holder;
        if (convertView == null) {
            CardView card = LakiLayout.card(context, MATCH, 80);
            card.setLayoutParams(new GridView.LayoutParams(MATCH, LakiParams.res(card, 80)));
            
            RelativeLayout inner = LakiLayout.add(card, LakiLayout.relative(context, MATCH, MATCH), MATCH, MATCH);
            
            TextView tvLabel = new TextView(context);
            tvLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
            tvLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tvLabel.setTextColor(Color.WHITE);
            tvLabel.setGravity(Gravity.CENTER);
            RelativeLayout.LayoutParams lpText = new RelativeLayout.LayoutParams(MATCH, WRAP);
            lpText.addRule(RelativeLayout.CENTER_IN_PARENT);
            inner.addView(tvLabel, lpText);

            View viewSpace = LakiLayout.add(inner, new View(context), 40, 6);
            viewSpace.setBackgroundColor(0x4DFFFFFF);
            LakiParams.rule(viewSpace, RelativeLayout.ALIGN_PARENT_BOTTOM);
            LakiParams.rule(viewSpace, RelativeLayout.CENTER_HORIZONTAL);
            LakiParams.margin(viewSpace, 0, 0, 0, 12);
            
            View viewDot = LakiLayout.add(inner, new View(context), 8, 8);
            LakiParams.rule(viewDot, RelativeLayout.ALIGN_PARENT_BOTTOM);
            LakiParams.rule(viewDot, RelativeLayout.ALIGN_PARENT_RIGHT);
            LakiParams.margin(viewDot, 0, 0, 12, 10);
            
            convertView = card;
            holder = new ThemeViewHolder();
            holder.card = card;
            holder.viewDot = viewDot;
            holder.tvLabel = tvLabel;
            convertView.setTag(holder);
        } else {
            holder = (ThemeViewHolder) convertView.getTag();
        }

        ThemeModel theme = (ThemeModel) list.get(position);
        Method.applyBackground(holder.card, theme.bg);
        Method.applyBackground(holder.viewDot, theme.key);

        if ("liquid_glass".equalsIgnoreCase(theme.key) || "glass".equalsIgnoreCase(theme.key)) {
            holder.tvLabel.setVisibility(View.VISIBLE);
            holder.tvLabel.setText("Liquid Glass");
        } else if ("rgb".equalsIgnoreCase(theme.key)) {
            holder.tvLabel.setVisibility(View.VISIBLE);
            holder.tvLabel.setText("RGB Glow");
        } else {
            holder.tvLabel.setVisibility(View.GONE);
        }

        boolean isCurrent = theme.bg.equalsIgnoreCase(Method.getBgClr()) && theme.key.equalsIgnoreCase(Method.getKeyClr());
        GradientDrawable border = new GradientDrawable();
        border.setCornerRadius(Method.dpToPx(context, 12));
        if (isCurrent) {
            border.setStroke(Method.dpToPx(context, 2), Variables.COLOR_ACCENT);
        } else {
            border.setStroke(Method.dpToPx(context, 1), 0x1AFFFFFF);
        }
        holder.card.setForeground(border);
        return convertView;
    }
}
