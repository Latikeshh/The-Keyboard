package com.laki.keyboard.utils.adapters;

import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.widget.SwitchCompat;
import com.laki.keyboard.utils.ui.icon.IconView;

/**
 * ViewHolder for SettingsAdapter to keep the adapter code clean.
 */
public class SettingsViewHolder {
    public TextView tvTitle;
    public TextView tvValue;
    public TextView tvLabel;
    public SwitchCompat itemSwitch;
    public IconView ivIcon;
    public LinearLayout rootLayout;
}
