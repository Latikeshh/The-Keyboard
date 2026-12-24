package com.laki.keyboard.ui.activity;

import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.laki.keyboard.models.HelpItem;
import com.laki.keyboard.ui.components.LakiLayout;
import com.laki.keyboard.utils.adapters.HelpAdapter;
import com.laki.keyboard.utils.ui.icon.IconType;

import java.util.ArrayList;
import java.util.List;

public class HelpActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. Create Content View (RecyclerView) programmatically
        RecyclerView rvHelp = new RecyclerView(this);
        rvHelp.setLayoutParams(new LinearLayout.LayoutParams(LakiLayout.MATCH, LakiLayout.MATCH));
        rvHelp.setClipToPadding(false);
        rvHelp.setPadding(0, 0, 0, 40); // Standard DP conversion handled by LayoutParams if needed

        // 2. Setup Toolbar & Layout using our new BaseActivity method
        setLakiContentView(rvHelp, "Help & Features", "Explore smart AI capabilities");

        // 3. Initialize Data
        setupRecyclerView(rvHelp);
    }

    private void setupRecyclerView(RecyclerView rvHelp) {
        List<HelpItem> helpItems = new ArrayList<>();
        
        helpItems.add(new HelpItem(
                "Smart Predictions",
                "The keyboard guesses the next word you want to type to help you chat faster.",
                IconType.HINT,
                "Try typing: 'How are' and see 'you' pop up."
        ));

        helpItems.add(new HelpItem(
                "Auto Correct",
                "If you make a small typing mistake, the app fixes it for you automatically.",
                IconType.KEYBOARD,
                "Type 'helol' and it becomes 'hello' instantly."
        ));

        helpItems.add(new HelpItem(
                "Built-in Calculator",
                "Do math right inside your keyboard without opening another app.",
                IconType.SYMBOL,
                "Type '50+50=' and see '100' appear."
        ));

        helpItems.add(new HelpItem(
                "Adaptive App Color",
                "When this is on, the keyboard highlights specific keys based on the app you are using.",
                IconType.BRUSH,
                "In WhatsApp, the 'W' key glows green like the WhatsApp icon."
        ));

        helpItems.add(new HelpItem(
                "Easy Converter",
                "Change units like weight or length easily as you type.",
                IconType.TRANSLATE,
                "Type '1kg to g' and see '1000g' appear."
        ));

        helpItems.add(new HelpItem(
                "Colorful Themes",
                "Make your keyboard look beautiful with many different colors and designs.",
                IconType.PALETTE,
                "Go to Customization > Themes to pick your favorite look."
        ));

        helpItems.add(new HelpItem(
                "Smart Clipboard",
                "It remembers the things you copied recently so you can paste them easily.",
                IconType.CLIPBOARD,
                "Tap the clipboard icon to see your copied text history."
        ));

        HelpAdapter adapter = new HelpAdapter(helpItems);
        rvHelp.setLayoutManager(new LinearLayoutManager(this));
        rvHelp.setAdapter(adapter);
    }
}
