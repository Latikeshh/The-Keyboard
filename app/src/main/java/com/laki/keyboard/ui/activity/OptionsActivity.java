package com.laki.keyboard.ui.activity;

import android.content.SharedPreferences;
import android.os.Bundle;

import com.laki.keyboard.managers.OverallShared;
import com.laki.keyboard.managers.RgbEffectManager;
import com.laki.keyboard.models.SettingsItem;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.Variables;
import com.laki.keyboard.utils.helpers.Navigator;
import com.laki.keyboard.utils.ui.icon.IconType;

public class OptionsActivity extends BaseSettingsActivity {

    public static final String EXTRA_TYPE = "extra_type";
    public static final String TYPE_SETTINGS = "settings";
    public static final String TYPE_FONTS = "fonts";
    public static final String TYPE_TOOLS = "tools";
    public static final String TYPE_GENERAL = "general";
    public static final String TYPE_EFFECTS = "effects";
    
    private SharedPreferences high;
    private String currentType = TYPE_SETTINGS;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        high = getSharedPreferences("high", MODE_PRIVATE);
        if (getIntent() != null) {
            currentType = getIntent().getStringExtra(EXTRA_TYPE);
            if (currentType == null) currentType = TYPE_SETTINGS;
        }
        super.onCreate(savedInstanceState);
    }

    @Override
    protected String getHeaderTitle() {
        switch (currentType) {
            case TYPE_FONTS: return "Text & Fonts";
            case TYPE_TOOLS: return "Personal Tools";
            case TYPE_GENERAL: return "General Settings";
            case TYPE_EFFECTS: return "Keyboard Effects";
            default: return "Keyboard Settings";
        }
    }

    @Override
    protected void prepareData() {
        boolean customHighOn = high.getBoolean("custom_highlight_enabled", false);
        String sText = high.getString("s_text", "SpaceBar");
        boolean appThemeOn = high.getBoolean("app_theme_enabled", false);
        boolean calcEnabled = high.getBoolean("calculator_enabled", false);
        boolean autoCorrectOn = high.getBoolean("auto_correct_enabled", true);
        boolean rgbEnabled = high.getBoolean("rgb_glow_enabled", false);

        OverallShared shared = OverallShared.getInstance(this);
        boolean liquidGlassEnabled = "liquid_glass".equalsIgnoreCase(shared.getString("kcolor", "")) || "#glass".equalsIgnoreCase(shared.getString("bgclr", ""));

        if (currentType.equals(TYPE_FONTS) || currentType.equals(TYPE_SETTINGS)) {
            items.add(SettingsItem.header("Custom Text"));
            items.add(new SettingsItem("Spacebar Text", "s_text", "Current: " + sText, IconType.ABC));
            
            items.add(SettingsItem.header("Visual Highlights"));
            items.add(new SettingsItem("Highlight Favourite Letter", "toggle_custom_high", customHighOn, IconType.SYMBOL));
            if (customHighOn) {
                String hKeyRaw = high.getString("h_key", " ");
                String hKey = hKeyRaw.trim().isEmpty() ? "None" : hKeyRaw.toUpperCase();
                items.add(new SettingsItem("Pick Favourite Letter", "h_letter", "Current: " + hKey, IconType.SYMBOL));
            }
        }

        if (currentType.equals(TYPE_EFFECTS) || currentType.equals(TYPE_SETTINGS)) {
            items.add(SettingsItem.header("Special Themes & Animations"));
            items.add(new SettingsItem("Liquid Glass Theme", "toggle_liquid_glass", liquidGlassEnabled, IconType.MAGIC));
            items.add(new SettingsItem("RGB Neon Glow", "toggle_rgb_glow", rgbEnabled, IconType.PALETTE));
        }

        if (currentType.equals(TYPE_TOOLS) || currentType.equals(TYPE_SETTINGS)) {
            items.add(SettingsItem.header("Utilities"));
            items.add(new SettingsItem("Smart Calculator", "calculator_tool", "Solve expressions & equations", IconType.OBJECT));
            items.add(new SettingsItem("Text Replacer", "replace_tool", "Automated word swap", IconType.SYMBOL));
        }

        if (currentType.equals(TYPE_GENERAL) || currentType.equals(TYPE_SETTINGS)) {
            boolean githubDictOn = high.getBoolean("use_github_dictionary", true);
            items.add(SettingsItem.header("Typing Behavior"));
            items.add(new SettingsItem("Auto Correct", "toggle_auto_correct", autoCorrectOn, IconType.MAGIC));
            items.add(new SettingsItem("GitHub Extended Dictionary", "toggle_github_dict", githubDictOn, IconType.LANGUAGE));
            items.add(new SettingsItem("Auto Calculator", "toggle_calculator", calcEnabled, IconType.OBJECT));

            items.add(SettingsItem.header("Adaptive Themes"));
            items.add(new SettingsItem("App-Specific Theme", "toggle_app_theme", appThemeOn, IconType.EDITOR));
            if (appThemeOn) {
                items.add(new SettingsItem("Supported Apps Info", "app_theme_info", "View compatible apps", IconType.INFO));
            }
        }
    }

    @Override
    protected void handleAction(String action) {
        if (action == null) return;
        switch (action) {
            case "app_theme_info":
                Navigator.launch(this, AppThemeInfoActivity.class);
                break;
            case "h_letter":
                Navigator.launch(this, HighlightKeyActivity.class);
                break;
            case "s_text":
                Navigator.launch(this, SpacebarTextActivity.class);
                break;
            case "replace_tool":
                Navigator.launch(this, ReplaceActivity.class);
                break;
            case "calculator_tool":
                Navigator.launch(this, CalculatorActivity.class);
                break;
        }
    }

    @Override
    public void onSettingChanged(SettingsItem item, boolean isChecked) {
        String key = null;
        switch (item.action) {
            case "toggle_liquid_glass":
                if (isChecked) {
                    Method.setTheme("#glass", "liquid_glass", "#FFFFFF", false);
                } else {
                    Method.setTheme(Variables.COLOR_DEFAULT_BG, Variables.COLOR_DEFAULT_KEY, Variables.COLOR_DEFAULT_TEXT, true);
                }
                refreshData();
                return;
            case "toggle_app_theme":
                key = "app_theme_enabled";
                break;
            case "toggle_custom_high":
                key = "custom_highlight_enabled";
                break;
            case "toggle_calculator":
                key = "calculator_enabled";
                break;
            case "toggle_auto_correct":
                key = "auto_correct_enabled";
                break;
            case "toggle_github_dict":
                key = "use_github_dictionary";
                break;
            case "toggle_rgb_glow":
                key = "rgb_glow_enabled";
                RgbEffectManager.getInstance().setEnabled(isChecked);
                break;
        }
        if (key != null) {
            high.edit().putBoolean(key, isChecked).apply();
            refreshData();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshData();
    }
}
