package dev.squaremenu;

/** Цвета в формате ARGB. Новая тема = одна новая строка. */
public enum Theme {
    CRIMSON ("Crimson",  0xFF0E0E10, 0xFF16161A, 0xFF222228, 0xFFE5383B),
    OCEAN   ("Ocean",    0xFF0A0E14, 0xFF111823, 0xFF1C2735, 0xFF2F9BFF),
    TOXIC   ("Toxic",    0xFF0B0F0B, 0xFF121912, 0xFF1D291D, 0xFF4ADE5B),
    AMETHYST("Amethyst", 0xFF0F0B14, 0xFF181220, 0xFF261D33, 0xFFA66BFF),
    AMBER   ("Amber",    0xFF100E0A, 0xFF1A1710, 0xFF2A251A, 0xFFFFB020),
    MONO    ("Mono",     0xFF000000, 0xFF0D0D0D, 0xFF1E1E1E, 0xFFE0E0E0);

    public final String title;
    public final int header, body, hover, accent;

    Theme(String title, int header, int body, int hover, int accent) {
        this.title = title;
        this.header = header;
        this.body = body;
        this.hover = hover;
        this.accent = accent;
    }
}
