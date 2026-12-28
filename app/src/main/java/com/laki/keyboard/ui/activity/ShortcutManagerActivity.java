package com.laki.keyboard.ui.activity;

import static com.laki.keyboard.ui.components.LakiLayout.MATCH;
import static com.laki.keyboard.ui.components.LakiLayout.WRAP;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;

import com.laki.keyboard.managers.UserDictionaryDatabase;
import com.laki.keyboard.ui.components.LakiButton;
import com.laki.keyboard.ui.components.LakiEditText;
import com.laki.keyboard.ui.components.LakiLayout;
import com.laki.keyboard.ui.components.LakiParams;
import com.laki.keyboard.ui.components.LakiText;
import com.laki.keyboard.ui.components.LakiToast;
import com.laki.keyboard.ui.components.LakiToolbar;
import com.laki.keyboard.ui.components.LakiView;
import com.laki.keyboard.utils.Method;

import java.util.Map;

public class ShortcutManagerActivity extends BaseActivity {

    private EditText etShortcutKey;
    private EditText etShortcutExpansion;
    private LinearLayout listContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        LinearLayout root = LakiLayout.vertical(this, MATCH, MATCH);
        root.setBackgroundColor(Color.parseColor("#0F0F12"));

        root.addView(LakiToolbar.standard(this, "Text Shortcuts Manager"));

        ScrollView scroll = LakiLayout.add(root, LakiLayout.scroll(this, MATCH, 0), MATCH, 0);
        LakiParams.weight(scroll, 1.0f);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);

        LinearLayout content = LakiLayout.add(scroll, LakiLayout.vertical(this, MATCH, WRAP), MATCH, WRAP);
        LakiView.padding(content, 20, 20, 20, 40);

        // Add Shortcut Form
        LakiLayout.add(content, LakiText.sectionTitle(this, "Add New Shortcut"), MATCH, WRAP);

        etShortcutKey = LakiEditText.normal(this, "Shortcut (e.g. brb)");
        LakiLayout.add(content, etShortcutKey, MATCH, Method.dpToPx(this, 50));
        LakiParams.margin(etShortcutKey, 0, 8, 0, 12);

        etShortcutExpansion = LakiEditText.normal(this, "Expansion (e.g. Be right back!)");
        LakiLayout.add(content, etShortcutExpansion, MATCH, Method.dpToPx(this, 50));
        LakiParams.margin(etShortcutExpansion, 0, 0, 0, 16);

        Button btnAdd = LakiButton.primary(this, "SAVE SHORTCUT");
        LakiLayout.add(content, btnAdd, MATCH, WRAP);
        LakiParams.margin(btnAdd, 0, 0, 0, 30);

        // Existing Shortcuts List Header
        LakiLayout.add(content, LakiText.sectionTitle(this, "Configured Shortcuts"), MATCH, WRAP);
        listContainer = LakiLayout.add(content, LakiLayout.vertical(this, MATCH, WRAP), MATCH, WRAP);
        LakiParams.margin(listContainer, 0, 10, 0, 0);

        setContentView(root);

        btnAdd.setOnClickListener(v -> saveShortcut());
        loadShortcuts();
    }

    private void saveShortcut() {
        String key = etShortcutKey.getText() != null ? etShortcutKey.getText().toString().trim() : "";
        String exp = etShortcutExpansion.getText() != null ? etShortcutExpansion.getText().toString().trim() : "";

        if (key.isEmpty() || exp.isEmpty()) {
            LakiToast.showError(this, "Please enter both shortcut key and expansion.");
            return;
        }

        UserDictionaryDatabase.getInstance(this).addShortcut(key, exp);
        LakiToast.showSuccess(this, "Shortcut saved successfully!");
        etShortcutKey.setText("");
        etShortcutExpansion.setText("");
        loadShortcuts();
    }

    private void loadShortcuts() {
        listContainer.removeAllViews();
        Map<String, String> userShortcuts = UserDictionaryDatabase.getInstance(this).getAllShortcuts();

        if (userShortcuts.isEmpty()) {
            TextView tvEmpty = LakiText.body(this, "No custom shortcuts added yet.", 0x88FFFFFF);
            listContainer.addView(tvEmpty);
            return;
        }

        for (Map.Entry<String, String> entry : userShortcuts.entrySet()) {
            String key = entry.getKey();
            String exp = entry.getValue();

            LinearLayout row = LakiLayout.horizontal(this, MATCH, WRAP);
            row.setGravity(Gravity.CENTER_VERTICAL);
            LakiView.padding(row, 12, 12, 12, 12);
            row.setBackgroundColor(Color.parseColor("#1A1A22"));
            LakiParams.margin(row, 0, 0, 0, 8);

            LinearLayout textCol = LakiLayout.vertical(this, 0, WRAP);
            textCol.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP, 1.0f));

            TextView tvKey = LakiText.body(this, key + " ➔ " + exp, Color.WHITE);
            tvKey.setTextSize(14f);
            textCol.addView(tvKey);

            row.addView(textCol);

            Button btnDelete = LakiButton.secondary(this, "DELETE");
            btnDelete.setTextSize(11f);
            LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(Method.dpToPx(this, 80), Method.dpToPx(this, 36));
            btnDelete.setLayoutParams(btnParams);
            row.addView(btnDelete);

            btnDelete.setOnClickListener(v -> {
                UserDictionaryDatabase.getInstance(this).removeShortcut(key);
                LakiToast.showInfo(this, "Removed shortcut: " + key);
                loadShortcuts();
            });

            listContainer.addView(row);
        }
    }
}
