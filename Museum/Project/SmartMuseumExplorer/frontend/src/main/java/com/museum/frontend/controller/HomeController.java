package com.museum.frontend.controller;

import com.museum.frontend.MainApp;
import com.museum.frontend.util.MusicButtonFactory;
import com.museum.frontend.util.MusicPlayer;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.net.URL;

/**
 * Home Screen — Main navigation hub.
 * Vintage / antique museum theme with Cinzel / Playfair Display typography.
 */
public class HomeController {

    // MODIFICATION: Background and text colors updated to light pastel palette (was dark brown/parchment theme)
    private static String BG_PARCHMENT() { return com.museum.frontend.util.ThemeManager.bgPrimary(); }
    private static String BG_CARD() { return com.museum.frontend.util.ThemeManager.bgCard(); }
    private static String BG_CARD_HOVER() { return com.museum.frontend.util.ThemeManager.bgCardHover(); }
    private static String GOLD() { return com.museum.frontend.util.ThemeManager.accent(); }
    private static String GOLD_LIGHT() { return com.museum.frontend.util.ThemeManager.accentLight(); }
    private static String SEPIA_DARK() { return com.museum.frontend.util.ThemeManager.textMuted(); }
    private static String TEXT_CREAM() { return com.museum.frontend.util.ThemeManager.textPrimary(); }
    private static String TEXT_MUTED() { return com.museum.frontend.util.ThemeManager.textMuted(); }
    private static String BORDER_GOLD() { return com.museum.frontend.util.ThemeManager.borderColor(); }

    public static void show() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + BG_PARCHMENT() + ";");

        // ── Top bar ───────────────────────────────────────────────────────────
        root.setTop(buildTopBar());

        // ── Scrollable body ───────────────────────────────────────────────────
        VBox body = new VBox(0);
        body.setStyle("-fx-background-color: " + BG_PARCHMENT() + ";");
        body.getChildren().addAll(
            buildHeroHeader(),
            buildImageGallery(),   // ── ADDED: 2×2 museum photo grid ──
            buildNavCards(),
            buildStatsRow(),
            buildFooter()
        );

        javafx.scene.control.ScrollPane scroll = new javafx.scene.control.ScrollPane(body);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background-color: " + BG_PARCHMENT() + "; -fx-background: " + BG_PARCHMENT() + ";");
        root.setCenter(scroll);

        Scene scene = new Scene(root, 1200, 800);
        MainApp.primaryStage.setScene(scene);
        com.museum.frontend.util.ThemeManager.applyTheme(scene);

        FadeTransition ft = new FadeTransition(Duration.millis(600), body);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }

    // ── 2×2 IMAGE GALLERY ────────────────────────────────────────────────────
    /**
     * Builds a centred 2-column × 2-row grid of museum photos.
     *
     * Image order (matches upload order, never shuffled):
     *   img1.jpg → top-left     (museum courtyard)
     *   img2.jpg → top-right    (dinosaur skeletons)
     *   img3.jpg → bottom-left  (elephant hall)
     *   img4.jpg → bottom-right (Indian sculpture gallery)
     *
     * Images are loaded from: src/main/resources/images/
     * Classpath path used at runtime: /images/img1.jpg … img4.jpg
     */
    private static VBox buildImageGallery() {
        // ── Section wrapper ───────────────────────────────────────────────────
        VBox section = new VBox(20);
        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(40, 40, 40, 40));
        section.setStyle("-fx-background-color: " + BG_PARCHMENT() + ";");

        // ── Section heading ───────────────────────────────────────────────────
        Label heading = new Label("Museum Highlights");
        heading.setStyle(
            "-fx-text-fill: " + GOLD() + "; -fx-font-size: 22px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        Label subHeading = new Label("A glimpse into our world-class collection");
        subHeading.setStyle(
            "-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 13px; -fx-font-style: italic;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        // ── Image filenames in exact display order ────────────────────────────
        // Order is fixed: top-left, top-right, bottom-left, bottom-right
        String[] imagePaths = {
            "/images/img1.jpg",   // Image 1 → top-left     (museum courtyard)
            "/images/img2.jpg",   // Image 2 → top-right    (dinosaur skeletons)
            "/images/img3.jpg",   // Image 3 → bottom-left  (elephant hall)
            "/images/img4.jpg"    // Image 4 → bottom-right (sculpture gallery)
        };

        String[] imageCaptions = {
            "Museum Courtyard",
            "Dinosaur Gallery",
            "Natural History Hall",
            "Sculpture Gallery"
        };

        // ── 2×2 GridPane ─────────────────────────────────────────────────────
        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(20);   // horizontal gap between columns
        grid.setVgap(20);   // vertical gap between rows
        grid.setAlignment(Pos.CENTER);

        // Each image cell: 380 × 240 px, rounded corners, soft shadow
        final double IMG_W = 380;
        final double IMG_H = 240;
        final double RADIUS = 12;

        for (int i = 0; i < 4; i++) {
            final int col = i % 2;   // 0=left,  1=right
            final int row = i / 2;   // 0=top,   1=bottom

            // ── Load image from classpath ─────────────────────────────────────
            ImageView iv = new ImageView();
            iv.setFitWidth(IMG_W);
            iv.setFitHeight(IMG_H);
            iv.setPreserveRatio(false);  // fill the fixed cell exactly
            iv.setSmooth(true);

            URL resource = HomeController.class.getResource(imagePaths[i]);
            if (resource != null) {
                try {
                    // Load at 2× display size (760×480) so the image stays sharp
                    // even on HiDPI / Retina screens. JavaFX downscales smoothly.
                    Image img = new Image(resource.toExternalForm(),
                                         IMG_W * 2, IMG_H * 2, false, true, true);
                    iv.setImage(img);
                } catch (Exception ex) {
                    System.err.println("[HomeController] Could not load " + imagePaths[i]
                                       + ": " + ex.getMessage());
                }
            } else {
                System.err.println("[HomeController] Resource not found: " + imagePaths[i]
                                   + "  — place images at src/main/resources/images/");
            }

            // ── Clip to rounded rectangle ─────────────────────────────────────
            Rectangle clip = new Rectangle(IMG_W, IMG_H);
            clip.setArcWidth(RADIUS * 2);
            clip.setArcHeight(RADIUS * 2);
            iv.setClip(clip);

            // ── Caption label ─────────────────────────────────────────────────
            Label caption = new Label(imageCaptions[i]);
            caption.setStyle(
                "-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 11px;" +
                "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif; -fx-font-style: italic;"
            );
            caption.setAlignment(Pos.CENTER);

            // ── Card wrapper (image + caption, with shadow) ───────────────────
            VBox card = new VBox(8);
            card.setAlignment(Pos.CENTER);
            card.setStyle(
                "-fx-background-color: " + com.museum.frontend.util.ThemeManager.btnText() + ";" +
                "-fx-background-radius: " + RADIUS + ";" +
                "-fx-border-color: " + com.museum.frontend.util.ThemeManager.bgCard() + "-hover;" +
                "-fx-border-radius: " + RADIUS + ";" +
                "-fx-border-width: 1;" +
                "-fx-padding: 0 0 10 0;" +
                "-fx-effect: dropshadow(gaussian, #00000018, 12, 0, 0, 4);"
            );

            // Clip the card itself too so the image doesn't bleed over rounded corners
            Rectangle cardClip = new Rectangle(IMG_W + 2, IMG_H + 30);
            cardClip.setArcWidth(RADIUS * 2);
            cardClip.setArcHeight(RADIUS * 2);

            card.getChildren().addAll(iv, caption);

            // ── Subtle hover lift effect ──────────────────────────────────────
            card.setOnMouseEntered(e -> card.setStyle(
                "-fx-background-color: " + com.museum.frontend.util.ThemeManager.btnText() + ";" +
                "-fx-background-radius: " + RADIUS + ";" +
                "-fx-border-color: #C4A8F0;" +
                "-fx-border-radius: " + RADIUS + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-padding: 0 0 10 0;" +
                "-fx-effect: dropshadow(gaussian, #C4A8F040, 18, 0.15, 0, 6);"
            ));
            card.setOnMouseExited(e -> card.setStyle(
                "-fx-background-color: " + com.museum.frontend.util.ThemeManager.btnText() + ";" +
                "-fx-background-radius: " + RADIUS + ";" +
                "-fx-border-color: " + com.museum.frontend.util.ThemeManager.bgCard() + "-hover;" +
                "-fx-border-radius: " + RADIUS + ";" +
                "-fx-border-width: 1;" +
                "-fx-padding: 0 0 10 0;" +
                "-fx-effect: dropshadow(gaussian, #00000018, 12, 0, 0, 4);"
            ));

            // Place into grid at correct position (col, row)
            grid.add(card, col, row);
        }

        section.getChildren().addAll(heading, subHeading, grid);
        return section;
    }

    // ── TOP BAR ───────────────────────────────────────────────────────────────
    private static HBox buildTopBar() {
        HBox bar = new HBox(16);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.bgNav() + ";" +
            "-fx-border-color: " + com.museum.frontend.util.ThemeManager.bgCard() + "; -fx-border-width: 0 0 1 0;" +
            "-fx-padding: 12 28 12 28;"
        );

        Button welcomeBtn = new Button("← Welcome");
        welcomeBtn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: " + TEXT_MUTED() + ";" +
            "-fx-border-color: " + BORDER_GOLD() + "; -fx-border-radius: 4; -fx-background-radius: 4;" +
            "-fx-padding: 7 16 7 16; -fx-font-size: 12px; -fx-cursor: hand;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        welcomeBtn.setOnAction(e -> WelcomeController.show());

        Label logo = new Label("🏛  SMART MUSEUM EXPLORER");
        logo.setStyle(
            "-fx-text-fill: " + GOLD() + "; -fx-font-size: 18px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button feedbackBtn = new Button("✍  Reviews");
        feedbackBtn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: " + TEXT_MUTED() + ";" +
            "-fx-border-color: " + BORDER_GOLD() + "; -fx-border-radius: 4; -fx-background-radius: 4;" +
            "-fx-padding: 7 16 7 16; -fx-font-size: 12px; -fx-cursor: hand;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        feedbackBtn.setOnAction(e -> FeedbackController.show());

        bar.getChildren().addAll(welcomeBtn, logo, spacer, feedbackBtn,
                new Label("  "), MusicButtonFactory.create());
        return bar;
    }

    // ── HERO HEADER ───────────────────────────────────────────────────────────
    private static VBox buildHeroHeader() {
        VBox hero = new VBox(16);
        hero.setAlignment(Pos.CENTER);
        hero.setPadding(new Insets(60, 40, 50, 40));
        hero.setStyle(
            "-fx-background-color: linear-gradient(from 0% 0% to 0% 100%, " + com.museum.frontend.util.ThemeManager.accentLight() + " 0%, " + BG_PARCHMENT() + " 100%);"
        );

        Label iconLbl = new Label("🏛");
        iconLbl.setStyle("-fx-font-size: 54px;");

        Label titleLbl = new Label("SMART MUSEUM EXPLORER");
        titleLbl.setStyle(
            "-fx-text-fill: " + GOLD() + "; -fx-font-size: 36px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Cinzel', 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;" +
            "-fx-effect: dropshadow(gaussian, #38BDF8, 18, 0.05, 0, 0);"
        );

        Label subtitleLbl = new Label("India's Heritage — Digitally Preserved");
        subtitleLbl.setStyle(
            "-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 15px; -fx-font-style: italic;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        Label sep = new Label("◆ ─────────────────────────── ◆");
        sep.setStyle("-fx-text-fill: " + BORDER_GOLD() + "; -fx-font-size: 13px;");

        hero.getChildren().addAll(iconLbl, titleLbl, subtitleLbl, sep);
        return hero;
    }

    // ── 3 NAV CARDS ───────────────────────────────────────────────────────────
    private static VBox buildNavCards() {
        VBox section = new VBox(24);
        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(10, 40, 50, 40));
        section.setStyle("-fx-background-color: " + BG_PARCHMENT() + ";");

        Label sectionTitle = new Label("Navigate the Museum");
        sectionTitle.setStyle(
            "-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 13px; -fx-letter-spacing: 3;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        HBox navRow = new HBox(30);
        navRow.setAlignment(Pos.CENTER);

        navRow.getChildren().addAll(
            createNavCard("🗿", "Artifacts",
                "Browse our collection of\n40+ historical artifacts",
                GOLD(),
                () -> GalleryController.show(null, null)),
            createNavCard("📂", "Browse",
                "Filter by Sculptures, Coins,\nInscriptions & more",
                "#7C6B3A",
                () -> CategoriesController.show()),
            createNavCard("🔐", "Admin Panel",
                "Add, edit, or remove\nartifact records",
                SEPIA_DARK(),
                () -> AdminController.show())
        );

        section.getChildren().addAll(sectionTitle, navRow);
        return section;
    }

    private static VBox createNavCard(String emoji, String title, String desc,
                                       String accentColor, Runnable action) {
        VBox card = new VBox(16);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(38, 28, 38, 28));
        card.setMinWidth(240);
        card.setMaxWidth(260);
        card.setStyle(
            "-fx-background-color: " + BG_CARD() + ";" +
            "-fx-background-radius: 4;" +
            "-fx-border-color: " + com.museum.frontend.util.ThemeManager.bgCard() + "-hover;" +
            "-fx-border-radius: 4;" +
            "-fx-border-width: 1;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, #00000018, 10, 0, 0, 3);"
        );

        Label topOrnament = new Label("── ◆ ──");
        topOrnament.setStyle("-fx-text-fill: " + BORDER_GOLD() + "; -fx-font-size: 10px;");

        Label emojiLbl = new Label(emoji);
        emojiLbl.setStyle("-fx-font-size: 40px;");

        Label titleLbl = new Label(title);
        titleLbl.setStyle(
            "-fx-text-fill: " + accentColor + "; -fx-font-size: 18px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Cinzel', 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        Label descLbl = new Label(desc);
        descLbl.setStyle(
            "-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 12px; -fx-text-alignment: center;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        descLbl.setAlignment(Pos.CENTER);
        descLbl.setWrapText(true);

        Button goBtn = new Button("Open →");
        goBtn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: " + accentColor + ";" +
            "-fx-border-color: " + accentColor + "88; -fx-border-radius: 3; -fx-background-radius: 3;" +
            "-fx-padding: 8 20 8 20; -fx-cursor: hand; -fx-font-size: 12px;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        card.getChildren().addAll(topOrnament, emojiLbl, titleLbl, descLbl, goBtn);

        String defaultStyle = card.getStyle();
        card.setOnMouseEntered(e -> {
            card.setStyle(
                "-fx-background-color: " + BG_CARD_HOVER() + ";" +
                "-fx-background-radius: 4;" +
                "-fx-border-color: " + accentColor + ";" +
                "-fx-border-radius: 4;" +
                "-fx-border-width: 1.5;" +
                "-fx-cursor: hand;" +
                "-fx-effect: dropshadow(gaussian, " + accentColor + "55, 20, 0.2, 0, 0);"
            );
            goBtn.setStyle(
                "-fx-background-color: " + com.museum.frontend.util.ThemeManager.btnBg() + "; -fx-text-fill: " + com.museum.frontend.util.ThemeManager.btnText() + ";" +
                "-fx-border-color: " + accentColor + "; -fx-border-radius: 3; -fx-background-radius: 3;" +
                "-fx-padding: 8 20 8 20; -fx-cursor: hand; -fx-font-size: 12px;" +
                "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
            );
            ScaleTransition st = new ScaleTransition(Duration.millis(180), card);
            st.setToX(1.03); st.setToY(1.03);
            st.play();
        });
        card.setOnMouseExited(e -> {
            card.setStyle(defaultStyle);
            goBtn.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: " + accentColor + ";" +
                "-fx-border-color: " + accentColor + "88; -fx-border-radius: 3; -fx-background-radius: 3;" +
                "-fx-padding: 8 20 8 20; -fx-cursor: hand; -fx-font-size: 12px;" +
                "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
            );
            ScaleTransition st = new ScaleTransition(Duration.millis(180), card);
            st.setToX(1.0); st.setToY(1.0);
            st.play();
        });
        card.setOnMouseClicked(e -> action.run());
        goBtn.setOnAction(e -> action.run());

        return card;
    }

    // ── STATS ROW ─────────────────────────────────────────────────────────────
    private static HBox buildStatsRow() {
        HBox row = new HBox(50);
        row.setAlignment(Pos.CENTER);
        row.setPadding(new Insets(30, 40, 30, 40));
        row.setStyle("-fx-background-color: " + com.museum.frontend.util.ThemeManager.accentLight() + "; -fx-border-color: " + com.museum.frontend.util.ThemeManager.bgCard() + "; -fx-border-width: 1 0 1 0;");

        row.getChildren().addAll(
            createStat("40+",   "Artifacts"),
            createStatDivider(),
            createStat("6",     "Categories"),
            createStatDivider(),
            createStat("10",    "Dynasties"),
            createStatDivider(),
            createStat("10",    "Regions"),
            createStatDivider(),
            createStat("4500+", "Years of History")
        );
        return row;
    }

    private static Label createStatDivider() {
        Label l = new Label("◆");
        l.setStyle("-fx-text-fill: " + BORDER_GOLD() + "; -fx-font-size: 10px;");
        return l;
    }

    private static VBox createStat(String number, String label) {
        VBox stat = new VBox(4);
        stat.setAlignment(Pos.CENTER);
        Label numLbl = new Label(number);
        numLbl.setStyle(
            "-fx-text-fill: " + GOLD() + "; -fx-font-size: 26px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        Label lblLbl = new Label(label);
        lblLbl.setStyle("-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 11px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        stat.getChildren().addAll(numLbl, lblLbl);
        return stat;
    }

    // ── FOOTER ────────────────────────────────────────────────────────────────
    private static HBox buildFooter() {
        HBox footer = new HBox(0);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(28, 50, 28, 50));
        footer.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.bgNav() + ";" +
            "-fx-border-color: " + com.museum.frontend.util.ThemeManager.bgCard() + "; -fx-border-width: 2 0 0 0;"
        );

        VBox leftBox = new VBox(6);
        leftBox.setAlignment(Pos.CENTER_LEFT);
        Label footerLogo = new Label("🏛  SMART MUSEUM EXPLORER");
        footerLogo.setStyle("-fx-text-fill: " + GOLD() + "; -fx-font-size: 15px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        Label tagline = new Label("India's Heritage — Digitally Preserved");
        tagline.setStyle("-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 11px; -fx-font-style: italic; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        leftBox.getChildren().addAll(footerLogo, tagline);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        VBox contactBox = new VBox(6);
        contactBox.setAlignment(Pos.CENTER);
        Label contactTitle = new Label("Contact Us");
        contactTitle.setStyle("-fx-text-fill: " + GOLD() + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        Label email = new Label("📧  museum@smartmuseum.in");
        email.setStyle("-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 11px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        Label phone = new Label("📞  +91 11 2301 9272");
        phone.setStyle("-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 11px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        Label address = new Label("📍  Janpath, New Delhi – 110001");
        address.setStyle("-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 11px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        contactBox.getChildren().addAll(contactTitle, email, phone, address);

        Region spacer2 = new Region();
        HBox.setHgrow(spacer2, Priority.ALWAYS);

        VBox hoursBox = new VBox(6);
        hoursBox.setAlignment(Pos.CENTER_RIGHT);
        Label hoursTitle = new Label("Opening Hours");
        hoursTitle.setStyle("-fx-text-fill: " + GOLD() + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        Label hours1 = new Label("Tue – Sun:  10:00 AM – 6:00 PM");
        hours1.setStyle("-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 11px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        Label hours2 = new Label("Monday:  Closed");
        hours2.setStyle("-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 11px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        Label copyright = new Label("© 2025 Smart Museum Explorer");
        copyright.setStyle("-fx-text-fill: " + BORDER_GOLD() + "; -fx-font-size: 10px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        hoursBox.getChildren().addAll(hoursTitle, hours1, hours2, copyright);

        footer.getChildren().addAll(leftBox, spacer, contactBox, spacer2, hoursBox);
        return footer;
    }
}
