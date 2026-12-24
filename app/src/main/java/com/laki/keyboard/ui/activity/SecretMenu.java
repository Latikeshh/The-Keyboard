package com.laki.keyboard.ui.activity;

import static com.laki.keyboard.ui.components.LakiLayout.MATCH;
import static com.laki.keyboard.ui.components.LakiLayout.WRAP;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.laki.keyboard.BuilddConfig;
import com.laki.keyboard.ai.dictionaries.DictionaryStats;
import com.laki.keyboard.ui.components.LakiButton;
import com.laki.keyboard.ui.components.LakiDialog;
import com.laki.keyboard.ui.components.LakiEditText;
import com.laki.keyboard.ui.components.LakiLayout;
import com.laki.keyboard.ui.components.LakiParams;
import com.laki.keyboard.ui.components.LakiText;
import com.laki.keyboard.ui.components.LakiView;
import com.laki.keyboard.ui.components.WhatsNewDialog;
import com.laki.keyboard.ui.views.BubbleView;
import com.laki.keyboard.utils.helpers.Navigator;

public class SecretMenu extends BaseActivity {
    String buildType = BuilddConfig.DEBUG ? "DEBUG VERSION" : "RELEASED VERSION";

    private boolean isFirstResume = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Universal LakiLayout structure to minimize LOC
        ScrollView scroll = LakiLayout.scroll(this, MATCH, MATCH);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);

        LinearLayout root = LakiLayout.add(scroll, LakiLayout.vertical(this, MATCH, WRAP), MATCH, WRAP);
        root.setBackgroundColor(Color.parseColor("#121212"));
        LakiView.padding(root, 16, 40, 16, 40);

        // Header Section
        LakiLayout.add(root, LakiText.header(this, "Secret Menu", Color.RED, true), MATCH, WRAP)
                .setGravity(Gravity.CENTER);

        LakiView.padding(LakiLayout.add(root, LakiText.centerBody(this, "Welcome to the hidden settings.\nManage your custom dictionary & components."), MATCH, WRAP), 0, 20, 0, 40);

        // Word Stats Section
        long totalWordsCount = DictionaryStats.getTotalWordsCount();
        TextView tvWordCount = LakiLayout.add(root, LakiText.status(this, "Total Built-in Words: " + totalWordsCount, Color.CYAN), MATCH, WRAP);
        tvWordCount.setGravity(Gravity.CENTER);
        LakiView.padding(tvWordCount, 0, 10, 0, 20);

        // Component Testing Section
        LakiView.padding(LakiLayout.add(root, LakiText.header(this, "Component Tools"), MATCH, WRAP), 0, 30, 0, 10);

        Button btnBubble = LakiLayout.add(root, LakiButton.secondary(this, "Test BubbleView Text"), MATCH, WRAP);
        btnBubble.setOnClickListener(v -> showBubbleTestDialog());

        Button btnTest = LakiLayout.add(root, LakiButton.secondary(this, "Test What's New Dialog"), MATCH, WRAP);
        LakiParams.margin(btnTest, 0, 10, 0, 0);
        btnTest.setOnClickListener(v -> WhatsNewDialog.show(this));

        setContentView(scroll);
        setupBackButton();
    }

    private void showBubbleTestDialog() {
        LinearLayout content = LakiLayout.vertical(this, MATCH, WRAP);
        LakiView.padding(content, 16);

        EditText et = LakiLayout.add(content, LakiEditText.normal(this, "Type here..."), MATCH, WRAP);
        
        BubbleView bubble = LakiLayout.add(content, new BubbleView(this), MATCH, 80);
        LakiParams.margin(bubble, 0, 20, 0, 0);
        bubble.setPreviewText("LAKI");

        et.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                bubble.setPreviewText(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        new LakiDialog(this)
                .setTitle("BubbleView Preview")
                .setCustomView(content)
                .setPositiveButton("Close", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!isFirstResume) {
            Navigator.launch(this, CustomizationActivity.class);
            finish();
        }
        isFirstResume = false;
    }
}
