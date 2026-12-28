package com.laki.keyboard.ui.activity;

import static com.laki.keyboard.ui.components.LakiLayout.MATCH;
import static com.laki.keyboard.ui.components.LakiLayout.WRAP;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.widget.SwitchCompat;

import com.laki.keyboard.models.ThemeModel;
import com.laki.keyboard.ui.components.LakiDialog;
import com.laki.keyboard.ui.components.LakiLayout;
import com.laki.keyboard.ui.components.LakiParams;
import com.laki.keyboard.ui.components.LakiText;
import com.laki.keyboard.ui.components.LakiView;
import com.laki.keyboard.ui.views.KeyboardPreviewView;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.adapters.ThemeAdapter;
import com.laki.keyboard.utils.ui.UtilsTheme;

import java.util.ArrayList;
import java.util.List;

public class AllThemesActivity extends BaseActivity {

    private GridView gridView;
    private ThemeAdapter adapter;
    private final List<ThemeModel> allThemes = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = LakiLayout.scroll(this, MATCH, MATCH);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);

        LinearLayout container = LakiLayout.add(scroll, LakiLayout.vertical(this, MATCH, WRAP), MATCH, WRAP);
        LakiView.padding(container, 16, 16, 16, 16);

        setLakiContentView(scroll, "All Themes", "Explore all keyboard themes");

        loadAllThemes();

        gridView = new GridView(this);
        gridView.setNumColumns(3);
        gridView.setVerticalSpacing(Method.dpToPx(this, 12));
        gridView.setHorizontalSpacing(Method.dpToPx(this, 12));
        container.addView(gridView);

        adapter = new ThemeAdapter(this, allThemes);
        gridView.setAdapter(adapter);
        updateGridHeight(allThemes.size());

        gridView.setOnItemClickListener((parent, view, position, id) -> showApplyDialog(allThemes.get(position)));
    }

    private void loadAllThemes() {
        allThemes.clear();
        allThemes.addAll(UtilsTheme.getDefaultThemes());
        allThemes.addAll(UtilsTheme.getColoursThemes());
        allThemes.addAll(UtilsTheme.getDarkGradientThemes());
        allThemes.addAll(UtilsTheme.getLightGradientThemes());
        allThemes.addAll(UtilsTheme.getAdditionalThemes());
    }

    private void updateGridHeight(int count) {
        int rows = (int) Math.ceil(count / 3.0);
        int rowHeight = Method.dpToPx(this, 92);
        ViewGroup.LayoutParams params = gridView.getLayoutParams();
        if (params != null) {
            params.height = rows * rowHeight;
            gridView.setLayoutParams(params);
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
                    adapter.notifyDataSetChanged();
                })
                .show();

        preview.getKeyboardRoot().setPreviewColors(theme.bg, theme.key, theme.text);
        borderSwitch.setChecked(Method.showKeyBorders());
        preview.getKeyboardView().setShowBorders(borderSwitch.isChecked());
        borderSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> preview.getKeyboardView().setShowBorders(isChecked));
    }
}
