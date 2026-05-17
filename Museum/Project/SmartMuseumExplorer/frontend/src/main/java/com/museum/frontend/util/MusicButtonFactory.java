package com.museum.frontend.util;

import javafx.scene.control.Button;

/**
 * ─────────────────────────────────────────────────────────────────────────────
 *  MusicButtonFactory  —  Reusable Music Toggle Button
 * ─────────────────────────────────────────────────────────────────────────────
 *
 *  Creates a styled "🔊 Music: ON" / "🔇 Music: OFF" toggle button that:
 *    • Reads current state from MusicPlayer on creation (always in sync).
 *    • Toggles music ON ↔ OFF on click.
 *    • Updates its own label instantly.
 *    • Matches the existing UI button style (ghost/outline style, consistent font).
 *    • Works on any screen (Home, Gallery, ArtifactDetail, etc.).
 *
 *  USAGE:
 *    Button musicBtn = MusicButtonFactory.create();
 *    topBar.getChildren().add(musicBtn);
 * ─────────────────────────────────────────────────────────────────────────────
 */
public class MusicButtonFactory {

    private static final String LABEL_ON  = "🔊 Music: ON";
    private static final String LABEL_OFF = "🔇 Music: OFF";

    /** No instances needed — pure factory. */
    private MusicButtonFactory() {}

    /**
     * Creates a new music toggle Button, pre-styled to match the existing UI.
     * The button label reflects the CURRENT state of MusicPlayer at creation time.
     *
     * @return a ready-to-add toggle Button
     */
    public static Button create() {
        MusicPlayer mp = MusicPlayer.getInstance();
        Button btn = new Button(mp.isMusicOn() ? LABEL_ON : LABEL_OFF);

        // Apply style consistent with existing ghost/outline buttons in the nav bars
        applyStyle(btn, mp.isMusicOn());

        btn.setOnAction(e -> {
            boolean nowOn = mp.toggle();   // toggle and get new state
            btn.setText(nowOn ? LABEL_ON : LABEL_OFF);
            applyStyle(btn, nowOn);
            System.out.println("[MusicButton] Music toggled: " + (nowOn ? "ON" : "OFF"));
        });

        return btn;
    }

    // ── Private ───────────────────────────────────────────────────────────────

    /**
     * Applies the button style.
     * ON  → accent/gold border, accent text  (draws attention — music is active)
     * OFF → muted border, muted text         (subtle — music is inactive)
     */
    private static void applyStyle(Button btn, boolean on) {
        String borderColor  = on ? ThemeManager.borderColor() : ThemeManager.textMuted();
        String textColor    = on ? ThemeManager.accent()      : ThemeManager.textMuted();
        String bgColor      = ThemeManager.bgCard();

        btn.setStyle(
            "-fx-background-color: " + bgColor + ";" +
            "-fx-text-fill: "        + textColor + ";" +
            "-fx-border-color: "     + borderColor + ";" +
            "-fx-border-radius: 20; -fx-background-radius: 20;" +
            "-fx-padding: 6 16 6 16; -fx-font-size: 12px; -fx-cursor: hand;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        // Hover: slightly highlighted border
        btn.setOnMouseEntered(ev -> btn.setStyle(
            "-fx-background-color: " + ThemeManager.bgCardHover() + ";" +
            "-fx-text-fill: "        + textColor + ";" +
            "-fx-border-color: "     + ThemeManager.accent() + ";" +
            "-fx-border-radius: 20; -fx-background-radius: 20;" +
            "-fx-padding: 6 16 6 16; -fx-font-size: 12px; -fx-cursor: hand;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;" +
            "-fx-effect: dropshadow(gaussian, " + ThemeManager.accent() + "55, 8, 0.1, 0, 0);"
        ));
        btn.setOnMouseExited(ev -> applyStyle(btn, MusicPlayer.getInstance().isMusicOn()));
    }
}
