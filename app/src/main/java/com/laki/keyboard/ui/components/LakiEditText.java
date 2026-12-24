package com.laki.keyboard.ui.components;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.EditText;

import com.laki.keyboard.utils.Method;

/**
 * Universal LakiEditText Component.
 * Optimized for maximum LOC reduction and dynamic styling.
 */
public class LakiEditText {

    public static EditText create(Context context, String hint) {
        EditText et = new EditText(context);
        et.setHint(hint);
        et.setHintTextColor(0x4DFFFFFF);
        et.setTextColor(Color.WHITE);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        
        int p = Method.dpToPx(context, 16);
        et.setPadding(p, p, p, p);
        
        applyStyle(et, 0x0DFFFFFF, 12, 0x1AFFFFFF);
        return et;
    }

    public static EditText normal(Context context, String hint) {
        EditText et = create(context, hint);
        et.setSingleLine(true);
        return et;
    }

    public static EditText multiLine(Context context, String hint, int minLines) {
        EditText et = create(context, hint);
        et.setGravity(Gravity.TOP);
        et.setSingleLine(false);
        et.setMinLines(minLines);
        return et;
    }

    public static EditText search(Context context, String hint) {
        EditText et = normal(context, hint);
        applyStyle(et, 0x1AFFFFFF, 25, 0x33FFFFFF);
        return et;
    }

    public static void applyStyle(EditText et, int bgColor, int radiusDp, int strokeColor) {
        Context context = et.getContext();
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(bgColor);
        gd.setCornerRadius(Method.dpToPx(context, radiusDp));
        gd.setStroke(Method.dpToPx(context, 1), strokeColor);
        et.setBackground(gd);
    }
}
