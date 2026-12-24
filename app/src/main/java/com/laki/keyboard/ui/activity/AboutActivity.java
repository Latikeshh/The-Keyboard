package com.laki.keyboard.ui.activity;

import static com.laki.keyboard.ui.components.LakiLayout.MATCH;
import static com.laki.keyboard.ui.components.LakiLayout.WRAP;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import com.laki.keyboard.ui.components.LakiIcon;
import com.laki.keyboard.ui.components.LakiLayout;
import com.laki.keyboard.ui.components.LakiParams;
import com.laki.keyboard.ui.components.LakiText;
import com.laki.keyboard.ui.components.LakiToolbar;
import com.laki.keyboard.ui.components.LakiView;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.ui.icon.IconType;

public class AboutActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = LakiLayout.vertical(this, MATCH, MATCH);
        root.setBackgroundColor(Color.BLACK);

        // Toolbar
        root.addView(LakiToolbar.create(this, "About", "Handcrafted with pride", true, null, null));

        ScrollView scroll = LakiLayout.add(root, LakiLayout.scroll(this, MATCH, 0), MATCH, 0);
        LakiParams.weight(scroll, 1.0f);
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout content = LakiLayout.vertical(this, MATCH, WRAP);
        LakiView.padding(content, 20);
        scroll.addView(content);

        // 1. Profile Hero Section
        LinearLayout profileHero = LakiLayout.add(content, LakiLayout.vertical(this, MATCH, WRAP), MATCH, WRAP);
        LakiView.gravity(profileHero, Gravity.CENTER_HORIZONTAL);
        LakiView.padding(profileHero, 0, 24, 0, 32);

        // Profile Icon with Circle Background (using LakiIcon's built-in box)
        LakiLayout.add(profileHero, LakiIcon.premium(this, IconType.PERSON, 100, Color.WHITE, 0xFF1C1C1E, 50), 100, 100);

        LakiView.padding(LakiLayout.add(profileHero, LakiText.header(this, "Latikesh"), WRAP, WRAP), 0, 16, 0, 2);
        LakiLayout.add(profileHero, LakiText.subtitle(this, "Lead Developer"), WRAP, WRAP);
        
        // Version Badge
        LinearLayout badge = LakiLayout.add(profileHero, LakiLayout.horizontal(this, WRAP, WRAP), WRAP, WRAP);
        LakiParams.margin(badge, 0, 12, 0, 0);
        LakiView.padding(badge, 12, 4, 12, 4);
        Method.applyRoundedBg(badge, 0x1AFFFFFF, 8);
        LakiLayout.add(badge, LakiText.status(this, "v1.0.0", Color.WHITE), WRAP, WRAP);

        // 2. Vision Card
        addSectionHeader(content, "The Vision");
        LinearLayout visionCard = LakiLayout.add(content, LakiLayout.vertical(this, MATCH, WRAP), MATCH, WRAP);
        Method.applyRoundedBg(visionCard, 0xFF1C1C1E, 20);
        LakiView.padding(visionCard, 20);
        LakiLayout.add(visionCard, LakiText.body(this, "The Keyboard is built to keep your data completely offline and secure, offering unparalleled speed and customization without compromising on privacy."), MATCH, WRAP);

        // 3. Features Section
        addSectionHeader(content, "Project Highlights");
        addFeature(content, "Privacy First", "Your data never leaves your device.", IconType.SECURITY, 0);
        addFeature(content, "Fluid UI", "A modern interface designed for speed.", IconType.PALETTE, 1);
        addFeature(content, "Smart Engine", "Next-gen prediction and autocorrect.", IconType.MAGIC, 2);

        // 4. Contact Section
        addSectionHeader(content, "Get Support");
        addContactTile(content, "Email Support", "latikesh29@gmail.com", IconType.HELP, 3, v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:latikesh29@gmail.com"));
            startActivity(intent);
        });
        addContactTile(content, "GitHub", "github.com/latikeshh", IconType.LANGUAGE, 4, v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/latikeshh"));
            startActivity(intent);
        });

        // Footer
        LinearLayout footer = LakiLayout.add(content, LakiLayout.vertical(this, MATCH, WRAP), MATCH, WRAP);
        LakiView.padding(footer, 0, 60, 0, 40);
        LakiView.gravity(footer, Gravity.CENTER_HORIZONTAL);
        LakiLayout.add(footer, LakiText.status(this, "The Keyboard • Since March 2025", 0x4DFFFFFF), WRAP, WRAP);
        LakiLayout.add(footer, LakiText.status(this, "Handcrafted with ❤️", 0x4DFFFFFF), WRAP, WRAP);

        setContentView(root);
    }

    private void addSectionHeader(LinearLayout parent, String title) {
        LakiView.padding(LakiLayout.add(parent, LakiText.sectionTitle(parent.getContext(), title), MATCH, WRAP), 4, 32, 0, 12);
    }

    private void addFeature(LinearLayout parent, String title, String desc, IconType icon, int position) {
        LinearLayout row = LakiLayout.add(parent, LakiLayout.horizontal(parent.getContext(), MATCH, WRAP), MATCH, WRAP);
        LakiView.padding(row, 8,12,8,12);
        LakiView.gravity(row, Gravity.CENTER_VERTICAL);

        // Colorful Icon
        LakiLayout.add(row, LakiIcon.colorful(parent.getContext(), icon, position), 48, 48);
        
        LinearLayout text = LakiLayout.add(row, LakiLayout.vertical(parent.getContext(), 0, WRAP), 0, WRAP);
        LakiParams.weight(text, 1.0f);
        LakiParams.margin(text, 16, 0, 0, 0);

        LakiLayout.add(text, LakiText.header(parent.getContext(), title), MATCH, WRAP);
        LakiLayout.add(text, LakiText.subtitle(parent.getContext(), desc), MATCH, WRAP);
    }

    private void addContactTile(LinearLayout parent, String title, String value, IconType icon, int position, View.OnClickListener listener) {
        LinearLayout card = LakiLayout.add(parent, LakiLayout.horizontal(parent.getContext(), MATCH, WRAP), MATCH, WRAP);
        Method.applyRoundedBg(card, 0xFF1C1C1E, 20);
        LakiView.padding(card, 16);
        LakiParams.margin(card, 0, 6, 0, 6);
        LakiView.gravity(card, Gravity.CENTER_VERTICAL);
        card.setOnClickListener(listener);

        // Colorful Icon
        LakiLayout.add(card, LakiIcon.colorful(parent.getContext(), icon, position), 44, 44);
        
        LinearLayout text = LakiLayout.add(card, LakiLayout.vertical(parent.getContext(), 0, WRAP), 0, WRAP);
        LakiParams.weight(text, 1.0f);
        LakiParams.margin(text, 16, 0, 16, 0);

        LakiLayout.add(text, LakiText.header(parent.getContext(), title), MATCH, WRAP);
        LakiLayout.add(text, LakiText.subtitle(parent.getContext(), value), MATCH, WRAP);

        // Right arrow (Chevron)
        LakiLayout.add(card, LakiIcon.custom(parent.getContext(), IconType.RIGHT, 20, 0x4DFFFFFF), 20, 20);
    }
}
