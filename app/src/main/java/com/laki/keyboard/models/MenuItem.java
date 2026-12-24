package com.laki.keyboard.models;

import android.graphics.RectF;
import com.laki.keyboard.utils.ui.icon.IconType;

public class MenuItem {
    public String title;
    public IconType icon;
    public String action;
    public RectF cardBounds = new RectF();
    public boolean isPressed = false;

    public MenuItem(String title, IconType icon, String action) {
        this.title = title;
        this.icon = icon;
        this.action = action;
    }
}

