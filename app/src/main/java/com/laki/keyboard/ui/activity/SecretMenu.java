package com.laki.keyboard.ui.activity;

import static com.laki.keyboard.ui.components.LakiLayout.MATCH;
import static com.laki.keyboard.ui.components.LakiLayout.WRAP;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;

import com.laki.keyboard.BuilddConfig;
import com.laki.keyboard.models.SettingsItem;
import com.laki.keyboard.ui.components.DictionaryStatsViewBuilder;
import com.laki.keyboard.ui.components.LakiDialog;
import com.laki.keyboard.ui.components.LakiEditText;
import com.laki.keyboard.ui.components.LakiLayout;
import com.laki.keyboard.ui.components.LakiParams;
import com.laki.keyboard.ui.components.LakiView;
import com.laki.keyboard.ui.components.WhatsNewDialog;
import com.laki.keyboard.ui.views.BubbleView;
import com.laki.keyboard.utils.helpers.Navigator;
import com.laki.keyboard.utils.ui.icon.IconType;

public class SecretMenu extends BaseSettingsActivity {
    private boolean isFirstResume = true;
    private final String buildType = BuilddConfig.DEBUG ? "DEBUG VERSION" : "RELEASED VERSION";

    @Override
    protected void setupLakiUI() {
        if (listView != null) {
            LinearLayout headerContainer = LakiLayout.vertical(this, MATCH, WRAP);
            LakiView.padding(headerContainer, 0, 8, 0, 12);
            headerContainer.addView(DictionaryStatsViewBuilder.buildCardView(this, this::refreshData));
            listView.addHeaderView(headerContainer);
        }
        super.setupLakiUI();
    }

    @Override
    protected String getHeaderTitle() {
        return "Secret Menu";
    }

    @Override
    protected String getHeaderSubtitle() {
        return "Developer Settings & Component Tools";
    }

    @Override
    protected void prepareData() {
        items.add(SettingsItem.header("Component Tools"));
        items.add(new SettingsItem("Test BubbleView Text", "test_bubble", "Live preview bubble rendering & typography", IconType.PALETTE));
        items.add(new SettingsItem("Test What's New Dialog", "test_whats_new", "Preview release notes and version features", IconType.MAGIC));
    }

    @Override
    protected void handleAction(String action) {
        if (action == null) return;
        switch (action) {
            case "test_bubble":
                showBubbleTestDialog();
                break;
            case "test_whats_new":
                WhatsNewDialog.show(this);
                break;
        }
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
