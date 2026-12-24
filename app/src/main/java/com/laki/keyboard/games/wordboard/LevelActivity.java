package com.laki.keyboard.games.wordboard;

import android.os.Bundle;

import com.laki.keyboard.models.SettingsItem;
import com.laki.keyboard.ui.activity.BaseSettingsActivity;
import com.laki.keyboard.utils.helpers.Navigator;
import com.laki.keyboard.utils.ui.icon.IconType;

public class LevelActivity extends BaseSettingsActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    protected void setupLakiUI() {
        setLakiContentView(listView, getHeaderTitle(), "Choose your challenge", true, null, null);
    }

    @Override
    protected String getHeaderTitle() {
        return "Select Level";
    }

    @Override
    protected void prepareData() {
        items.add(SettingsItem.header("Classic Mode"));
        items.add(new SettingsItem("Easy", "Easy", "Classic Word Search", IconType.STAR));
        
        items.add(SettingsItem.header("Challenge Mode"));
        items.add(new SettingsItem("Medium", "Medium", "30s Countdown • Infinite boards", IconType.STAR2));
        items.add(new SettingsItem("Hard", "Hard", "30s • No mistakes • Infinite", IconType.HARDSTAR));
    }

    @Override
    protected void handleAction(String action) {
        if (action == null) return;
        Bundle extras = new Bundle();
        extras.putString("difficulty", action);
        extras.putBoolean("resume", false);
        Navigator.launch(this, WordBoardActivity.class, extras, true);
    }
}
