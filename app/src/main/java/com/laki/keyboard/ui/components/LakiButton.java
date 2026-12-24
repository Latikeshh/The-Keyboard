package com.laki.keyboard.ui.components;

import static com.laki.keyboard.ui.components.LakiLayout.MATCH;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.widget.Button;

import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.Variables;

/**
 * Factory for Button variants. Uses LakiView and LakiParams for minimal LOC.
 */
public class LakiButton {

    public static Button primary(Context context, String text) {
        Button btn = base(context, text);
        int accent = Variables.COLOR_ACCENT;
        int corner = Method.dpToPx(context, 16);
        
        GradientDrawable normal = new GradientDrawable();
        normal.setColor(accent);
        normal.setCornerRadius(corner);
        
        GradientDrawable pressed = new GradientDrawable();
        pressed.setColor(Method.adjustColor(accent, 0.9f, 0.9f));
        pressed.setCornerRadius(corner);
        
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed}, pressed);
        states.addState(new int[]{}, normal);
        
        btn.setBackground(states);
        btn.setTextColor(Color.WHITE);
        return btn;
    }

    public static Button secondary(Context context, String text) {
        Button btn = base(context, text);
        int corner = Method.dpToPx(context, 16);
        
        GradientDrawable normal = new GradientDrawable();
        normal.setColor(0x1AFFFFFF);
        normal.setCornerRadius(corner);
        normal.setStroke(Method.dpToPx(context, 1), 0x33FFFFFF);
        
        GradientDrawable pressed = new GradientDrawable();
        pressed.setColor(0x33FFFFFF);
        pressed.setCornerRadius(corner);
        pressed.setStroke(Method.dpToPx(context, 1), 0x4DFFFFFF);
        
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed}, pressed);
        states.addState(new int[]{}, normal);
        
        btn.setBackground(states);
        btn.setTextColor(0xB3FFFFFF);
        return btn;
    }

    public static Button text(Context context, String text) {
        Button btn = base(context, text);
        btn.setBackground(null);
        btn.setTextColor(Variables.COLOR_ACCENT);
        return btn;
    }

    private static Button base(Context context, String text) {
        Button btn = new Button(context);
        btn.setText(text);
        btn.setAllCaps(false);
        btn.setTextSize(16);
        btn.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        
        // Using our new universal modules to reduce lines
        LakiView.padding(btn, 24, 0, 24, 0);
        
        // Base buttons use standard 54dp height and 8dp margins
        btn.setLayoutParams(new android.widget.LinearLayout.LayoutParams(MATCH, Method.dpToPx(context, 54)));
        LakiParams.margin(btn, 8, 8, 8, 8);
        
        return btn;
    }
}
