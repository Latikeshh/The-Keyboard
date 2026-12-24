package com.laki.keyboard.ui.activity;

import android.os.Bundle;

import com.laki.keyboard.games.amazingbrick.activity.AmazingBrickActivity;
import com.laki.keyboard.games.stats.StatsActivity;
import com.laki.keyboard.games.wordboard.LevelActivity;
import com.laki.keyboard.models.SettingsItem;
import com.laki.keyboard.utils.helpers.Navigator;
import com.laki.keyboard.utils.ui.icon.IconType;

public class PlayActivity extends BaseSettingsActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    protected String getHeaderTitle() {
        return "Play Games";
    }

    @Override
    protected void prepareData() {
        items.add(SettingsItem.header("Available Games"));
        items.add(new SettingsItem("Word Board", "wordboard", "Find hidden words", IconType.CROSSWORD));
        items.add(new SettingsItem("Amazing Brick", "amazingbrick", "Jump through the gaps", IconType.GAMEICON));
        
        items.add(SettingsItem.header("Progress"));
        items.add(new SettingsItem("Statistics", "stats", "View game progress", IconType.RECENT));
    }

    @Override
    protected void handleAction(String action) {
        if (action == null) return;
        switch (action) {
            case "wordboard":
                Navigator.launch(this, LevelActivity.class);
                break;
            case "amazingbrick":
                Navigator.launch(this, AmazingBrickActivity.class);
                break;
            case "stats":
                Navigator.launch(this, StatsActivity.class);
                break;
        }
    }
}
