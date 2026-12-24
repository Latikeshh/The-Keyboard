package com.laki.keyboard.models;

import java.util.List;

public class CanvasSettingsSection {
    public String title;
    public List<CanvasSettingsItem> items;

    public CanvasSettingsSection(String title, List<CanvasSettingsItem> items) {
        this.title = title;
        this.items = items;
    }
}
