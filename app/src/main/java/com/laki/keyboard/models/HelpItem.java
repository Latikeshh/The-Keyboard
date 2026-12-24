package com.laki.keyboard.models;

import com.laki.keyboard.utils.ui.icon.IconType;

public class HelpItem {
    private String title;
    private String description;
    private IconType icon;
    private String showcase;

    public HelpItem(String title, String description, IconType icon, String showcase) {
        this.title = title;
        this.description = description;
        this.icon = icon;
        this.showcase = showcase;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public IconType getIcon() { return icon; }
    public String getShowcase() { return showcase; }
}

