package com.laki.keyboard.ui.toolbar;

import static com.laki.keyboard.ui.components.LakiLayout.MATCH;
import static com.laki.keyboard.ui.components.LakiLayout.WRAP;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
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
 * A robust overlay dialog for language selection within the IME window.
 * Avoids PopupWindow service context / window token crashes.
 */
public class LanguagePopup {
    private final Context context;
    private final ViewGroup parentView;
    private final View contentView;
    private final OnLanguageSelectedListener listener;
    private final String currentLanguage;
    private View overlayContainer;

    public interface OnLanguageSelectedListener {
        void onLanguageSelected(String lang);
    }

    public LanguagePopup(Context context, View parentView, String currentLanguage, OnLanguageSelectedListener listener) {
        this.context = context;
        this.parentView = (parentView instanceof ViewGroup) ? (ViewGroup) parentView : null;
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
        show();
    }

    public void show() {
        if (isShowing() || parentView == null) return;

        FrameLayout scrim = new FrameLayout(context);
        scrim.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        scrim.setBackgroundColor(0x55000000);
        scrim.setClickable(true);
        scrim.setOnClickListener(v -> dismiss());

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                Method.dpToPx(context, 280),
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.gravity = Gravity.CENTER;
        contentView.setLayoutParams(params);
        contentView.setClickable(true);

        scrim.addView(contentView);
        parentView.addView(scrim);
        overlayContainer = scrim;
        parentView.bringChildToFront(scrim);
    }

    public void dismiss() {
        if (overlayContainer != null && parentView != null) {
            parentView.removeView(overlayContainer);
            overlayContainer = null;
        }
    }

    public boolean isShowing() {
        return overlayContainer != null && overlayContainer.getParent() != null;
    }

    public void dismissImmediately() {
        dismiss();
    }
}
