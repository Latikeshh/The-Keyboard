package com.laki.keyboard.ui.activity;

import android.os.Bundle;
import android.view.View;

import com.laki.keyboard.models.SettingsItem;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.helpers.Navigator;
import com.laki.keyboard.utils.ui.icon.IconType;

public class CustomizationActivity extends BaseSettingsActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    protected String getHeaderTitle() {
        return "Customizations";
    }

    @Override
    protected void prepareData() {
        items.add(SettingsItem.header("Visuals"));
        items.add(new SettingsItem("Keyboard Playground", "playground", "Test QWERTY, Emojis, Numbers & Themes", IconType.GAMEICON));
        items.add(new SettingsItem("Keyboard Themes", "themes", "Change the look and feel", IconType.NATURE));
        items.add(new SettingsItem("Keyboard Height", "height", Method.getKbdHeight(this) + "px", IconType.RESIZER));
        items.add(new SettingsItem("Keyboard Effects", "effects", "Animations, RGB & Glow", IconType.MAGIC));


        items.add(SettingsItem.header("Advanced Customization"));
        items.add(new SettingsItem("Text & Fonts", "go_settings_fonts", "Fonts, Fav letter & Spacebar", IconType.ABC));
        items.add(new SettingsItem("Personal Tools", "go_settings_tools", "Calculator & Replacer", IconType.SYMBOL));

        items.add(SettingsItem.header("Experience"));
        items.add(new SettingsItem("Typing Dashboard", "dashboard", "Usage statistics & trends", IconType.RECENT));
        items.add(new SettingsItem("General Settings", "go_settings_general", "Auto-correct & App themes", IconType.SETTING));

        items.add(SettingsItem.header("Advanced"));
        items.add(new SettingsItem("Debug Panel", "go_debug", "Troubleshooting & logs", IconType.HELP));
    }

    @Override
    protected IconType getRightIcon() {
        return IconType.INFO;
    }

    @Override
    protected View.OnClickListener getRightIconListener() {
        return v -> Navigator.launch(this, AboutActivity.class);
    }

    @Override
    protected void handleAction(String action) {
        if (action == null) return;
        switch (action) {
            case "about":
                Navigator.launch(this, AboutActivity.class);
                break;
            case "go_settings_fonts":
                Navigator.launchWithExtra(this, OptionsActivity.class, OptionsActivity.EXTRA_TYPE, OptionsActivity.TYPE_FONTS);
                break;
            case "go_settings_tools":
                Navigator.launchWithExtra(this, OptionsActivity.class, OptionsActivity.EXTRA_TYPE, OptionsActivity.TYPE_TOOLS);
                break;
            case "go_settings_general":
                Navigator.launchWithExtra(this, OptionsActivity.class, OptionsActivity.EXTRA_TYPE, OptionsActivity.TYPE_GENERAL);
                break;
            case "playground":
                Navigator.launch(this, TestKeyboardActivity.class);
                break;
            case "themes":
                Navigator.launch(this, ThemeActivity.class);
                break;

            case "dashboard": 
                Navigator.launch(this, DashboardActivity.class); 
                break;
            case "height":
                Navigator.launch(this, KeyboardHeightActivity.class);
                break;
            case "effects":
                Navigator.launchWithExtra(this, OptionsActivity.class, OptionsActivity.EXTRA_TYPE, OptionsActivity.TYPE_EFFECTS);
                break;
            case "go_debug":
                Navigator.launch(this, DebugActivity.class);
                break;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshData();
    }
}
