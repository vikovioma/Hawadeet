package com.mohamed.hawadeet;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;

/** The two looks of the app: "مبهج" (bright) and "ليلي" (night). */
public final class Theme {
    public final boolean dark;
    public final int bg, surface, text, muted, primary, onPrimary, link, hero, border, shadow;
    public final int[] tints, ink;
    public final float radiusDp, buttonRadiusDp;
    private final String regularFont, boldFont;

    private Typeface regular, bold;

    private Theme(boolean dark, int bg, int surface, int text, int muted, int primary, int onPrimary,
                  int link, int hero, int border, int shadow, int[] tints, int[] ink,
                  float radiusDp, float buttonRadiusDp, String regularFont, String boldFont) {
        this.dark = dark; this.bg = bg; this.surface = surface; this.text = text; this.muted = muted;
        this.primary = primary; this.onPrimary = onPrimary; this.link = link; this.hero = hero;
        this.border = border; this.shadow = shadow; this.tints = tints; this.ink = ink;
        this.radiusDp = radiusDp; this.buttonRadiusDp = buttonRadiusDp;
        this.regularFont = regularFont; this.boldFont = boldFont;
    }

    private static final Theme BRIGHT = new Theme(false,
            0xFFFFF8EC, 0xFFFFFFFF, 0xFF2B2118, 0xFF6B5A48, 0xFFC2410C, 0xFFFFFFFF,
            0xFFC2410C, 0xFFFDE7C2, 0, 0x1F2B2118,
            new int[]{0xFFFDE7C2, 0xFFD6F0E0, 0xFFFCDDE6, 0xFFDCE7FB, 0xFFE9DEFB},
            new int[]{0xFF8A5A00, 0xFF1E6B45, 0xFFA3264F, 0xFF2850A8, 0xFF5B3BA8},
            26, 999, "fonts/baloo_regular.ttf", "fonts/baloo_bold.ttf");

    private static final Theme NIGHT = new Theme(true,
            0xFF141A33, 0xFF1F2747, 0xFFF3EEDF, 0xFFB9B4C9, 0xFFF2C14E, 0xFF141A33,
            0xFFF2C14E, 0xFF1F2747, 0xFF333D6B, 0,
            new int[]{0xFF2A3360, 0xFF2A3360, 0xFF2A3360, 0xFF2A3360, 0xFF2A3360},
            new int[]{0xFFF2C14E, 0xFF7FD8B0, 0xFFF59AB5, 0xFF8FB4FF, 0xFFC3A6FF},
            22, 16, "fonts/tajawal_regular.ttf", "fonts/tajawal_bold.ttf");

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("settings", Context.MODE_PRIVATE);
    }

    public static Theme get(Context c) {
        return prefs(c).getBoolean("dark", false) ? NIGHT : BRIGHT;
    }

    public static void toggle(Context c) {
        prefs(c).edit().putBoolean("dark", !prefs(c).getBoolean("dark", false)).apply();
    }

    public static float fontSize(Context c) {
        return prefs(c).getFloat("fontSize", 20f);
    }

    public static void setFontSize(Context c, float sp) {
        prefs(c).edit().putFloat("fontSize", sp).apply();
    }

    public Typeface regular(Context c) {
        if (regular == null) regular = load(c, regularFont);
        return regular;
    }

    public Typeface bold(Context c) {
        if (bold == null) bold = load(c, boldFont);
        return bold;
    }

    private static Typeface load(Context c, String path) {
        try {
            return Typeface.createFromAsset(c.getAssets(), path);
        } catch (RuntimeException e) {
            return Typeface.DEFAULT;
        }
    }
}
