package com.laki.keyboard.ui.activity;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import com.laki.keyboard.models.SettingsItem;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.ui.icon.IconType;

public class SettingsActivity extends BaseSettingsActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    protected String getHeaderTitle() {
        return "App Settings";
    }

    @Override
    protected void prepareData() {
        items.add(new SettingsItem("GitHub Extended Dictionary", "toggle_github_dict", "394k SQLite dictionary dataset", IconType.LANGUAGE, true, Method.isGitHubDictionaryEnabled()));
        items.add(new SettingsItem("App-Specific Theme", "toggle_app_theme", Method.isAppThemeEnabled(), IconType.EDITOR));
        items.add(new SettingsItem("Game Settings", "game_settings", "Word Board & Amazing Brick", IconType.HELP));
    }

    @Override
    protected void handleAction(String action) {
        if ("game_settings".equals(action)) {
            // Placeholder for game settings
        } else if ("about".equals(action)) {
            // Placeholder for about action
        }
    }

    @Override
    public void onSettingChanged(SettingsItem item, boolean isChecked) {
        if ("toggle_github_dict".equals(item.action)) {
            com.laki.keyboard.managers.OverallShared.getInstance(this).putBoolean("use_github_dictionary", isChecked);
        } else if ("toggle_app_theme".equals(item.action)) {
            getSharedPreferences("app_settings", MODE_PRIVATE).edit().putBoolean("app_theme_enabled", isChecked).apply();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Clear app theme preference and set to null/system default
        SharedPreferences prefs = getSharedPreferences("app_settings", Context.MODE_PRIVATE);
        prefs.edit().remove("app_theme").apply();

        refreshData();
    }
}
