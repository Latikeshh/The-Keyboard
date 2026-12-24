package com.laki.keyboard.ui.components;

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.laki.keyboard.utils.Method;

/**
 * Global View Utilities with Chaining support.
 */
public class LakiView {
    
    private static int res(Context c, int d) {
        return (d <= 0 && d != -1 && d != -2) ? d : Method.dpToPx(c, (float) d);
    }

    public static <T extends View> T padding(T v, int p) {
        return padding(v, p, p, p, p);
    }

    public static <T extends View> T padding(T v, int l, int t, int r, int b) {
        v.setPadding(res(v.getContext(), l), res(v.getContext(), t), res(v.getContext(), r), res(v.getContext(), b));
        return v;
    }

    public static <T extends View> T gravity(T v, int g) {
        if (v instanceof LinearLayout) ((LinearLayout) v).setGravity(g);
        else if (v instanceof RelativeLayout) ((RelativeLayout) v).setGravity(g);
        else if (v instanceof TextView) ((TextView) v).setGravity(g);
        return v;
    }

    public static <T extends View> T bg(T v, int color) {
        v.setBackgroundColor(color);
        return v;
    }
}
