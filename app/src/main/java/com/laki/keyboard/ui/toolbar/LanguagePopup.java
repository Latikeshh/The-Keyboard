package com.laki.keyboard.ui.toolbar;

import static com.laki.keyboard.ui.components.LakiLayout.MATCH;
import static com.laki.keyboard.ui.components.LakiLayout.WRAP;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import com.laki.keyboard.ui.components.LakiIcon;
import com.laki.keyboard.ui.components.LakiLayout;
import com.laki.keyboard.ui.components.LakiParams;
import com.laki.keyboard.ui.components.LakiText;
import com.laki.keyboard.ui.components.LakiView;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.Variables;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.IconView;

/**
 * A standalone popup for language selection with improved UI alignment.
 * Uses PopupWindow to ensure it appears above the keyboard without shifting layouts.
 */
public class LanguagePopup {
    private final Context context;
    private final View contentView;
    private final OnLanguageSelectedListener listener;
    private final String currentLanguage;
    private PopupWindow popupWindow;

    public interface OnLanguageSelectedListener {
        void onLanguageSelected(String lang);
    }

    public LanguagePopup(Context context, String currentLanguage, OnLanguageSelectedListener listener) {
        this.context = context;
        this.currentLanguage = currentLanguage;
        this.listener = listener;
        this.contentView = createContentView();
    }

    private View createContentView() {
        LinearLayout layout = LakiLayout.vertical(context, MATCH, WRAP);
        layout.setClickable(true);
        LakiView.padding(layout, 12);

        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(Method.dpToPx(context, 24));

        String bgClrStr = Method.getBgClr();
        try {
            if (bgClrStr.contains(",")) {
                String[] parts = bgClrStr.split(",");
                int[] colors = new int[parts.length];
                for (int i = 0; i < parts.length; i++) {
                    colors[i] = Color.parseColor(parts[i].trim());
                }
                shape.setOrientation(GradientDrawable.Orientation.TOP_BOTTOM);
                shape.setColors(colors);
            } else {
                shape.setColor(Color.parseColor(bgClrStr));
            }
        } catch (Exception e) {
            shape.setColor(Color.parseColor(Variables.COLOR_DEFAULT_BG));
        }
        layout.setBackground(shape);

        // Header Section
        LinearLayout header = LakiLayout.add(layout, LakiLayout.horizontal(context, MATCH, WRAP), MATCH, WRAP);
        LakiView.gravity(header, Gravity.CENTER_VERTICAL);
        LakiView.padding(header, 12, 4, 12, 8);

        LakiLayout.add(header, LakiIcon.custom(context, IconType.LANGUAGE, 24, Method.textclr()), WRAP, WRAP).setAlpha(0.6f);

        TextView headerText = LakiLayout.add(header, LakiText.create(context, "Languages", Method.textclr(), 11, true), WRAP, WRAP);
        headerText.setAlpha(0.6f);
        LakiView.padding(headerText, 8, 0, 0, 0);

        String[] displayLangs = {"English", "English - Hindi (Hinglish)", "English - Marathi (Minglish)"};
        String[] storedLangs = {"English", "English - Hindi", "English - Marathi"};
        for (int i = 0; i < displayLangs.length; i++) {
            layout.addView(createItemView(displayLangs[i], storedLangs[i]));
        }

        return layout;
    }

    private View createItemView(final String displayLang, final String storedLang) {
        LinearLayout row = LakiLayout.horizontal(context, MATCH, WRAP);
        LakiView.gravity(row, Gravity.CENTER_VERTICAL);
        LakiView.padding(row, 16, 12, 16, 12);

        TextView textView = LakiLayout.add(row, LakiText.body(context, displayLang, Method.textclr()), 0, WRAP);
        LakiParams.weight(textView, 1.0f);
        textView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));

        if (storedLang.equals(currentLanguage)) {
            GradientDrawable selectedBg = new GradientDrawable();
            int accent = Variables.COLOR_ACCENT;
            selectedBg.setColor((accent & 0x00FFFFFF) | 0x22000000);
            selectedBg.setCornerRadius(Method.dpToPx(context, 16));
            row.setBackground(selectedBg);

            IconView ivCheck = LakiLayout.add(row, LakiIcon.custom(context, IconType.CHECK, 24, Method.textclr()), WRAP, WRAP);
            LakiParams.margin(ivCheck, 12, 0, 0, 0);
        }

        row.setOnClickListener(v -> {
            if (listener != null) listener.onLanguageSelected(storedLang);
            dismiss();
        });

        return row;
    }

    public void show(View anchor) {
        if (isShowing()) return;

        popupWindow = new PopupWindow(contentView, Method.dpToPx(context, 260), ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popupWindow.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popupWindow.setOutsideTouchable(true);
        
        // Use a simple animation style or custom one if needed
        popupWindow.setAnimationStyle(android.R.style.Animation_InputMethod);

        // Show at the bottom of the anchor view with some margin
        popupWindow.showAtLocation(anchor, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, Method.dpToPx(context, 60));
    }

    public void dismiss() {
        if (popupWindow != null && popupWindow.isShowing()) {
            popupWindow.dismiss();
        }
    }

    public boolean isShowing() {
        return popupWindow != null && popupWindow.isShowing();
    }

    public void dismissImmediately() {
        dismiss();
    }
}
