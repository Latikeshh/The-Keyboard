package com.laki.keyboard.ui.components;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.TextView;

/**
 * Enhanced Universal LakiText Component.
 * Optimized for maximum LOC reduction and dynamic styling.
 */
public class LakiText {

    // ==========================================
    // CORE BUILDER
    // ==========================================

    public static TextView create(Context context, String text) {
        TextView tv = new TextView(context);
        tv.setText(text);
        return tv;
    }

    public static TextView create(Context context, String text, int color) {
        TextView tv = create(context, text);
        tv.setTextColor(color);
        return tv;
    }

    public static TextView create(Context context, String text, boolean bold) {
        TextView tv = create(context, text);
        if (bold) tv.setTypeface(null, Typeface.BOLD);
        return tv;
    }

    public static TextView create(Context context, String text, int color, float sizeSp) {
        TextView tv = create(context, text, color);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        return tv;
    }

    public static TextView create(Context context, String text, int color, float sizeSp, boolean bold) {
        TextView tv = create(context, text, color, sizeSp);
        if (bold) tv.setTypeface(null, Typeface.BOLD);
        return tv;
    }

    public static TextView create(Context context, String text, int color, float sizeSp, boolean bold, float letterSpacing, float lineSpacing) {
        TextView tv = create(context, text, color, sizeSp, bold);
        tv.setLetterSpacing(letterSpacing);
        tv.setLineSpacing(0, lineSpacing);
        return tv;
    }

    // ==========================================
    // DYNAMIC PRESETS (Overloaded for Flexibility)
    // ==========================================

    // Big Header (32sp)
    public static TextView bigHeader(Context c, String text) { return create(c, text, Color.WHITE, 32, true); }
    public static TextView bigHeader(Context c, String text, int color) { return create(c, text, color, 32, true); }
    public static TextView bigHeader(Context c, String text, boolean bold) { return create(c, text, Color.WHITE, 32, bold); }
    public static TextView bigHeader(Context c, String text, int color, boolean bold) { return create(c, text, color, 32, bold); }

    // Header (18sp)
    public static TextView header(Context c, String text) { return create(c, text, Color.WHITE, 18, true); }
    public static TextView header(Context c, String text, int color) { return create(c, text, color, 18, true); }
    public static TextView header(Context c, String text, boolean bold) { return create(c, text, Color.WHITE, 18, bold); }
    public static TextView header(Context c, String text, int color, boolean bold) { return create(c, text, color, 18, bold); }

    // Body (16sp)
    public static TextView body(Context c, String text) { return create(c, text, 0xCCFFFFFF, 16, false, 0f, 1.2f); }
    public static TextView body(Context c, String text, int color) { return create(c, text, color, 16, false, 0f, 1.2f); }
    public static TextView body(Context c, String text, boolean bold) { return create(c, text, 0xCCFFFFFF, 16, bold, 0f, 1.2f); }
    public static TextView body(Context c, String text, int color, boolean bold) { return create(c, text, color, 16, bold, 0f, 1.2f); }

    // Subtitle (14sp)
    public static TextView subtitle(Context c, String text) { return create(c, text, 0x80FFFFFF, 14); }
    public static TextView subtitle(Context c, String text, int color) { return create(c, text, color, 14); }
    public static TextView subtitle(Context c, String text, boolean bold) { return create(c, text, 0x80FFFFFF, 14, bold); }
    public static TextView subtitle(Context c, String text, int color, boolean bold) { return create(c, text, color, 14, bold); }

    // Small (12sp)
    public static TextView small(Context c, String text) { return create(c, text, 0x99FFFFFF, 12); }
    public static TextView small(Context c, String text, int color) { return create(c, text, color, 12); }
    public static TextView small(Context c, String text, boolean bold) { return create(c, text, 0x99FFFFFF, 12, bold); }
    public static TextView small(Context c, String text, int color, boolean bold) { return create(c, text, color, 12, bold); }

    // Tiny (10sp)
    public static TextView tiny(Context c, String text) { return create(c, text, 0x80FFFFFF, 10); }
    public static TextView tiny(Context c, String text, int color) { return create(c, text, color, 10); }
    public static TextView tiny(Context c, String text, boolean bold) { return create(c, text, 0x80FFFFFF, 10, bold); }
    public static TextView tiny(Context c, String text, int color, boolean bold) { return create(c, text, color, 10, bold); }

    // ==========================================
    // SPECIALIZED & COMPATIBILITY
    // ==========================================

    public static TextView code(Context c, String text) {
        TextView tv = create(c, text, Color.WHITE, 13);
        tv.setTypeface(Typeface.MONOSPACE);
        tv.setLineSpacing(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 6, c.getResources().getDisplayMetrics()), 1.0f);
        return tv;
    }

    public static TextView status(Context c, String text, int color) { return create(c, text, color, 14, true); }
    public static TextView status(Context c, String text, int color, boolean bold) { return create(c, text, color, 14, bold); }

    public static TextView sectionTitle(Context c, String text) {
        return create(c, text.toUpperCase(), 0x66FFFFFF, 11, true, 0.1f, 1.0f);
    }

    public static TextView centerBody(Context c, String text) {
        TextView tv = body(c, text);
        tv.setGravity(Gravity.CENTER);
        return tv;
    }

    // ==========================================
    // APPLY STYLES
    // ==========================================

    public static void applyHeaderStyle(TextView tv) {
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    }

    public static void applyBodyStyle(TextView tv) {
        tv.setTextColor(0xCCFFFFFF);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tv.setLineSpacing(0, 1.2f);
    }

    public static void applySubtitleStyle(TextView tv) {
        tv.setTextColor(0x80FFFFFF);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
    }
}
