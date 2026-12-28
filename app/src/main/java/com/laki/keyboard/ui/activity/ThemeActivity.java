package com.laki.keyboard.ui.activity;

import static com.laki.keyboard.ui.components.LakiLayout.MATCH;
import static com.laki.keyboard.ui.components.LakiLayout.WRAP;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.widget.SwitchCompat;
import androidx.cardview.widget.CardView;

import com.laki.keyboard.models.ThemeModel;
import com.laki.keyboard.ui.components.LakiDialog;
import com.laki.keyboard.ui.components.LakiLayout;
import com.laki.keyboard.ui.components.LakiParams;
import com.laki.keyboard.ui.components.LakiText;
import com.laki.keyboard.ui.components.LakiView;
import com.laki.keyboard.ui.views.KeyboardPreviewView;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.Variables;
import com.laki.keyboard.utils.adapters.ThemeAdapter;
import com.laki.keyboard.utils.ui.UtilsTheme;

import java.util.ArrayList;
import java.util.List;

public class ThemeActivity extends BaseActivity {

    private CardView currentCard;
    private View currentDot;
    private LinearLayout container;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = LakiLayout.scroll(this, MATCH, MATCH);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);

        container = LakiLayout.add(scroll, LakiLayout.vertical(this, MATCH, WRAP), MATCH, WRAP);
        LakiView.padding(container, 16, 8, 16, 8);

        setLakiContentView(scroll, "Theme", "Personalize your keyboard");

        setupMyThemesSection();
        setupSections();
        refreshCurrentPreview();
    }

    private void setupMyThemesSection() {
        LakiLayout.add(container, LakiText.body(this, "My themes", 0xB3FFFFFF), MATCH, WRAP);

        // Fixed width 110dp to prevent MATCH_PARENT behavior
        currentCard = LakiLayout.add(container, LakiLayout.card(this, 110, 80), 110, 80);
        LakiParams.margin(currentCard, 0, 12, 0, 24);

        RelativeLayout inner = LakiLayout.add(currentCard, LakiLayout.relative(this, MATCH, MATCH), MATCH, MATCH);

        View decorativeBar = LakiLayout.add(inner, new View(this), 40, 6);
        decorativeBar.setBackgroundColor(0x4DFFFFFF);
        LakiParams.rule(decorativeBar, RelativeLayout.ALIGN_PARENT_BOTTOM);
        LakiParams.rule(decorativeBar, RelativeLayout.CENTER_HORIZONTAL);
        LakiParams.margin(decorativeBar, 0, 0, 0, 12);

        currentDot = LakiLayout.add(inner, new View(this), 8, 8);
        LakiParams.rule(currentDot, RelativeLayout.ALIGN_PARENT_BOTTOM);
        LakiParams.rule(currentDot, RelativeLayout.ALIGN_PARENT_RIGHT);
        LakiParams.margin(currentDot, 0, 0, 12, 10);

        currentCard.setOnClickListener(v -> showApplyDialog(new ThemeModel(Method.getBgClr(), Method.getKeyClr(), Method.getTxtClr())));
    }

    private void setupSections() {
        addSection("Suave & Clean", UtilsTheme.getSuaveWhiteThemes());
        addSection("Kawaii & Cute", UtilsTheme.getKawaiiThemes());
        addSection("Default", UtilsTheme.getDefaultThemes());
        addSection("Colours", UtilsTheme.getColoursThemes());
        addSection("Dark gradient", UtilsTheme.getDarkGradientThemes());
        addSection("Light gradient", UtilsTheme.getLightGradientThemes());
        addSection("Special Themes", UtilsTheme.getAdditionalThemes());
    }

    private void addSection(String title, List<ThemeModel> themes) {
        LinearLayout section = LakiLayout.add(container, LakiLayout.vertical(this, MATCH, WRAP), MATCH, WRAP);
        LakiParams.margin(section, 0, 0, 0, 24);

        RelativeLayout header = LakiLayout.add(section, LakiLayout.relative(this, MATCH, WRAP), MATCH, WRAP);
        LakiParams.margin(header, 0, 0, 0, 12);

        TextView tvTitle = LakiLayout.add(header, LakiText.body(this, title, 0xB3FFFFFF), WRAP, WRAP);
        LakiParams.rule(tvTitle, RelativeLayout.ALIGN_PARENT_LEFT);
        LakiParams.rule(tvTitle, RelativeLayout.CENTER_VERTICAL);

        TextView tvToggle = LakiLayout.add(header, LakiText.status(this, "", Variables.COLOR_ACCENT), WRAP, WRAP);
        LakiParams.rule(tvToggle, RelativeLayout.ALIGN_PARENT_RIGHT);
        LakiParams.rule(tvToggle, RelativeLayout.CENTER_VERTICAL);
        LakiView.padding(tvToggle, 4);

        GridView gridView = new GridView(this);
        gridView.setNumColumns(3);
        gridView.setVerticalSpacing(Method.dpToPx(this, 12));
        gridView.setHorizontalSpacing(Method.dpToPx(this, 12));
        section.addView(gridView);

        List<ThemeModel> displayList = new ArrayList<>();
        int initialCount = 6;
        if (themes.size() <= initialCount) {
            displayList.addAll(themes);
            tvToggle.setVisibility(View.GONE);
        } else {
            displayList.addAll(themes.subList(0, initialCount));
            tvToggle.setVisibility(View.VISIBLE);
            tvToggle.setText("See more");
        }

        ThemeAdapter adapter = new ThemeAdapter(this, displayList);
        gridView.setAdapter(adapter);
        updateGridHeight(gridView, displayList.size());

        tvToggle.setOnClickListener(v -> {
            boolean expanded = (boolean) (v.getTag() != null ? v.getTag() : false);
            displayList.clear();
            if (expanded) {
                displayList.addAll(themes.subList(0, initialCount));
                tvToggle.setText("See more");
                v.setTag(false);
            } else {
                displayList.addAll(themes);
                tvToggle.setText("See less");
                v.setTag(true);
            }
            adapter.notifyDataSetChanged();
            updateGridHeight(gridView, displayList.size());
        });

        gridView.setOnItemClickListener((parent, view, position, id) -> showApplyDialog(displayList.get(position)));
    }

    private void updateGridHeight(GridView gridView, int count) {
        int rows = (int) Math.ceil(count / 3.0);
        int rowHeight = Method.dpToPx(this, 92);
        ViewGroup.LayoutParams params = gridView.getLayoutParams();
        if (params != null) {
            params.height = rows * rowHeight;
            gridView.setLayoutParams(params);
        }
    }

    private void refreshCurrentPreview() {
        if (currentCard != null && currentDot != null) {
            Method.applyBackground(currentCard, Method.getBgClr());
            Method.applyBackground(currentDot, Method.getKeyClr());
            if (container != null) {
                for (int i = 0; i < container.getChildCount(); i++) {
                    View section = container.getChildAt(i);
                    if (section instanceof LinearLayout) {
                        LinearLayout ll = (LinearLayout) section;
                        if (ll.getChildCount() > 1) {
                            View grid = ll.getChildAt(1);
                            if (grid instanceof GridView) {
                                ((BaseAdapter) ((GridView) grid).getAdapter()).notifyDataSetChanged();
                            }
                        }
                    }
                }
            }
        }
    }

    private void showApplyDialog(ThemeModel theme) {
        LinearLayout content = LakiLayout.vertical(this, MATCH, WRAP);

        KeyboardPreviewView preview = LakiLayout.add(content, new KeyboardPreviewView(this), MATCH, WRAP);
        LakiParams.margin(preview, 0, 0, 0, 24);

        LinearLayout row = LakiLayout.add(content, LakiLayout.horizontal(this, MATCH, WRAP), MATCH, WRAP);
        LakiView.gravity(row, Gravity.CENTER_VERTICAL);
        LakiParams.margin(row, 0, 0, 0, 32);

        TextView tvBorder = LakiLayout.add(row, LakiText.body(this, "Key borders", true), 0, WRAP);
        LakiParams.weight(tvBorder, 1.0f);

        SwitchCompat borderSwitch = new SwitchCompat(this);
        Method.styleSwitch(borderSwitch);
        row.addView(borderSwitch);

        new LakiDialog(this)
                .setTitle("Apply Theme")
                .setCustomView(content)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Apply", v -> {
                    Method.setTheme(theme.bg, theme.key, theme.text, borderSwitch.isChecked());
                    refreshCurrentPreview();
                })
                .show();

        preview.getKeyboardRoot().setPreviewColors(theme.bg, theme.key, theme.text);
        borderSwitch.setChecked(Method.showKeyBorders());
        preview.getKeyboardView().setShowBorders(borderSwitch.isChecked());
        borderSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> preview.getKeyboardView().setShowBorders(isChecked));
    }
}
