package com.laki.keyboard.ui.activity;

import static com.laki.keyboard.ui.components.LakiLayout.MATCH;
import static com.laki.keyboard.ui.components.LakiLayout.WRAP;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.cardview.widget.CardView;

import com.laki.keyboard.managers.AppThemeManager;
import com.laki.keyboard.ui.components.LakiLayout;
import com.laki.keyboard.ui.components.LakiParams;
import com.laki.keyboard.ui.components.LakiText;
import com.laki.keyboard.ui.components.LakiToolbar;
import com.laki.keyboard.ui.components.LakiView;
import com.laki.keyboard.ui.views.RootLayoutKeyboard;
import com.laki.keyboard.utils.Method;

public class KeyboardHeightActivity extends BaseActivity {

    private RootLayoutKeyboard keyboardPreview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Root Container
        LinearLayout main = LakiLayout.vertical(this, MATCH, MATCH);
        main.setBackgroundColor(0xFF08080A);
        setContentView(main);

        // 1. Toolbar (Added directly to root for correct placement)
        LakiLayout.add(main, LakiToolbar.create(this, "KEYBOARD HEIGHT", "Resize your workspace", true, null, null), MATCH, WRAP);

        // 2. Info Section (Flexible height to push keyboard down)
        LinearLayout infoSection = LakiLayout.add(main, LakiLayout.vertical(this, MATCH, 0), MATCH, 0);
        LakiParams.weight(infoSection, 1.0f);
        LakiView.padding(infoSection, 20, 24, 20, 0);

        // Info Card
        CardView infoCard = LakiLayout.add(infoSection, LakiLayout.card(this, MATCH, WRAP), MATCH, WRAP);
        infoCard.setCardBackgroundColor(0xFF121214);
        infoCard.setRadius(Method.dpToPx(this, 24));

        LinearLayout cardContent = LakiLayout.add(infoCard, LakiLayout.vertical(this, MATCH, WRAP), MATCH, WRAP);
        LakiView.padding(cardContent, 24);

        LakiLayout.add(cardContent, LakiText.status(this, "RESIZE GUIDANCE", 0xFF4285F4), MATCH, WRAP);

        TextView description = LakiLayout.add(cardContent, LakiText.subtitle(this, "Drag the blue handle on the top edge of the keyboard to adjust its height. A taller keyboard provides larger keys for better accuracy, while a shorter one saves screen space."), MATCH, WRAP);
        LakiParams.margin(description, 0, 12, 0, 0);

        // 3. Bottom Section: Keyboard Preview
        keyboardPreview = new RootLayoutKeyboard(this);
        keyboardPreview.applyAppTheme(new AppThemeManager(this).getThemeForApp("com.laki.keyboard"));
        LakiLayout.add(main, keyboardPreview, MATCH, WRAP);

        // Activate Resize Mode
        keyboardPreview.post(() -> keyboardPreview.toggleResizeMode());
    }
}