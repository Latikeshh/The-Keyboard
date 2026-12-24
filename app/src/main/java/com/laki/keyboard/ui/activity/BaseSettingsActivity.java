package com.laki.keyboard.ui.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.ListView;

import com.laki.keyboard.models.SettingsItem;
import com.laki.keyboard.ui.components.LakiLayout;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.adapters.SettingsAdapter;
import com.laki.keyboard.utils.ui.icon.IconType;

import java.util.ArrayList;
import java.util.List;

public abstract class BaseSettingsActivity extends BaseActivity implements SettingsAdapter.OnSettingsListener {

    protected ListView listView;
    protected List<SettingsItem> items = new ArrayList<>();
    protected SettingsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. Create ListView programmatically
        listView = new ListView(this);
        listView.setDivider(null);
        listView.setDividerHeight(LakiLayout.WRAP); // This will be handled by margins in adapter
        listView.setPadding(Method.dpToPx(this, 12), 0, Method.dpToPx(this, 12), Method.dpToPx(this, 24));
        listView.setClipToPadding(false);
        listView.setScrollBarStyle(View.SCROLLBARS_OUTSIDE_OVERLAY);
        listView.setOverScrollMode(View.OVER_SCROLL_NEVER);

        // 2. Setup standard Laki Layout (Toolbar + ListView)
        // Subclasses (like MainActivity) will override the toolbar behavior
        setupLakiUI();

        adapter = new SettingsAdapter(this, items, this);
        listView.setAdapter(adapter);

        refreshData();
    }

    protected void setupLakiUI() {
        setLakiContentView(listView, getHeaderTitle(), getHeaderSubtitle(), getRightIcon(), getRightIconListener());
    }

    protected IconType getRightIcon() { return null; }
    protected View.OnClickListener getRightIconListener() { return null; }

    protected void refreshData() {
        items.clear();
        prepareData();
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    protected abstract String getHeaderTitle();
    protected String getHeaderSubtitle() { return null; }
    
    protected abstract void prepareData();
    protected abstract void handleAction(String action);

    @Override
    public void onSettingChanged(SettingsItem item, boolean isChecked) {
        // To be overridden by subclasses if needed
    }

    @Override
    public void onItemClicked(SettingsItem item) {
        handleAction(item.action);
    }
}
