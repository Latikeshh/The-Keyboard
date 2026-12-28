package com.laki.keyboard.ui.components;

import static com.laki.keyboard.ui.components.LakiLayout.MATCH;
import static com.laki.keyboard.ui.components.LakiLayout.WRAP;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.laki.keyboard.ai.engine.AIEngine;
import com.laki.keyboard.ai.loaders.GitHubDictionaryDownloader;
import com.laki.keyboard.ai.loaders.SQLiteDictionaryHelper;
import com.laki.keyboard.managers.ThemeManager;
import com.laki.keyboard.managers.UserDictionaryDatabase;
import com.laki.keyboard.utils.Method;
import com.laki.keyboard.utils.Variables;
import com.laki.keyboard.utils.ui.icon.IconType;
import com.laki.keyboard.utils.ui.icon.IconView;

import java.io.File;
import java.util.Locale;
import java.util.Map;

public class DictionaryStatsViewBuilder {

    public static View buildCardView(Context context, Runnable onRefreshNeeded) {
        boolean isDarkTheme = ThemeManager.isDarkTheme(context);

        int cardBgColor = isDarkTheme ? 0xFF1C1C1E : 0xFFFFFFFF;
        int cardStrokeColor = isDarkTheme ? 0x2EFFFFFF : 0x1A000000;
        int textColorPrimary = isDarkTheme ? Color.WHITE : 0xFF212121;
        int textColorSecondary = isDarkTheme ? 0x99FFFFFF : 0xFF757575;
        int dividerColor = isDarkTheme ? 0x1AFFFFFF : 0x1F000000;
        int accentColor = Variables.COLOR_ACCENT; // Google Blue #4285F4

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);

        // Group Container Background (Material 3 Card Surface)
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(cardBgColor);
        bg.setCornerRadius(Method.dpToPx(context, 20));
        bg.setStroke(Method.dpToPx(context, 1), cardStrokeColor);
        card.setBackground(bg);
        LakiView.padding(card, 16, 18, 16, 18);

        SQLiteDictionaryHelper helper = SQLiteDictionaryHelper.getInstance(context);
        File dbFile = helper.getDbFile();
        long totalWords = helper.getTotalWordCount();
        Map<String, Integer> langMap = helper.getLanguageBreakdown();
        double dbSizeMb = (dbFile != null && dbFile.exists()) ? dbFile.length() / (1024.0 * 1024.0) : 0.0;
        int learnedCount = UserDictionaryDatabase.getInstance(context).getLearnedWords().size();
        boolean isAiReady = AIEngine.getInstance().isReady();

        // 1. Google Material Header Row (Icon + Title/Subtitle + Status Badge)
        LinearLayout headerRow = LakiLayout.horizontal(context, MATCH, WRAP);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        // Prominent Header Icon Box (Solid Accent Background with White Icon)
        LinearLayout headerIconBox = new LinearLayout(context);
        headerIconBox.setGravity(Gravity.CENTER);
        GradientDrawable headerIconBg = new GradientDrawable();
        headerIconBg.setColor(accentColor);
        headerIconBg.setCornerRadius(Method.dpToPx(context, 12));
        headerIconBox.setBackground(headerIconBg);

        int iconBoxDim = Method.dpToPx(context, 40);
        headerIconBox.setLayoutParams(new LinearLayout.LayoutParams(iconBoxDim, iconBoxDim));

        IconView headerIcon = LakiIcon.custom(context, IconType.KEYBOARD, 22, Color.WHITE);
        headerIconBox.addView(headerIcon);
        LakiParams.margin(headerIconBox, 0, 0, 12, 0);
        headerRow.addView(headerIconBox);

        LinearLayout titleBox = LakiLayout.vertical(context, 0, WRAP);
        LakiLayout.add(headerRow, titleBox, 0, WRAP);
        ((LinearLayout.LayoutParams) titleBox.getLayoutParams()).weight = 1.0f;

        TextView tvTitle = LakiText.create(context, "GitHub Dictionary", textColorPrimary, 16, true);
        titleBox.addView(tvTitle);

        TextView tvSubtitle = LakiText.create(context, "Remote Sync & SQLite Cache", textColorSecondary, 11, false);
        LakiParams.margin(tvSubtitle, 0, 2, 0, 0);
        titleBox.addView(tvSubtitle);

        // Status Badge (Google Green Active Chip)
        TextView tvBadge = LakiText.create(context, "● ACTIVE", 0xFF34A853, 10, true);
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor(0x2234A853);
        badgeBg.setCornerRadius(Method.dpToPx(context, 12));
        badgeBg.setStroke(Method.dpToPx(context, 1), 0x4434A853);
        tvBadge.setBackground(badgeBg);
        LakiView.padding(tvBadge, 10, 4, 10, 4);
        headerRow.addView(tvBadge);

        addWithMargin(card, headerRow, 0, 0, 0, 0);

        // 2. Hero Metric Stat Cards (3 Hero Cards Grid with 18dp top margin)
        LinearLayout gridRow = LakiLayout.horizontal(context, MATCH, WRAP);

        int statBoxBg = isDarkTheme ? 0x12FFFFFF : 0x0A000000;
        int statBoxBorder = isDarkTheme ? 0x1AFFFFFF : 0x12000000;

        LinearLayout box1 = createStatBox(context, IconType.WORDBOARD, String.format(Locale.US, "%,d", totalWords), "TOTAL WORDS", accentColor, statBoxBg, statBoxBorder, textColorSecondary);
        LakiLayout.add(gridRow, box1, 0, WRAP);
        ((LinearLayout.LayoutParams) box1.getLayoutParams()).weight = 1.0f;
        LakiParams.margin(box1, 0, 0, 4, 0);

        LinearLayout box2 = createStatBox(context, IconType.DOWNLOAD, String.format(Locale.US, "%.2f MB", dbSizeMb), "DB SIZE", 0xFF34A853, statBoxBg, statBoxBorder, textColorSecondary);
        LakiLayout.add(gridRow, box2, 0, WRAP);
        ((LinearLayout.LayoutParams) box2.getLayoutParams()).weight = 1.0f;
        LakiParams.margin(box2, 4, 0, 4, 0);

        LinearLayout box3 = createStatBox(context, IconType.MAGIC, String.format(Locale.US, "%,d", learnedCount), "LEARNINGS", 0xFFFBBC04, statBoxBg, statBoxBorder, textColorSecondary);
        LakiLayout.add(gridRow, box3, 0, WRAP);
        ((LinearLayout.LayoutParams) box3.getLayoutParams()).weight = 1.0f;
        LakiParams.margin(box3, 4, 0, 0, 0);

        addWithMargin(card, gridRow, 0, 18, 0, 14);

        addDivider(context, card, dividerColor);

        // 3. Language Breakdown Section with Visual Relative Progress Bars
        if (langMap != null && !langMap.isEmpty()) {
            TextView tvLangHeader = LakiText.create(context, "DICTIONARY BREAKDOWN", textColorSecondary, 10, true);
            tvLangHeader.setLetterSpacing(0.08f);
            addWithMargin(card, tvLangHeader, 0, 8, 0, 8);

            int langIndex = 0;
            int[] progressColors = new int[]{ 0xFF4285F4, 0xFF34A853, 0xFFFBBC04, 0xFFEA4335, 0xFFA142F4 };

            for (Map.Entry<String, Integer> e : langMap.entrySet()) {
                String rawKey = e.getKey().toUpperCase(Locale.US);
                String title;
                switch (rawKey) {
                    case "EN":
                        title = "English Dictionary";
                        break;
                    case "HINGLISH":
                        title = "Hinglish Dictionary";
                        break;
                    case "NAMES":
                        title = "Name Dictionary";
                        break;
                    case "SHORTCUTS":
                        title = "Text Shortcuts";
                        break;
                    default:
                        title = rawKey + " Dictionary";
                        break;
                }
                int count = e.getValue();
                float ratio = (totalWords > 0) ? Math.min(1.0f, (float) count / totalWords) : 0f;
                int barColor = progressColors[langIndex % progressColors.length];

                card.addView(createProgressDetailRow(context, title, String.format(Locale.US, "%,d entries", count), ratio, barColor, textColorPrimary, textColorSecondary, isDarkTheme));
                langIndex++;
            }

            addDivider(context, card, dividerColor);
        }

        // 4. System & Engine Status Section
        TextView tvSysHeader = LakiText.create(context, "SYSTEM & ENGINE STATUS", textColorSecondary, 10, true);
        tvSysHeader.setLetterSpacing(0.08f);
        addWithMargin(card, tvSysHeader, 0, 8, 0, 8);

        card.addView(createSimpleDetailRow(context, IconType.SETTING, "Local Database", dbFile != null && dbFile.exists() ? dbFile.getName() : "Missing", textColorPrimary, textColorSecondary));
        card.addView(createSimpleDetailRow(context, IconType.MAGIC, "AI SymSpell Engine", isAiReady ? "Active (In-Memory RAM)" : "Initializing...", isAiReady ? 0xFF34A853 : textColorPrimary, textColorSecondary));

        int dictCount = GitHubDictionaryDownloader.getInstance().getDictionaryDownloadCount(context);
        int manifestCount = GitHubDictionaryDownloader.getInstance().getManifestDownloadCount(context);
        card.addView(createSimpleDetailRow(context, IconType.DOWNLOAD, "DB Downloaded", String.format(Locale.US, "%d time(s)", dictCount), textColorPrimary, textColorSecondary));
        card.addView(createSimpleDetailRow(context, IconType.SYNC, "Manifest Checked", String.format(Locale.US, "%d time(s)", manifestCount), textColorPrimary, textColorSecondary));

        // 5. Google Material Action Pill Buttons
        LinearLayout btnRow = LakiLayout.horizontal(context, MATCH, WRAP);

        int btnHeight = Method.dpToPx(context, 42);
        int cornerRadius = Method.dpToPx(context, 21); // Full pill shape

        // Primary Sync Button (Filled Accent Pill)
        GradientDrawable syncNorm = new GradientDrawable();
        syncNorm.setColor(accentColor);
        syncNorm.setCornerRadius(cornerRadius);
        GradientDrawable syncPress = new GradientDrawable();
        syncPress.setColor(Method.adjustColor(accentColor, 0.85f, 0.85f));
        syncPress.setCornerRadius(cornerRadius);

        StateListDrawable syncStates = new StateListDrawable();
        syncStates.addState(new int[]{android.R.attr.state_pressed}, syncPress);
        syncStates.addState(new int[]{}, syncNorm);

        LinearLayout btnSync = createPillButton(context, IconType.SYNC, "Force Sync", Color.WHITE, Color.WHITE, syncStates, v -> {
            LakiToast.showInfo(context, "Checking GitHub for updates...");
            GitHubDictionaryDownloader.getInstance().syncManifestAndCoreAsync(context.getApplicationContext(), true);
        });

        LinearLayout.LayoutParams syncParams = new LinearLayout.LayoutParams(0, btnHeight, 1.0f);
        syncParams.setMargins(0, 0, Method.dpToPx(context, 6), 0);
        btnRow.addView(btnSync, syncParams);

        // Secondary Refresh Button (Tonal / Outlined Pill)
        GradientDrawable refNorm = new GradientDrawable();
        int refBgNormal = isDarkTheme ? 0x1AFFFFFF : 0x0F000000;
        int refBorderNormal = isDarkTheme ? 0x2EFFFFFF : 0x22000000;
        refNorm.setColor(refBgNormal);
        refNorm.setCornerRadius(cornerRadius);
        refNorm.setStroke(Method.dpToPx(context, 1), refBorderNormal);

        GradientDrawable refPress = new GradientDrawable();
        int refBgPress = isDarkTheme ? 0x33FFFFFF : 0x1F000000;
        refPress.setColor(refBgPress);
        refPress.setCornerRadius(cornerRadius);
        refPress.setStroke(Method.dpToPx(context, 1), refBorderNormal);

        StateListDrawable refStates = new StateListDrawable();
        refStates.addState(new int[]{android.R.attr.state_pressed}, refPress);
        refStates.addState(new int[]{}, refNorm);

        LinearLayout btnRefresh = createPillButton(context, IconType.REFRESH, "Refresh", textColorPrimary, textColorPrimary, refStates, v -> {
            if (onRefreshNeeded != null) onRefreshNeeded.run();
            LakiToast.showSuccess(context, "Refreshed!");
        });

        LinearLayout.LayoutParams refParams = new LinearLayout.LayoutParams(0, btnHeight, 1.0f);
        refParams.setMargins(Method.dpToPx(context, 6), 0, 0, 0);
        btnRow.addView(btnRefresh, refParams);

        addWithMargin(card, btnRow, 0, 18, 0, 0);

        return card;
    }

    private static void addWithMargin(LinearLayout parent, View child, int leftDp, int topDp, int rightDp, int bottomDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH, WRAP);
        lp.setMargins(Method.dpToPx(parent.getContext(), leftDp), Method.dpToPx(parent.getContext(), topDp), Method.dpToPx(parent.getContext(), rightDp), Method.dpToPx(parent.getContext(), bottomDp));
        parent.addView(child, lp);
    }

    private static void addDivider(Context context, LinearLayout parent, int dividerColor) {
        View divider = new View(context);
        divider.setBackgroundColor(dividerColor);
        addWithMargin(parent, divider, 0, 12, 0, 12);
    }

    private static LinearLayout createStatBox(Context context, IconType iconType, String val, String label, int accentColor, int bgCol, int strokeCol, int labelCol) {
        LinearLayout box = LakiLayout.vertical(context, MATCH, WRAP);
        box.setGravity(Gravity.CENTER);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgCol);
        bg.setCornerRadius(Method.dpToPx(context, 14));
        bg.setStroke(Method.dpToPx(context, 1), strokeCol);
        box.setBackground(bg);
        LakiView.padding(box, 8, 12, 8, 12);

        // Icon Badge Container
        LinearLayout iconBadge = new LinearLayout(context);
        iconBadge.setGravity(Gravity.CENTER);
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor(accentColor & 0x22FFFFFF);
        badgeBg.setCornerRadius(Method.dpToPx(context, 8));
        iconBadge.setBackground(badgeBg);
        int badgeDim = Method.dpToPx(context, 28);
        iconBadge.setLayoutParams(new LinearLayout.LayoutParams(badgeDim, badgeDim));

        IconView iv = LakiIcon.custom(context, iconType, 16, accentColor);
        iconBadge.addView(iv);
        box.addView(iconBadge);

        TextView tvVal = LakiText.create(context, val, accentColor, 16, true);
        tvVal.setGravity(Gravity.CENTER);
        LakiParams.margin(tvVal, 0, 6, 0, 0);
        box.addView(tvVal);

        TextView tvLabel = LakiText.create(context, label, labelCol, 9, true);
        tvLabel.setGravity(Gravity.CENTER);
        tvLabel.setLetterSpacing(0.05f);
        LakiParams.margin(tvLabel, 0, 2, 0, 0);
        box.addView(tvLabel);

        return box;
    }

    private static LinearLayout createProgressDetailRow(Context context, String label, String value, float ratio, int barColor, int textColorPrimary, int textColorSecondary, boolean isDark) {
        LinearLayout container = LakiLayout.vertical(context, MATCH, WRAP);
        LakiView.padding(container, 0, 4, 0, 4);

        // Top Row: Icon + Label + Value
        LinearLayout row = LakiLayout.horizontal(context, MATCH, WRAP);
        row.setGravity(Gravity.CENTER_VERTICAL);

        IconView iv = LakiIcon.custom(context, IconType.LANGUAGE, 16, textColorSecondary);
        LakiParams.margin(iv, 0, 0, 8, 0);
        row.addView(iv);

        TextView tvLabel = LakiText.create(context, label, textColorPrimary, 13, false);
        LakiLayout.add(row, tvLabel, 0, WRAP);
        ((LinearLayout.LayoutParams) tvLabel.getLayoutParams()).weight = 1.0f;

        TextView tvValue = LakiText.create(context, value, textColorSecondary, 12, true);
        row.addView(tvValue);

        container.addView(row);

        // Progress Bar Track
        LinearLayout progressTrack = LakiLayout.horizontal(context, MATCH, Method.dpToPx(context, 4));
        LakiParams.margin(progressTrack, 24, 6, 0, 4);

        GradientDrawable trackBg = new GradientDrawable();
        trackBg.setColor(isDark ? 0x1AFFFFFF : 0x12000000);
        trackBg.setCornerRadius(Method.dpToPx(context, 2));
        progressTrack.setBackground(trackBg);

        View progressFill = new View(context);
        GradientDrawable fillBg = new GradientDrawable();
        fillBg.setColor(barColor);
        fillBg.setCornerRadius(Method.dpToPx(context, 2));
        progressFill.setBackground(fillBg);

        int weightFill = Math.max(1, Math.round(ratio * 100));
        int weightEmpty = Math.max(0, 100 - weightFill);

        progressTrack.addView(progressFill, new LinearLayout.LayoutParams(0, MATCH, weightFill));

        if (weightEmpty > 0) {
            View emptySpace = new View(context);
            progressTrack.addView(emptySpace, new LinearLayout.LayoutParams(0, MATCH, weightEmpty));
        }

        container.addView(progressTrack);

        return container;
    }

    private static LinearLayout createSimpleDetailRow(Context context, IconType iconType, String label, String value, int valueColor, int textColorSecondary) {
        LinearLayout row = LakiLayout.horizontal(context, MATCH, WRAP);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LakiView.padding(row, 0, 6, 0, 6);

        IconView iv = LakiIcon.custom(context, iconType, 16, textColorSecondary);
        LakiParams.margin(iv, 0, 0, 8, 0);
        row.addView(iv);

        TextView tvLabel = LakiText.create(context, label, textColorSecondary, 13, false);
        LakiLayout.add(row, tvLabel, 0, WRAP);
        ((LinearLayout.LayoutParams) tvLabel.getLayoutParams()).weight = 0.45f;

        TextView tvValue = LakiText.create(context, value, valueColor, 12, true);
        tvValue.setGravity(Gravity.END);
        LakiLayout.add(row, tvValue, 0, WRAP);
        ((LinearLayout.LayoutParams) tvValue.getLayoutParams()).weight = 0.55f;

        return row;
    }

    private static LinearLayout createPillButton(Context context, IconType iconType, String text, int textColor, int iconColor, StateListDrawable bgDrawable, View.OnClickListener onClickListener) {
        LinearLayout btn = new LinearLayout(context);
        btn.setOrientation(LinearLayout.HORIZONTAL);
        btn.setGravity(Gravity.CENTER);
        btn.setClickable(true);
        btn.setFocusable(true);
        btn.setBackground(bgDrawable);
        LakiView.padding(btn, 12, 0, 12, 0);

        IconView iv = LakiIcon.custom(context, iconType, 18, iconColor);
        btn.addView(iv);

        TextView tv = LakiText.create(context, text, textColor, 13, true);
        LakiParams.margin(tv, 8, 0, 0, 0);
        btn.addView(tv);

        btn.setOnClickListener(onClickListener);
        return btn;
    }
}
