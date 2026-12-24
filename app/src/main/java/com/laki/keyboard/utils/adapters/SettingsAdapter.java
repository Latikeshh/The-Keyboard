package com.laki.keyboard.utils.adapters;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.laki.keyboard.models.SettingsItem;
import com.laki.keyboard.ui.components.LakiParams;
import com.laki.keyboard.ui.components.LakiText;
import com.laki.keyboard.ui.components.LakiView;
import com.laki.keyboard.ui.components.SettingsItemUI;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.Variables;

import java.util.List;

public class SettingsAdapter extends BaseAdapter {
    private Context context;
    private List<SettingsItem> items;
    private OnSettingsListener listener;

    private static final int TYPE_ITEM = 0;
    private static final int TYPE_HEADER = 1;

    public interface OnSettingsListener {
        void onSettingChanged(SettingsItem item, boolean isChecked);
        void onItemClicked(SettingsItem item);
    }

    public SettingsAdapter(Context context, List<SettingsItem> items, OnSettingsListener listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
    }

    @Override public int getCount() { return items.size(); }
    @Override public Object getItem(int position) { return items.get(position); }
    @Override public long getItemId(int position) { return position; }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).isHeader ? TYPE_HEADER : TYPE_ITEM;
    }

    @Override
    public int getViewTypeCount() {
        return 2;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        final SettingsItem item = items.get(position);
        int type = getItemViewType(position);

        if (type == TYPE_HEADER) {
            if (convertView == null) {
                convertView = LakiText.sectionTitle(context, "");
                LakiView.padding(convertView, 16, 32, 16, 8);
            }
            ((TextView) convertView).setText(item.title);
            return convertView;
        }

        SettingsViewHolder holder;
        if (convertView == null) {
            convertView = SettingsItemUI.create(context);
        }
        holder = (SettingsViewHolder) convertView.getTag();

        holder.tvTitle.setText(item.title);

        if (item.icon != null) {
            holder.ivIcon.setVisibility(View.VISIBLE);
            holder.ivIcon.setIcon(item.icon);
            int iconSize = Variables.AppIcons;
            ViewGroup.LayoutParams lp = holder.ivIcon.getLayoutParams();
            lp.width = Method.dpToPx(context, iconSize);
            lp.height = Method.dpToPx(context, iconSize);
            holder.ivIcon.setLayoutParams(lp);
            LakiParams.margin(holder.ivIcon, 0, 0, 12, 0);
        } else {
            holder.ivIcon.setVisibility(View.GONE);
        }

        if (item.isSwitch) {
            holder.tvValue.setVisibility(View.GONE);
            holder.itemSwitch.setVisibility(View.VISIBLE);
            holder.itemSwitch.setOnCheckedChangeListener(null);
            holder.itemSwitch.setChecked(item.switchState);
            holder.itemSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
                item.switchState = isChecked;
                if (listener != null) listener.onSettingChanged(item, isChecked);
            });
        } else {
            holder.itemSwitch.setVisibility(View.GONE);
            if (item.value != null && !item.value.isEmpty()) {
                holder.tvValue.setVisibility(View.VISIBLE);
                holder.tvValue.setText(item.value);
            } else {
                holder.tvValue.setVisibility(View.GONE);
            }
        }

        if (item.label != null && !item.label.isEmpty()) {
            holder.tvLabel.setVisibility(View.VISIBLE);
            holder.tvLabel.setText(item.label);
            if (item.labelColor != 0) {
                holder.tvLabel.setTextColor(item.labelColor);
            } else {
                holder.tvLabel.setTextColor(0xFF4285F4); 
            }
            if (item.labelBgColor != 0) {
                holder.tvLabel.setBackground(Method.getRoundedDrawable(context, 6, item.labelBgColor));
            } else {
                holder.tvLabel.setBackground(Method.getRoundedDrawable(context, 6, 0x1A4285F4));
            }
        } else {
            holder.tvLabel.setVisibility(View.GONE);
        }

        holder.rootLayout.setOnClickListener(v -> {
            if (item.isSwitch) {
                holder.itemSwitch.toggle();
            } else if (listener != null) {
                listener.onItemClicked(item);
            }
        });

        return convertView;
    }
}
