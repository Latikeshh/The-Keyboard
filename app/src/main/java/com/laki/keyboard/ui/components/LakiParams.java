package com.laki.keyboard.ui.components;

import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import androidx.constraintlayout.widget.ConstraintLayout;

import com.laki.keyboard.utils.Method;

public class LakiParams {
    public static int res(View v, int d) {
        if (v == null || d == -1 || d == -2 || d == 0) return d;
        return Method.dpToPx(v.getContext(), (float) d);
    }

    public static ViewGroup.LayoutParams generate(ViewGroup parent, int w, int h) {
        int rw = res(parent, w), rh = res(parent, h);
        if (parent instanceof LinearLayout) return new LinearLayout.LayoutParams(rw, rh);
        if (parent instanceof FrameLayout) return new FrameLayout.LayoutParams(rw, rh);
        if (parent instanceof RelativeLayout) return new RelativeLayout.LayoutParams(rw, rh);
        if (parent instanceof ConstraintLayout) return new ConstraintLayout.LayoutParams(rw, rh);
        if (parent instanceof GridLayout) return new GridLayout.LayoutParams(new ViewGroup.MarginLayoutParams(rw, rh));
        return new ViewGroup.LayoutParams(rw, rh);
    }

    public static <T extends View> T margin(T v, int l, int t, int r, int b) {
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp instanceof ViewGroup.MarginLayoutParams) {
            ((ViewGroup.MarginLayoutParams) lp).setMargins(res(v, l), res(v, t), res(v, r), res(v, b));
            v.requestLayout();
        }
        return v;
    }

    public static <T extends View> T gravity(T v, int g) {
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp instanceof LinearLayout.LayoutParams) ((LinearLayout.LayoutParams) lp).gravity = g;
        if (lp instanceof FrameLayout.LayoutParams) ((FrameLayout.LayoutParams) lp).gravity = g;
        v.requestLayout();
        return v;
    }

    public static <T extends View> T weight(T v, float w) {
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp instanceof LinearLayout.LayoutParams) {
            ((LinearLayout.LayoutParams) lp).weight = w;
            v.requestLayout();
        }
        return v;
    }

    public static <T extends View> T rule(T v, int r) {
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp instanceof RelativeLayout.LayoutParams) ((RelativeLayout.LayoutParams) lp).addRule(r);
        return v;
    }

    public static <T extends View> T rule(T v, int r, int s) {
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp instanceof RelativeLayout.LayoutParams) ((RelativeLayout.LayoutParams) lp).addRule(r, s);
        return v;
    }

    public static <T extends View> T constraint(T v, int anchor, int side, int target, int margin) {
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp instanceof ConstraintLayout.LayoutParams) {
            ConstraintLayout.LayoutParams clp = (ConstraintLayout.LayoutParams) lp;
            int m = res(v, margin);
            switch (anchor) {
                case 0: // Left
                    if (side == 0) clp.leftToLeft = target; else clp.leftToRight = target;
                    clp.leftMargin = m;
                    break;
                case 1: // Top
                    if (side == 1) clp.topToTop = target; else clp.topToBottom = target;
                    clp.topMargin = m;
                    break;
                case 2: // Right
                    if (side == 2) clp.rightToRight = target; else clp.rightToLeft = target;
                    clp.rightMargin = m;
                    break;
                case 3: // Bottom
                    if (side == 3) clp.bottomToBottom = target; else clp.bottomToTop = target;
                    clp.bottomMargin = m;
                    break;
            }
            v.requestLayout();
        }
        return v;
    }
}
