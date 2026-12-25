package com.laki.keyboard.ui.components;

import static com.laki.keyboard.ui.components.LakiLayout.MATCH;
import static com.laki.keyboard.ui.components.LakiLayout.WRAP;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.laki.keyboard.ai.engine.AIEngine;
import com.laki.keyboard.ai.loaders.GitHubDictionaryDownloader;
import com.laki.keyboard.ai.loaders.SQLiteDictionaryHelper;
import com.laki.keyboard.managers.UserDictionaryDatabase;
import com.laki.keyboard.utils.Method;

import java.io.File;
import java.util.Locale;
import java.util.Map;

public class DictionaryStatsViewBuilder {

    public static View buildCardView(Context context, Runnable onRefreshNeeded) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);

        // Card Container Background (Glass border + Dark Card fill)
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF161622);
        bg.setCornerRadius(Method.dpToPx(context, 16));
        bg.setStroke(Method.dpToPx(context, 1), 0x2EFFFFFF);
        card.setBackground(bg);
        LakiView.padding(card, 16, 16, 16, 16);

        SQLiteDictionaryHelper helper = SQLiteDictionaryHelper.getInstance(context);
        File dbFile = helper.getDbFile();
        long totalWords = helper.getTotalWordCount();
        Map<String, Integer> langMap = helper.getLanguageBreakdown();
        double dbSizeMb = (dbFile != null && dbFile.exists()) ? dbFile.length() / (1024.0 * 1024.0) : 0.0;
        int learnedCount = UserDictionaryDatabase.getInstance(context).getLearnedWords().size();
        boolean isAiReady = AIEngine.getInstance().isReady();

        // 1. Header Row (Title + Status Badge)
        LinearLayout headerRow = LakiLayout.horizontal(context, MATCH, WRAP);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView tvTitle = LakiText.create(context, "GitHub Dictionary", Color.WHITE, 16, true);
        LakiLayout.add(headerRow, tvTitle, 0, WRAP);
        ((LinearLayout.LayoutParams) tvTitle.getLayoutParams()).weight = 1.0f;

        TextView tvBadge = LakiText.create(context, " ONLINE & ACTIVE ", 0xFF4CAF50, 10, true);
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor(0x224CAF50);
        badgeBg.setCornerRadius(Method.dpToPx(context, 10));
        badgeBg.setStroke(Method.dpToPx(context, 1), 0x444CAF50);
        tvBadge.setBackground(badgeBg);
        LakiView.padding(tvBadge, 8, 3, 8, 3);
        headerRow.addView(tvBadge);

        card.addView(headerRow);

        // 2. Metrics Box (Side-by-Side Stat Cards)
        LinearLayout gridRow = LakiLayout.horizontal(context, MATCH, WRAP);
        LakiParams.margin(gridRow, 0, 12, 0, 12);

        // Box 1: Total Words
        LinearLayout box1 = createStatBox(context, String.format(Locale.US, "%,d", totalWords), "TOTAL WORDS", 0xFF00E5FF);
        LakiLayout.add(gridRow, box1, 0, WRAP);
        ((LinearLayout.LayoutParams) box1.getLayoutParams()).weight = 1.0f;
        LakiParams.margin(box1, 0, 0, 5, 0);

        // Box 2: File Size
        LinearLayout box2 = createStatBox(context, String.format(Locale.US, "%.2f MB", dbSizeMb), "DATABASE SIZE", 0xFF76FF03);
        LakiLayout.add(gridRow, box2, 0, WRAP);
        ((LinearLayout.LayoutParams) box2.getLayoutParams()).weight = 1.0f;
        LakiParams.margin(box2, 5, 0, 0, 0);

        card.addView(gridRow);

        // 3. Info List Rows
        card.addView(createDetailRow(context, "📁 Local File", dbFile != null && dbFile.exists() ? dbFile.getName() : "Missing"));

        StringBuilder langStr = new StringBuilder();
        for (Map.Entry<String, Integer> e : langMap.entrySet()) {
            if (langStr.length() > 0) langStr.append("  •  ");
            langStr.append(e.getKey().toUpperCase(Locale.US)).append(": ").append(String.format(Locale.US, "%,d", e.getValue()));
        }
        card.addView(createDetailRow(context, "🗣️ Languages", langStr.length() > 0 ? langStr.toString() : "English / Hinglish"));
        card.addView(createDetailRow(context, "🧠 AI Engine RAM", isAiReady ? "Active (SymSpell In-Memory)" : "Initializing..."));
        card.addView(createDetailRow(context, "✍️ User Database", learnedCount + " learned entries"));

        // 4. Action Buttons (Sleek Compact Pill Buttons)
        LinearLayout btnRow = LakiLayout.horizontal(context, MATCH, WRAP);
        LakiParams.margin(btnRow, 0, 14, 0, 0);

        int btnHeight = Method.dpToPx(context, 42);
        int cornerRadius = Method.dpToPx(context, 12);

        // Primary Sync Button
        Button btnSync = new Button(context);
        btnSync.setText("⚡ Force Sync");
        btnSync.setTextSize(12);
        btnSync.setTextColor(Color.WHITE);
        btnSync.setAllCaps(false);
        btnSync.setMinHeight(0);
        btnSync.setMinimumHeight(0);
        btnSync.setPadding(0, 0, 0, 0);
        btnSync.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));

        GradientDrawable syncNorm = new GradientDrawable();
        syncNorm.setColor(0xFF2979FF);
        syncNorm.setCornerRadius(cornerRadius);
        GradientDrawable syncPress = new GradientDrawable();
        syncPress.setColor(0xFF1565C0);
        syncPress.setCornerRadius(cornerRadius);
        StateListDrawable syncStates = new StateListDrawable();
        syncStates.addState(new int[]{android.R.attr.state_pressed}, syncPress);
        syncStates.addState(new int[]{}, syncNorm);
        btnSync.setBackground(syncStates);

        LinearLayout.LayoutParams syncParams = new LinearLayout.LayoutParams(0, btnHeight, 1.0f);
        syncParams.setMargins(0, 0, Method.dpToPx(context, 5), 0);
        btnRow.addView(btnSync, syncParams);

        btnSync.setOnClickListener(v -> {
            LakiToast.showInfo(context, "Checking GitHub for updates...");
            GitHubDictionaryDownloader.getInstance().syncManifestAndCoreAsync(context.getApplicationContext());
        });

        // Secondary Refresh Button
        Button btnRefresh = new Button(context);
        btnRefresh.setText("🔄 Refresh");
        btnRefresh.setTextSize(12);
        btnRefresh.setTextColor(0xD9FFFFFF);
        btnRefresh.setAllCaps(false);
        btnRefresh.setMinHeight(0);
        btnRefresh.setMinimumHeight(0);
        btnRefresh.setPadding(0, 0, 0, 0);
        btnRefresh.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));

        GradientDrawable refNorm = new GradientDrawable();
        refNorm.setColor(0x1EFFFFFF);
        refNorm.setCornerRadius(cornerRadius);
        refNorm.setStroke(Method.dpToPx(context, 1), 0x33FFFFFF);
        GradientDrawable refPress = new GradientDrawable();
        refPress.setColor(0x33FFFFFF);
        refPress.setCornerRadius(cornerRadius);
        refPress.setStroke(Method.dpToPx(context, 1), 0x4DFFFFFF);
        StateListDrawable refStates = new StateListDrawable();
        refStates.addState(new int[]{android.R.attr.state_pressed}, refPress);
        refStates.addState(new int[]{}, refNorm);
        btnRefresh.setBackground(refStates);

        LinearLayout.LayoutParams refParams = new LinearLayout.LayoutParams(0, btnHeight, 1.0f);
        refParams.setMargins(Method.dpToPx(context, 5), 0, 0, 0);
        btnRow.addView(btnRefresh, refParams);

        btnRefresh.setOnClickListener(v -> {
            if (onRefreshNeeded != null) onRefreshNeeded.run();
            LakiToast.showSuccess(context, "Refreshed!");
        });

        card.addView(btnRow);

        return card;
    }

    private static LinearLayout createStatBox(Context context, String val, String label, int valColor) {
        LinearLayout box = LakiLayout.vertical(context, MATCH, WRAP);
        box.setGravity(Gravity.CENTER);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0x12FFFFFF);
        bg.setCornerRadius(Method.dpToPx(context, 10));
        bg.setStroke(Method.dpToPx(context, 1), 0x1EFFFFFF);
        box.setBackground(bg);
        LakiView.padding(box, 8, 10, 8, 10);

        TextView tvVal = LakiText.create(context, val, valColor, 17, true);
        tvVal.setGravity(Gravity.CENTER);
        box.addView(tvVal);

        TextView tvLabel = LakiText.create(context, label, 0x80FFFFFF, 9, true);
        tvLabel.setGravity(Gravity.CENTER);
        LakiParams.margin(tvLabel, 0, 3, 0, 0);
        box.addView(tvLabel);

        return box;
    }

    private static LinearLayout createDetailRow(Context context, String label, String value) {
        LinearLayout row = LakiLayout.horizontal(context, MATCH, WRAP);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LakiView.padding(row, 0, 5, 0, 5);

        TextView tvLabel = LakiText.create(context, label, 0x99FFFFFF, 12, true);
        LakiLayout.add(row, tvLabel, 0, WRAP);
        ((LinearLayout.LayoutParams) tvLabel.getLayoutParams()).weight = 0.40f;

        TextView tvValue = LakiText.create(context, value, Color.WHITE, 12, false);
        tvValue.setGravity(Gravity.END);
        LakiLayout.add(row, tvValue, 0, WRAP);
        ((LinearLayout.LayoutParams) tvValue.getLayoutParams()).weight = 0.60f;

        return row;
    }
}
