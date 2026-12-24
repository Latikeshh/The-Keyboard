package com.laki.keyboard.models;

import com.laki.keyboard.utils.ui.icon.IconType;

public class SettingsItem {
    public String title;
    public String action;
    public String value;
    public String label;
    public int labelColor = 0; // 0 means default
    public int labelBgColor = 0; // 0 means default
    public IconType icon;
    public boolean isSwitch;
    public boolean switchState;
    public boolean isHeader;

    public SettingsItem(String title, String action) {
        this(title, action, null, null, false, false);
    }

    public static SettingsItem header(String title) {
        SettingsItem item = new SettingsItem(title, null);
        item.isHeader = true;
        return item;
    }

    public SettingsItem(String title, String action, String value) {
        this(title, action, value, null, false, false);
    }

    public SettingsItem(String title, String action, String value, IconType icon) {
        this(title, action, value, icon, false, false);
    }

    public SettingsItem(String title, String action, boolean switchState) {
        this(title, action, null, null, true, switchState);
    }

    public SettingsItem(String title, String action, boolean switchState, IconType icon) {
        this(title, action, null, icon, true, switchState);
    }

    public SettingsItem(String title, String action, String value, IconType icon, boolean isSwitch, boolean switchState) {
        this.title = title;
        this.action = action;
        this.value = value;
        this.icon = icon;
        this.isSwitch = isSwitch;
        this.switchState = switchState;
        this.isHeader = false;
    }
}
