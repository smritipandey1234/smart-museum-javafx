package com.museum.frontend.util;

import javafx.scene.Scene;
import java.util.prefs.Preferences;

public class ThemeManager {
    private static final String PREF_THEME = "app_theme";
    private static final String THEME_LIGHT = "/css/light-theme.css";
    private static final String THEME_DARK = "/css/dark-theme.css";

    private static boolean isDarkMode = true; // Default to dark mode

    static {
        Preferences prefs = Preferences.userNodeForPackage(ThemeManager.class);
        isDarkMode = prefs.getBoolean(PREF_THEME, true);
    }

    // ── Colour accessors — always returns real hex values ──────────────────────
    public static String bgPrimary()     { return isDarkMode ? "#0F172A" : "#F8F9FA"; }
    public static String bgCard()        { return isDarkMode ? "#1E293B" : "#FFFFFF"; }
    public static String bgCardHover()   { return isDarkMode ? "#334155" : "#EAF4FF"; }
    public static String bgNav()         { return isDarkMode ? "#0B1120" : "#F0F4FA"; }
    public static String accent()        { return isDarkMode ? "#38BDF8" : "#7C6B3A"; }
    public static String accentLight()   { return isDarkMode ? "#7DD3FC" : "#9E8A4E"; }
    public static String textPrimary()   { return isDarkMode ? "#F8FAFC" : "#333333"; }
    public static String textMuted()     { return isDarkMode ? "#94A3B8" : "#666666"; }
    public static String borderColor()   { return isDarkMode ? "#334155" : "#7C6B3A"; }
    public static String btnBg()         { return isDarkMode ? "#0284C7" : "#F3E8FF"; }
    public static String btnText()       { return isDarkMode ? "#FFFFFF" : "#5B21B6"; }

    public static void applyTheme(Scene scene) {
        scene.getStylesheets().clear();
        String themeFile = isDarkMode ? THEME_DARK : THEME_LIGHT;
        java.net.URL url = ThemeManager.class.getResource(themeFile);
        if (url != null) {
            scene.getStylesheets().add(url.toExternalForm());
        } else {
            System.err.println("Could not find theme file: " + themeFile);
        }
    }

    /** Flips the theme flag and persists it. Caller must rebuild the screen. */
    public static void toggle() {
        isDarkMode = !isDarkMode;
        Preferences prefs = Preferences.userNodeForPackage(ThemeManager.class);
        prefs.putBoolean(PREF_THEME, isDarkMode);
    }

    public static void toggleTheme(Scene scene) {
        toggle();
        applyTheme(scene);
    }

    public static boolean isDarkMode() {
        return isDarkMode;
    }
}
