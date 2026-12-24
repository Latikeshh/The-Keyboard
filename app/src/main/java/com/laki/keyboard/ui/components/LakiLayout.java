package com.laki.keyboard.ui.components;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;

import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.widget.NestedScrollView;

import com.laki.keyboard.utils.Method;

public class LakiLayout {
    public static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    public static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    public static LinearLayout linear(Context c, int orientation, int w, int h) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(orientation);
        l.setLayoutParams(new ViewGroup.LayoutParams(LakiParams.res(l, w), LakiParams.res(l, h)));
        return l;
    }

    public static LinearLayout vertical(Context c, int w, int h) { return linear(c, LinearLayout.VERTICAL, w, h); }
    public static LinearLayout horizontal(Context c, int w, int h) { return linear(c, LinearLayout.HORIZONTAL, w, h); }
    
    public static FrameLayout frame(Context c, int w, int h) {
        FrameLayout f = new FrameLayout(c);
        f.setLayoutParams(new ViewGroup.LayoutParams(LakiParams.res(f, w), LakiParams.res(f, h)));
        return f;
    }

    public static RelativeLayout relative(Context c, int w, int h) {
        RelativeLayout r = new RelativeLayout(c);
        r.setLayoutParams(new ViewGroup.LayoutParams(LakiParams.res(r, w), LakiParams.res(r, h)));
        return r;
    }

    public static ConstraintLayout constraint(Context c, int w, int h) {
        ConstraintLayout cl = new ConstraintLayout(c);
        cl.setLayoutParams(new ViewGroup.LayoutParams(LakiParams.res(cl, w), LakiParams.res(cl, h)));
        return cl;
    }

    public static GridLayout grid(Context c, int w, int h) {
        GridLayout g = new GridLayout(c);
        g.setLayoutParams(new ViewGroup.LayoutParams(LakiParams.res(g, w), LakiParams.res(g, h)));
        return g;
    }
    
    public static ScrollView scroll(Context c, int w, int h) {
        ScrollView s = new ScrollView(c);
        s.setLayoutParams(new ViewGroup.LayoutParams(LakiParams.res(s, w), LakiParams.res(s, h)));
        return s;
    }

    public static NestedScrollView nestedScroll(Context c, int w, int h) {
        NestedScrollView s = new NestedScrollView(c);
        s.setLayoutParams(new ViewGroup.LayoutParams(LakiParams.res(s, w), LakiParams.res(s, h)));
        return s;
    }

    public static CardView card(Context c, int w, int h) {
        CardView cv = new CardView(c);
        cv.setRadius(Method.dpToPx(c, 20));
        cv.setCardBackgroundColor(0xFF1E1E22);
        cv.setCardElevation(0);
        cv.setUseCompatPadding(true);
        cv.setLayoutParams(new ViewGroup.LayoutParams(LakiParams.res(cv, w), LakiParams.res(cv, h)));
        return cv;
    }

    public static <T extends View> T add(ViewGroup parent, T child, int w, int h) {
        parent.addView(child, LakiParams.generate(parent, w, h));
        return child;
    }
}
