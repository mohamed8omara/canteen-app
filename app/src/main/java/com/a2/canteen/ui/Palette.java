package com.a2.canteen.ui;

import android.content.Context;
import android.content.res.Configuration;

/** Colours for light and dark, chosen once per screen. */
public final class Palette {

    public final int bg;
    public final int surface;
    public final int surfaceAlt;
    public final int primary;
    public final int onPrimary;
    public final int accent;
    public final int income;
    public final int expense;
    public final int text;
    public final int textMuted;
    public final int divider;

    private Palette(int bg, int surface, int surfaceAlt, int primary, int onPrimary, int accent,
                    int income, int expense, int text, int textMuted, int divider) {
        this.bg = bg;
        this.surface = surface;
        this.surfaceAlt = surfaceAlt;
        this.primary = primary;
        this.onPrimary = onPrimary;
        this.accent = accent;
        this.income = income;
        this.expense = expense;
        this.text = text;
        this.textMuted = textMuted;
        this.divider = divider;
    }

    public static boolean isNight(Context c) {
        int mode = c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    public static Palette of(Context c) {
        if (isNight(c)) {
            return new Palette(0xFF101413, 0xFF1A201E, 0xFF232B28, 0xFF4FBF8B, 0xFF0B1512, 0xFFE0A03A,
                    0xFF6FD3A2, 0xFFE8837A, 0xFFECF2EE, 0xFF9AA8A0, 0xFF2A322D);
        }
        return new Palette(0xFFF5F3EE, 0xFFFFFFFF, 0xFFF0EDE5, 0xFF2E7D5B, 0xFFFFFFFF, 0xFFC98A2E,
                0xFF2E7D5B, 0xFFB84234, 0xFF17211B, 0xFF6D7A73, 0xFFE4E0D7);
    }
}
