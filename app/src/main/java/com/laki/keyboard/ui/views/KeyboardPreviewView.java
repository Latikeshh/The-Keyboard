package com.laki.keyboard.ui.views;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.AttributeSet;
import android.widget.FrameLayout;
import com.laki.keyboard.utils.Method;

public class KeyboardPreviewView extends FrameLayout {

    private RootLayoutKeyboard keyboardRoot;

    public KeyboardPreviewView(Context context) {
        super(context);
        init(context);
    }

    public KeyboardPreviewView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        GradientDrawable containerBg = new GradientDrawable();
        containerBg.setColor(Color.parseColor("#1A1A1A"));
        containerBg.setCornerRadius(Method.dpToPx(context, 16));
        setBackground(containerBg);
        setClipToOutline(true);

        int p = Method.dpToPx(context, 4);
        setPadding(p, p, p, p);

        keyboardRoot = new RootLayoutKeyboard(context);
        addView(keyboardRoot, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
    }

    public RootLayoutKeyboard getKeyboardRoot() {
        return keyboardRoot;
    }

    public QwertyCanvasKeyboardView getKeyboardView() {
        return keyboardRoot.getKeyboardView();
    }
}


