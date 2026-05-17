package com.museum.frontend.util;

import javafx.scene.Scene;

/**
 * Centralized styling utility — Smart Museum Explorer
 *
 * ── DESIGN THEME v3 (Modern Clean Light) ─────────────────────────────────────
 * Applied per design specification:
 *
 *   Background  : #F8F9FA  — soft off-white (root / page level)
 *   Panels      : #EAF4FF  — light blue (nav bars, section stripes, hover fills)
 *   Cards       : #FFFFFF  — clean white with subtle border + drop shadow
 *   Buttons     : #F3E8FF  — soft lavender fill, #5B21B6 text
 *   Btn hover   : #E0D4FF  — slightly darker lavender
 *   Text primary: #333333  — dark grey (not black) for readability
 *   Text muted  : #666666  — medium grey for secondary info
 *   Borders     : #E2E8F0  — very light grey card borders
 *   Panel border: #D1E3F8  — light blue separator lines
 *   Accent gold : #7C6B3A  — muted warm gold for logo / ornaments only
 *   Success     : #059669  — green (unchanged)
 *   Error       : #DC2626  — red (unchanged)
 *
 * All shadows are soft (low opacity) to maintain a clean, airy aesthetic.
 * ─────────────────────────────────────────────────────────────────────────────
 */
public class StyleHelper {

    // ── COLOR PALETTE (exported for any controller that needs them) ───────────
    public static final String BG_MAIN        = "#F8F9FA";   // off-white root background
    public static final String BG_PANEL       = "#EAF4FF";   // light blue panels / nav bars
    public static final String BG_CARD        = "#FFFFFF";   // white cards
    public static final String BG_CARD_HOVER  = "#EAF4FF";   // light blue on hover
    public static final String BTN_DEFAULT    = "#F3E8FF";   // soft lavender button
    public static final String BTN_HOVER      = "#E0D4FF";   // darker lavender hover
    public static final String BTN_BORDER     = "#C4A8F0";   // lavender border
    public static final String BTN_TEXT       = "#5B21B6";   // deep purple btn text
    public static final String ACCENT_GOLD    = "#7C6B3A";   // muted gold (ornaments)
    public static final String TEXT_PRIMARY   = "#333333";   // dark grey primary text
    public static final String TEXT_MUTED     = "#666666";   // medium grey muted text
    public static final String BORDER_CARD    = "#E2E8F0";   // subtle card border
    public static final String BORDER_PANEL   = "#D1E3F8";   // light blue panel separator
    public static final String SUCCESS_GREEN  = "#059669";   // success
    public static final String ERROR_RED      = "#DC2626";   // error

    // ── GLOBAL STYLESHEET ─────────────────────────────────────────────────────
    public static final String GLOBAL_CSS = """
        /* ============================================================
           SMART MUSEUM EXPLORER — Modern Clean Light Theme v3
           Background: #F8F9FA | Panels: #EAF4FF | Buttons: #F3E8FF
        ============================================================ */

        .root {
            -fx-background-color: #F8F9FA;
            -fx-font-family: 'Georgia', 'Palatino', serif;
        }

        /* ---- LABELS ---- */
        .label {
            -fx-text-fill: #333333;
        }

        .label-title {
            -fx-text-fill: #7C6B3A;
            -fx-font-size: 36px;
            -fx-font-weight: bold;
            -fx-font-family: 'Georgia', 'Palatino Linotype', serif;
        }

        .label-subtitle {
            -fx-text-fill: #666666;
            -fx-font-size: 15px;
            -fx-font-family: 'Georgia', serif;
        }

        .label-section {
            -fx-text-fill: #5B21B6;
            -fx-font-size: 18px;
            -fx-font-weight: bold;
        }

        .label-card-title {
            -fx-text-fill: #333333;
            -fx-font-size: 13px;
            -fx-font-weight: bold;
            -fx-wrap-text: true;
        }

        .label-card-sub {
            -fx-text-fill: #666666;
            -fx-font-size: 11px;
        }

        /* ---- PRIMARY BUTTONS (lavender fill) ---- */
        .btn-primary {
            -fx-background-color: #F3E8FF;
            -fx-text-fill: #5B21B6;
            -fx-font-weight: bold;
            -fx-font-size: 14px;
            -fx-padding: 12 28 12 28;
            -fx-background-radius: 8;
            -fx-border-color: #C4A8F0;
            -fx-border-radius: 8;
            -fx-border-width: 1;
            -fx-cursor: hand;
            -fx-font-family: 'Georgia', serif;
            -fx-effect: dropshadow(gaussian, #C4A8F040, 6, 0, 0, 2);
        }

        .btn-primary:hover {
            -fx-background-color: #E0D4FF;
            -fx-border-color: #9B77E0;
            -fx-effect: dropshadow(gaussian, #9B77E055, 10, 0.2, 0, 2);
        }

        /* ---- SECONDARY BUTTONS (outlined lavender) ---- */
        .btn-secondary {
            -fx-background-color: transparent;
            -fx-text-fill: #5B21B6;
            -fx-font-size: 13px;
            -fx-padding: 10 22 10 22;
            -fx-background-radius: 8;
            -fx-border-color: #C4A8F0;
            -fx-border-radius: 8;
            -fx-border-width: 1.5;
            -fx-cursor: hand;
        }

        .btn-secondary:hover {
            -fx-background-color: #F3E8FF;
        }

        /* ---- DANGER / SUCCESS BUTTONS ---- */
        .btn-danger {
            -fx-background-color: #FEE2E2;
            -fx-text-fill: #DC2626;
            -fx-font-size: 12px;
            -fx-padding: 8 16 8 16;
            -fx-background-radius: 7;
            -fx-cursor: hand;
        }

        .btn-danger:hover {
            -fx-background-color: #DC2626;
            -fx-text-fill: white;
        }

        .btn-success {
            -fx-background-color: #D1FAE5;
            -fx-text-fill: #059669;
            -fx-font-size: 12px;
            -fx-padding: 8 16 8 16;
            -fx-background-radius: 7;
            -fx-cursor: hand;
        }

        .btn-success:hover {
            -fx-background-color: #059669;
            -fx-text-fill: white;
        }

        /* ---- NAV BUTTONS ---- */
        .btn-nav {
            -fx-background-color: transparent;
            -fx-text-fill: #666666;
            -fx-font-size: 13px;
            -fx-padding: 12 20 12 20;
            -fx-cursor: hand;
            -fx-alignment: center-left;
            -fx-background-radius: 6;
            -fx-min-width: 180;
        }

        .btn-nav:hover {
            -fx-background-color: #EAF4FF;
            -fx-text-fill: #5B21B6;
        }

        .btn-nav-active {
            -fx-background-color: #EAF4FF;
            -fx-text-fill: #5B21B6;
            -fx-border-color: #5B21B6;
            -fx-border-width: 0 0 0 3;
        }

        /* ---- CARDS ---- */
        .card {
            -fx-background-color: #FFFFFF;
            -fx-background-radius: 12;
            -fx-border-color: #E2E8F0;
            -fx-border-radius: 12;
            -fx-border-width: 1;
            -fx-effect: dropshadow(gaussian, #00000015, 10, 0, 0, 3);
        }

        .card:hover {
            -fx-border-color: #C4A8F0;
            -fx-effect: dropshadow(gaussian, #C4A8F035, 16, 0.15, 0, 3);
        }

        /* ---- TEXT FIELDS ---- */
        .text-field, .text-area, .combo-box {
            -fx-background-color: #FFFFFF;
            -fx-text-fill: #333333;
            -fx-border-color: #E2E8F0;
            -fx-border-radius: 7;
            -fx-background-radius: 7;
            -fx-padding: 8 12 8 12;
            -fx-font-size: 13px;
            -fx-prompt-text-fill: #AAAAAA;
        }

        .text-field:focused, .text-area:focused, .combo-box:focused {
            -fx-border-color: #C4A8F0;
            -fx-effect: dropshadow(gaussian, #C4A8F030, 6, 0, 0, 0);
        }

        .text-area .content {
            -fx-background-color: #FFFFFF;
        }

        /* ---- COMBO BOX ---- */
        .combo-box .list-cell {
            -fx-background-color: #FFFFFF;
            -fx-text-fill: #333333;
        }

        .combo-box-popup .list-view {
            -fx-background-color: #FFFFFF;
            -fx-border-color: #E2E8F0;
        }

        .combo-box-popup .list-cell:hover {
            -fx-background-color: #EAF4FF;
        }

        /* ---- SCROLL BAR ---- */
        .scroll-bar {
            -fx-background-color: #F8F9FA;
        }

        .scroll-bar .thumb {
            -fx-background-color: #D1E3F8;
            -fx-background-radius: 4;
        }

        .scroll-bar .thumb:hover {
            -fx-background-color: #C4A8F0;
        }

        /* ---- SEPARATOR ---- */
        .separator .line {
            -fx-border-color: #E2E8F0;
        }

        /* ---- TABLE VIEW ---- */
        .table-view {
            -fx-background-color: #FFFFFF;
            -fx-border-color: #E2E8F0;
        }

        .table-view .column-header {
            -fx-background-color: #EAF4FF;
            -fx-text-fill: #5B21B6;
            -fx-font-weight: bold;
        }

        .table-row-cell {
            -fx-background-color: #FFFFFF;
            -fx-text-fill: #333333;
        }

        .table-row-cell:odd {
            -fx-background-color: #FAFCFF;
        }

        .table-row-cell:selected {
            -fx-background-color: #EAF4FF;
            -fx-text-fill: #333333;
        }

        /* ---- BADGE ---- */
        .badge {
            -fx-background-color: #EAF4FF;
            -fx-text-fill: #5B21B6;
            -fx-border-color: #C4A8F0;
            -fx-border-radius: 20;
            -fx-background-radius: 20;
            -fx-padding: 3 10 3 10;
            -fx-font-size: 11px;
        }

        /* ---- SCROLL PANE ---- */
        .scroll-pane {
            -fx-background-color: transparent;
            -fx-background: transparent;
        }

        .scroll-pane > .viewport {
            -fx-background-color: transparent;
        }
        """;

    /**
     * Apply the global light museum theme to a scene.
     * Writes CSS to a temp file and loads via file:// URL (JavaFX requirement).
     * Falls back to inline root style if temp-file write fails.
     */
    public static void applyTheme(Scene scene) {
        try {
            java.io.File tmp = java.io.File.createTempFile("museum_theme_", ".css");
            tmp.deleteOnExit();
            try (java.io.PrintWriter pw = new java.io.PrintWriter(tmp, java.nio.charset.StandardCharsets.UTF_8)) {
                pw.print(GLOBAL_CSS);
            }
            scene.getStylesheets().add(tmp.toURI().toString());
        } catch (Exception e) {
            scene.getRoot().setStyle("-fx-background-color: #F8F9FA;");
        }
    }
}
