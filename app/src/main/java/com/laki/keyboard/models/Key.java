package com.laki.keyboard.models;

import android.graphics.Path;
import android.graphics.RectF;
import com.laki.keyboard.utils.ui.icon.IconType;

public class Key {

    public enum Type {
        CHARACTER,
        SHIFT,
        BACKSPACE,
        EMOJI,
        SYMBOL,
        SPACE,
        ENTER,
        MENU
    }

    public String label;      // Text label (for letters, numbers)
    public IconType icon;     // Enum used by Icons.draw()
    public String iconPath;   // SVG path data
    public Path cachedPath;   // Cached android.graphics.Path
    public int code;
    public RectF bounds;
    public Type type;
    public boolean isPressed;
    public String id;         // Match with Variables.keyIds

    public Key(String label, int code, Type type) {
        this.label = label;
        this.code = code;
        this.type = type;
        this.bounds = new RectF();
    }

    public Key(String label, int code, Type type, IconType icon) {
        this(label, code, type);
        this.icon = icon;
    }

    public boolean hasIcon() {
        return icon != null;
    }
}

