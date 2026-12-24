package com.laki.keyboard.games.dialog.config;

final class GameDialogPalette {
    final int accent;
    final int accentDark;
    final int surface;
    final int surfaceHighlight;
    final int outline;
    final int glow;

    GameDialogPalette(int accent, int accentDark, int surface, int surfaceHighlight, int outline, int glow) {
        this.accent = accent;
        this.accentDark = accentDark;
        this.surface = surface;
        this.surfaceHighlight = surfaceHighlight;
        this.outline = outline;
        this.glow = glow;
    }

    static GameDialogPalette forGameType(String gameType) {
        if ("wordboard".equalsIgnoreCase(gameType)) {
            return new GameDialogPalette(0xFF19D27C, 0xFF0F9153, 0xFF101A14, 0xFF1B3225, 0x7026C481, 0x4419D27C);
        }
        if ("amazingbrick".equalsIgnoreCase(gameType)) {
            return new GameDialogPalette(0xFF26C6DA, 0xFF118596, 0xFF0D171A, 0xFF153239, 0x7026C6DA, 0x4426C6DA);
        }
        return new GameDialogPalette(0xFF00B0FF, 0xFF007ECC, 0xFF111319, 0xFF1A2030, 0x6600B0FF, 0x3300B0FF);
    }
}
