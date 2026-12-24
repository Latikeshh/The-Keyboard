package com.laki.keyboard.games.dialog.config;

import androidx.annotation.ColorInt;

import com.laki.keyboard.utils.ui.icon.IconType;

public final class GameDialogBuilder {
    String title;
    String subtitle;
    String scoreLabel = "SCORE";
    String scoreValue = "0";
    String timeLabel = "TIME";
    String timeValue = "00:00";
    String gameType;
    String primaryActionLabel = "PLAY AGAIN";
    String secondaryActionLabel = "EXIT";
    String shareActionLabel = "SHARE SCORE";
    String primaryAction = "play_again";
    String secondaryAction = "exit";
    String shareAction = "share";
    boolean showSecondaryAction = true;
    boolean showShareAction = true;
    int accentColor = 0xFF00B0FF;
    int accentColorDark = 0xFF007ECC;
    int surfaceColor = 0xFF111319;
    int surfaceHighlightColor = 0xFF1A2030;
    int outlineColor = 0x66FFFFFF;
    int textPrimaryColor = 0xFFFFFFFF;
    int textSecondaryColor = 0xC7FFFFFF;
    int primaryButtonTextColor = 0xFFFFFFFF;
    int secondaryButtonColor = 0x14FFFFFF;
    int secondaryButtonTextColor = 0xDEFFFFFF;
    int backgroundGlowColor = 0x3300B0FF;
    IconType iconType = IconType.STAR;

    public GameDialogBuilder() {
    }

    GameDialogBuilder(GameDialogConfig config) {
        title = config.title;
        subtitle = config.subtitle;
        scoreLabel = config.scoreLabel;
        scoreValue = config.scoreValue;
        timeLabel = config.timeLabel;
        timeValue = config.timeValue;
        gameType = config.gameType;
        primaryActionLabel = config.primaryActionLabel;
        secondaryActionLabel = config.secondaryActionLabel;
        shareActionLabel = config.shareActionLabel;
        primaryAction = config.primaryAction;
        secondaryAction = config.secondaryAction;
        shareAction = config.shareAction;
        showSecondaryAction = config.showSecondaryAction;
        showShareAction = config.showShareAction;
        accentColor = config.accentColor;
        accentColorDark = config.accentColorDark;
        surfaceColor = config.surfaceColor;
        surfaceHighlightColor = config.surfaceHighlightColor;
        outlineColor = config.outlineColor;
        textPrimaryColor = config.textPrimaryColor;
        textSecondaryColor = config.textSecondaryColor;
        primaryButtonTextColor = config.primaryButtonTextColor;
        secondaryButtonColor = config.secondaryButtonColor;
        secondaryButtonTextColor = config.secondaryButtonTextColor;
        backgroundGlowColor = config.backgroundGlowColor;
        iconType = config.iconType;
    }

    public GameDialogBuilder setTitle(String title) { this.title = title; return this; }
    public GameDialogBuilder setSubtitle(String subtitle) { this.subtitle = subtitle; return this; }
    public GameDialogBuilder setScoreLabel(String scoreLabel) { this.scoreLabel = scoreLabel; return this; }
    public GameDialogBuilder setScoreValue(String scoreValue) { this.scoreValue = scoreValue; return this; }
    public GameDialogBuilder setTimeLabel(String timeLabel) { this.timeLabel = timeLabel; return this; }
    public GameDialogBuilder setTimeValue(String timeValue) { this.timeValue = timeValue; return this; }
    public GameDialogBuilder setGameType(String gameType) { this.gameType = gameType; return this; }
    public GameDialogBuilder setPrimaryActionLabel(String primaryActionLabel) { this.primaryActionLabel = primaryActionLabel; return this; }
    public GameDialogBuilder setSecondaryActionLabel(String secondaryActionLabel) { this.secondaryActionLabel = secondaryActionLabel; return this; }
    public GameDialogBuilder setShareActionLabel(String shareActionLabel) { this.shareActionLabel = shareActionLabel; return this; }
    public GameDialogBuilder setPrimaryAction(String primaryAction) { this.primaryAction = primaryAction; return this; }
    public GameDialogBuilder setSecondaryAction(String secondaryAction) { this.secondaryAction = secondaryAction; return this; }
    public GameDialogBuilder setShareAction(String shareAction) { this.shareAction = shareAction; return this; }
    public GameDialogBuilder setShowSecondaryAction(boolean showSecondaryAction) { this.showSecondaryAction = showSecondaryAction; return this; }
    public GameDialogBuilder setShowShareAction(boolean showShareAction) { this.showShareAction = showShareAction; return this; }
    public GameDialogBuilder setAccentColor(@ColorInt int accentColor) { this.accentColor = accentColor; return this; }
    public GameDialogBuilder setAccentColorDark(@ColorInt int accentColorDark) { this.accentColorDark = accentColorDark; return this; }
    public GameDialogBuilder setSurfaceColor(@ColorInt int surfaceColor) { this.surfaceColor = surfaceColor; return this; }
    public GameDialogBuilder setSurfaceHighlightColor(@ColorInt int surfaceHighlightColor) { this.surfaceHighlightColor = surfaceHighlightColor; return this; }
    public GameDialogBuilder setOutlineColor(@ColorInt int outlineColor) { this.outlineColor = outlineColor; return this; }
    public GameDialogBuilder setTextPrimaryColor(@ColorInt int textPrimaryColor) { this.textPrimaryColor = textPrimaryColor; return this; }
    public GameDialogBuilder setTextSecondaryColor(@ColorInt int textSecondaryColor) { this.textSecondaryColor = textSecondaryColor; return this; }
    public GameDialogBuilder setPrimaryButtonTextColor(@ColorInt int primaryButtonTextColor) { this.primaryButtonTextColor = primaryButtonTextColor; return this; }
    public GameDialogBuilder setSecondaryButtonColor(@ColorInt int secondaryButtonColor) { this.secondaryButtonColor = secondaryButtonColor; return this; }
    public GameDialogBuilder setSecondaryButtonTextColor(@ColorInt int secondaryButtonTextColor) { this.secondaryButtonTextColor = secondaryButtonTextColor; return this; }
    public GameDialogBuilder setBackgroundGlowColor(@ColorInt int backgroundGlowColor) { this.backgroundGlowColor = backgroundGlowColor; return this; }
    public GameDialogBuilder setIconType(IconType iconType) { this.iconType = iconType == null ? IconType.STAR : iconType; return this; }

    public GameDialogBuilder applyPaletteForGameType(String gameType) {
        GameDialogPalette palette = GameDialogPalette.forGameType(gameType);
        this.gameType = gameType;
        this.accentColor = palette.accent;
        this.accentColorDark = palette.accentDark;
        this.surfaceColor = palette.surface;
        this.surfaceHighlightColor = palette.surfaceHighlight;
        this.outlineColor = palette.outline;
        this.backgroundGlowColor = palette.glow;
        this.iconType = GameDialogDefaults.resolveIcon(gameType);
        return this;
    }

    public GameDialogConfig build() {
        return new GameDialogConfig(this);
    }
}
