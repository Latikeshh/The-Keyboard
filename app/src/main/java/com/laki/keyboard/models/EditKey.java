package com.laki.keyboard.models;

import android.graphics.RectF;
import com.laki.keyboard.utils.ui.icon.IconType;

public class EditKey {
    public String label;
    public String action;
    public IconType icon;
    public RectF bounds = new RectF();
    public boolean isPressed;

    public EditKey(String label, String action, IconType icon) {
        this.label = label;
        this.action = action;
        this.icon = icon;
    }
}
