package com.laki.keyboard.ui.activity;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import androidx.activity.EdgeToEdge;

import com.laki.keyboard.managers.OverallShared;
import com.laki.keyboard.models.Key;
import com.laki.keyboard.ui.components.LakiButton;
import com.laki.keyboard.ui.components.LakiLayout;
import com.laki.keyboard.ui.components.LakiParams;
import com.laki.keyboard.ui.components.LakiText;
import com.laki.keyboard.ui.components.LakiToast;
import com.laki.keyboard.ui.components.LakiView;
import com.laki.keyboard.ui.views.KeyboardPreviewView;
import com.laki.keyboard.ui.views.QwertyCanvasKeyboardView;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.adapters.ColorAdapter;

public class HighlightKeyActivity extends BaseActivity {

    private String selectedKey = "";
    private int selectedColor = Color.YELLOW;
    private OverallShared prefs;
    private KeyboardPreviewView previewView;

    private final int[] colors = {
        Color.parseColor("#FFD700"), // Gold
        Color.parseColor("#FF4500"), // OrangeRed
        Color.parseColor("#32CD32"), // LimeGreen
        Color.parseColor("#1E90FF"), // DodgerBlue
        Color.parseColor("#FF69B4"), // HotPink
        Color.parseColor("#8A2BE2"), // BlueViolet
        Color.parseColor("#00FFFF"), // Cyan
        Color.parseColor("#F0E68C"), // Khaki
        Color.parseColor("#FF7F50"), // Coral
        Color.parseColor("#7FFF00")  // Chartreuse
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        prefs = OverallShared.getInstance(this);
        selectedKey = prefs.getString("h_key", " ");
        selectedColor = prefs.getInt("h_color", Color.YELLOW);

        // Root Container
        LinearLayout root = LakiLayout.vertical(this, LakiLayout.MATCH, LakiLayout.MATCH);
        root.setBackgroundColor(Color.BLACK);

        // Standardized Toolbar
        root.addView(createLakiToolbar("Highlight Key", "Select your favorite character", true, null, null));

        // Scrollable Content
        ScrollView scroll = LakiLayout.add(root, LakiLayout.scroll(this, LakiLayout.MATCH, 0), LakiLayout.MATCH, 0);
        LakiParams.weight(scroll, 1.0f);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);

        LinearLayout content = LakiLayout.add(scroll, LakiLayout.vertical(this, LakiLayout.MATCH, LakiLayout.WRAP), LakiLayout.MATCH, LakiLayout.WRAP);
        LakiView.padding(content, 24, 0, 24, 24);

        // Instruction 1
        LakiLayout.add(content, LakiText.subtitle(this, "Select Key by tapping on it"), LakiLayout.MATCH, LakiLayout.WRAP);
        LakiParams.margin(content.getChildAt(content.getChildCount()-1), 0, 24, 0, 12);

        previewView = LakiLayout.add(content, new KeyboardPreviewView(this), LakiLayout.MATCH, LakiLayout.WRAP);

        // Instruction 2
        LakiLayout.add(content, LakiText.subtitle(this, "Select Highlight Color"), LakiLayout.MATCH, LakiLayout.WRAP);
        LakiParams.margin(content.getChildAt(content.getChildCount()-1), 0, 32, 0, 12);

        GridView gvColors = LakiLayout.add(content, new GridView(this), LakiLayout.MATCH, 120);
        gvColors.setNumColumns(5);
        gvColors.setVerticalSpacing(Method.dpToPx(this, 12));
        gvColors.setHorizontalSpacing(Method.dpToPx(this, 12));
        gvColors.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);

        // Action Button
        Button btnSave = LakiLayout.add(content, LakiButton.primary(this, "SAVE CHANGES"), LakiLayout.MATCH, LakiLayout.WRAP);
        LakiParams.margin(btnSave, 0, 24, 0, 0);

        setContentView(root);

        gvColors.setAdapter(new ColorAdapter(this, colors, selectedColor, color -> {
            selectedColor = color;
            updateKeyboardPreview();
        }));
        updateKeyboardPreview();

        previewView.getKeyboardView().setOnKeyEventListener(new QwertyCanvasKeyboardView.OnKeyEventListener() {
            @Override
            public void onKey(Key key) {
                if (Key.Type.CHARACTER == key.type) {
                    String label = key.label.toLowerCase();
                    if (label.length() == 1 && label.charAt(0) >= 'a' && label.charAt(0) <= 'z') {
                        selectedKey = label;
                        updateKeyboardPreview();
                    }
                }
            }

            @Override
            public void onCursorMove(int direction) {
                // Not needed for preview
            }

            @Override
            public void onBackspaceLongPress() {
                // Not needed for preview
            }
        });

        btnSave.setOnClickListener(v -> {
            prefs.edit()
                .putString("h_key", selectedKey)
                .putInt("h_color", selectedColor)
                .apply();
            LakiToast.showSuccess(this, "Key Highlight Saved!");
            finish();
        });
    }

    private void updateKeyboardPreview() {
        if (previewView != null) {
            previewView.getKeyboardView().setHighlight(selectedKey, selectedColor);
        }
    }
}
