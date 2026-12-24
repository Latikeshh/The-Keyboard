package com.laki.keyboard.games.dialog.config;

import com.laki.keyboard.utils.ui.icon.IconType;

import java.util.Locale;

public final class GameDialogConfig {
    public final String title;
    public final String subtitle;
    public final String scoreLabel;
    public final String scoreValue;
    public final String timeLabel;
    public final String timeValue;
    public final String gameType;
    public final String primaryActionLabel;
    public final String secondaryActionLabel;
    public final String shareActionLabel;
    public final String primaryAction;
    public final String secondaryAction;
    public final String shareAction;
    public final boolean showSecondaryAction;
    public final boolean showShareAction;
    public final int accentColor;
    public final int accentColorDark;
    public final int surfaceColor;
    public final int surfaceHighlightColor;
    public final int outlineColor;
    public final int textPrimaryColor;
    public final int textSecondaryColor;
    public final int primaryButtonTextColor;
    public final int secondaryButtonColor;
    public final int secondaryButtonTextColor;
    public final int backgroundGlowColor;
    public final IconType iconType;

    GameDialogConfig(GameDialogBuilder builder) {
        this.title = normalize(builder.title, "").toUpperCase(Locale.US);
        this.subtitle = normalize(builder.subtitle, "");
        this.scoreLabel = normalize(builder.scoreLabel, "SCORE");
        this.scoreValue = normalize(builder.scoreValue, "0");
        this.timeLabel = normalize(builder.timeLabel, "TIME");
        this.timeValue = normalize(builder.timeValue, "00:00");
        this.gameType = normalize(builder.gameType, "");
        this.primaryActionLabel = normalize(builder.primaryActionLabel, "PLAY AGAIN");
        this.secondaryActionLabel = normalize(builder.secondaryActionLabel, "EXIT");
        this.shareActionLabel = normalize(builder.shareActionLabel, "SHARE SCORE");
        this.primaryAction = normalize(builder.primaryAction, "play_again");
        this.secondaryAction = normalize(builder.secondaryAction, "exit");
        this.shareAction = normalize(builder.shareAction, "share");
        this.showSecondaryAction = builder.showSecondaryAction;
        this.showShareAction = builder.showShareAction;
        this.accentColor = builder.accentColor;
        this.accentColorDark = builder.accentColorDark;
        this.surfaceColor = builder.surfaceColor;
        this.surfaceHighlightColor = builder.surfaceHighlightColor;
        this.outlineColor = builder.outlineColor;
        this.textPrimaryColor = builder.textPrimaryColor;
        this.textSecondaryColor = builder.textSecondaryColor;
        this.primaryButtonTextColor = builder.primaryButtonTextColor;
        this.secondaryButtonColor = builder.secondaryButtonColor;
        this.secondaryButtonTextColor = builder.secondaryButtonTextColor;
        this.backgroundGlowColor = builder.backgroundGlowColor;
        this.iconType = builder.iconType;
    }

    public static GameDialogConfig create(String title, String score, String time, String gameType) {
        return GameDialogDefaults.create(title, score, time, gameType);
    }

    public GameDialogBuilder buildUpon() {
        return new GameDialogBuilder(this);
    }

    private static String normalize(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }
}
