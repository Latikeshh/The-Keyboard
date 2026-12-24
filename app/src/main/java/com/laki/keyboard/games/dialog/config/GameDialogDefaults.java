package com.laki.keyboard.games.dialog.config;

import com.laki.keyboard.utils.ui.icon.IconType;

final class GameDialogDefaults {
    private GameDialogDefaults() {
    }

    static GameDialogConfig create(String title, String score, String time, String gameType) {
        GameDialogPalette palette = GameDialogPalette.forGameType(gameType);
        return new GameDialogBuilder()
                .setTitle(title)
                .setSubtitle(resolveSubtitle(title))
                .setScoreValue(score)
                .setTimeValue(time)
                .setGameType(gameType)
                .setAccentColor(palette.accent)
                .setAccentColorDark(palette.accentDark)
                .setSurfaceColor(palette.surface)
                .setSurfaceHighlightColor(palette.surfaceHighlight)
                .setOutlineColor(palette.outline)
                .setTextPrimaryColor(0xFFFFFFFF)
                .setTextSecondaryColor(0xC7FFFFFF)
                .setPrimaryButtonTextColor(0xFFFFFFFF)
                .setSecondaryButtonColor(0x14FFFFFF)
                .setSecondaryButtonTextColor(0xDEFFFFFF)
                .setBackgroundGlowColor(palette.glow)
                .setIconType(resolveIcon(gameType))
                .build();
    }

    static String resolveSubtitle(String title) {
        if ("PAUSED".equalsIgnoreCase(title)) {
            return "Take a breath, then jump right back in.";
        }
        return "Your run summary is ready.";
    }

    static IconType resolveIcon(String gameType) {
        return IconType.STAR;
    }
}
