package com.laki.keyboard.models;

import com.laki.keyboard.utils.ui.icon.IconType;

public class CanvasSettingsItem {
    public String title, desc, action, value;
    public IconType icon;
    public boolean isToggle, isChecked;

    public CanvasSettingsItem(String title, String desc, String action, IconType icon) {
        this.title = title;
        this.desc = desc;
        this.action = action;
        this.icon = icon;
    }

    public CanvasSettingsItem setValue(String val) {
        this.value = val;
        return this;
    }
}
