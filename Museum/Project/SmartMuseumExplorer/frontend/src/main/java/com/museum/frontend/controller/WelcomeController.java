package com.museum.frontend.controller;

import com.museum.frontend.MainApp;
import com.museum.frontend.util.MusicButtonFactory;
import com.museum.frontend.util.MusicPlayer;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.List;

/**
 * Welcome Screen Controller — Vintage / Antique Museum Theme
 * Features: Hero image slider, 3 nav panels, footer, music toggle
 */
public class WelcomeController {

    // ── Vintage colour palette ────────────────────────────────────────────────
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

    // ── UPDATED: Slider images — 5 local files loaded from classpath ─────────
    // Order is fixed and must not change: img1 → img2 → img3 → img4 → img5 → (loop)
    // Files must exist at: src/main/resources/images/img1.jpg … img5.jpg
    private static final String[] HERO_IMAGES = {
        "/images/img1.jpg",   // Slide 1 — museum courtyard
        "/images/img2.jpg",   // Slide 2 — dinosaur skeletons
        "/images/img3.jpg",   // Slide 3 — elephant hall
        "/images/img4.jpg",   // Slide 4 — sculpture gallery
        "/images/img5.jpg"    // Slide 5 — museum exterior (newly added)
    };

    private static final String[] HERO_CAPTIONS = {
        "Museum Courtyard",
        "Dinosaur Gallery",
        "Natural History Hall",
        "Sculpture Gallery",
        "Museum Exterior"
    };

    // ── Slider state ──────────────────────────────────────────────────────────
    private static int currentSlide = 0;
    private static Timeline sliderTimeline;

    // ── Music state — delegated to MusicPlayer singleton ─────────────────────
    // musicOn mirrors MusicPlayer.getInstance().isPlaying() for button label sync

    public static void show() {
        if (sliderTimeline != null) {
            sliderTimeline.stop();
            sliderTimeline = null;
        }

        // ── Root ─────────────────────────────────────────────────────────────
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + BG_PARCHMENT() + ";");

        // ── Top nav bar ───────────────────────────────────────────────────────
        root.setTop(buildTopBar());

        // ── Scrollable content ────────────────────────────────────────────────
        VBox content = new VBox(0);
        content.setStyle("-fx-background-color: " + BG_PARCHMENT() + ";");

        content.getChildren().addAll(
            buildHeroSlider(),
            buildPanelSection(),
            buildFeedbackPreviewSection(),
            buildFooter()
        );

        javafx.scene.control.ScrollPane scroll = new javafx.scene.control.ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background-color: " + BG_PARCHMENT() + "; -fx-background: " + BG_PARCHMENT() + ";");

        root.setCenter(scroll);

        Scene scene = new Scene(root, 1200, 800);
        MainApp.primaryStage.setScene(scene);
        com.museum.frontend.util.ThemeManager.applyTheme(scene);

        // ── Fade-in entrance ──────────────────────────────────────────────────
        FadeTransition ft = new FadeTransition(Duration.millis(900), content);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }

    // ── TOP NAV BAR ───────────────────────────────────────────────────────────
    private static HBox buildTopBar() {
        HBox bar = new HBox(0);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.bgNav() + ";" +
            "-fx-border-color: " + com.museum.frontend.util.ThemeManager.bgCard() + "; -fx-border-width: 0 0 1 0;" +
            "-fx-padding: 10 28 10 28;"
        );

        Label logo = new Label("🏛  SMART MUSEUM EXPLORER");
        logo.setStyle(
            "-fx-text-fill: " + GOLD() + "; -fx-font-size: 20px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button enterBtn = new Button("Enter Museum →");
        enterBtn.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.btnBg() + "; -fx-text-fill: " + com.museum.frontend.util.ThemeManager.btnText() + "; -fx-font-weight: bold;" +
            "-fx-font-size: 13px; -fx-padding: 8 22 8 22; -fx-background-radius: 6;" +
            "-fx-cursor: hand; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        enterBtn.setOnAction(e -> HomeController.show());
        enterBtn.setOnMouseEntered(e -> enterBtn.setStyle(
            "-fx-background-color: #E0D4FF; -fx-text-fill: " + com.museum.frontend.util.ThemeManager.btnText() + "; -fx-font-weight: bold;" +
            "-fx-font-size: 13px; -fx-padding: 8 22 8 22; -fx-background-radius: 6;" +
            "-fx-cursor: hand; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;" +
            "-fx-effect: dropshadow(gaussian, " + GOLD() + "88, 14, 0.2, 0, 0);"
        ));
        enterBtn.setOnMouseExited(e -> enterBtn.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.btnBg() + "; -fx-text-fill: " + com.museum.frontend.util.ThemeManager.btnText() + "; -fx-font-weight: bold;" +
            "-fx-font-size: 13px; -fx-padding: 8 22 8 22; -fx-background-radius: 6;" +
            "-fx-cursor: hand; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        ));

        // Theme toggle button
        Button themeBtn = new Button(com.museum.frontend.util.ThemeManager.isDarkMode() ? "☀️ Light Mode" : "🌙 Dark Mode");
        themeBtn.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.bgCard() + "; -fx-text-fill: " + TEXT_MUTED() + ";" +
            "-fx-border-color: " + BORDER_GOLD() + "; -fx-border-radius: 20; -fx-background-radius: 20;" +
            "-fx-padding: 6 16 6 16; -fx-font-size: 12px; -fx-cursor: hand;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        themeBtn.setOnAction(e -> {
            com.museum.frontend.util.ThemeManager.toggle();
            WelcomeController.show();
        });

        bar.getChildren().addAll(logo, spacer, MusicButtonFactory.create(),
                new Label("  "), themeBtn, new Label("  "), enterBtn);
        return bar;
    }


    // ── HERO SLIDER ───────────────────────────────────────────────────────────
    private static StackPane buildHeroSlider() {
        StackPane sliderRoot = new StackPane();
        sliderRoot.setMinHeight(480);
        sliderRoot.setMaxHeight(480);
        sliderRoot.setStyle("-fx-background-color: " + com.museum.frontend.util.ThemeManager.bgNav() + ";");

        // Image pane
        StackPane imgPane = new StackPane();
        imgPane.setMinHeight(480);
        imgPane.setMaxHeight(480);

        ImageView imgView = new ImageView();
        imgView.setFitWidth(1200);
        imgView.setFitHeight(480);
        imgView.setPreserveRatio(false);
        imgView.setSmooth(true);

        // Sepia + slight grain using ColorAdjust
        ColorAdjust sepia = new ColorAdjust();
        sepia.setSaturation(-0.55);
        sepia.setHue(0.05);
        sepia.setBrightness(-0.12);
        

        // Gradient overlay (dark vignette)
        Region overlay = new Region();
        overlay.setMinSize(1200, 480);
        overlay.setStyle(
            "-fx-background-color: linear-gradient(" +
            "from 0% 0% to 0% 100%," +
            "" + com.museum.frontend.util.ThemeManager.bgNav() + "66 0%," +
            "transparent 40%," +
            "transparent 60%," +
            "" + com.museum.frontend.util.ThemeManager.bgNav() + "cc 100%);"
        );

        // Caption area
        VBox captionBox = new VBox(10);
        captionBox.setAlignment(Pos.BOTTOM_CENTER);
        captionBox.setPadding(new Insets(0, 0, 60, 0));
        StackPane.setAlignment(captionBox, Pos.BOTTOM_CENTER);

        Label ornament = new Label("◆ ──────── ◆ ──────── ◆");
        ornament.setStyle("-fx-text-fill: " + GOLD() + "aa; -fx-font-size: 13px;");

        Label heroTitle = new Label("SMART MUSEUM EXPLORER");
        heroTitle.setStyle(
            "-fx-text-fill: " + TEXT_CREAM() + "; -fx-font-size: 42px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Cinzel', 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;" +
            "-fx-effect: dropshadow(gaussian, #00000022, 18, 0, 0, 3);"
        );

        Label heroSubtitle = new Label("India's Heritage — Digitally Preserved");
        heroSubtitle.setStyle(
            "-fx-text-fill: " + GOLD_LIGHT() + "; -fx-font-size: 16px;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;" +
            "-fx-effect: dropshadow(gaussian, #00000018, 8, 0, 0, 2);"
        );

        Label captionLbl = new Label(HERO_CAPTIONS[0]);
        captionLbl.setStyle(
            "-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 12px; -fx-font-style: italic;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        captionBox.getChildren().addAll(ornament, heroTitle, heroSubtitle, captionLbl);

        // Slide indicator dots
        HBox dotsBox = new HBox(8);
        dotsBox.setAlignment(Pos.BOTTOM_CENTER);
        dotsBox.setPadding(new Insets(0, 0, 18, 0));
        StackPane.setAlignment(dotsBox, Pos.BOTTOM_CENTER);

        Label[] dots = new Label[HERO_IMAGES.length];
        for (int i = 0; i < HERO_IMAGES.length; i++) {
            final int idx = i;
            Label dot = new Label("●");
            dot.setStyle(i == 0
                ? "-fx-text-fill: " + GOLD() + "; -fx-font-size: 10px; -fx-cursor: hand;"
                : "-fx-text-fill: " + SEPIA_DARK() + "; -fx-font-size: 10px; -fx-cursor: hand;"
            );
            dot.setOnMouseClicked(e -> goToSlide(idx, imgView, captionLbl, dots));
            dots[i] = dot;
        }
        dotsBox.getChildren().addAll(dots);

        // Navigation arrows
        Button prevBtn = buildArrowBtn("‹");
        Button nextBtn = buildArrowBtn("›");
        StackPane.setAlignment(prevBtn, Pos.CENTER_LEFT);
        StackPane.setAlignment(nextBtn, Pos.CENTER_RIGHT);
        StackPane.setMargin(prevBtn, new Insets(0, 0, 0, 20));
        StackPane.setMargin(nextBtn, new Insets(0, 20, 0, 0));

        prevBtn.setOnAction(e -> {
            int next = (currentSlide - 1 + HERO_IMAGES.length) % HERO_IMAGES.length;
            goToSlide(next, imgView, captionLbl, dots);
        });
        nextBtn.setOnAction(e -> {
            int next = (currentSlide + 1) % HERO_IMAGES.length;
            goToSlide(next, imgView, captionLbl, dots);
        });

        imgPane.getChildren().addAll(imgView, overlay, captionBox, dotsBox, prevBtn, nextBtn);
        sliderRoot.getChildren().add(imgPane);

        // Load first image async
        loadSlideImage(0, imgView, captionLbl, dots);

        // Auto-advance every 4 seconds
        sliderTimeline = new Timeline(new KeyFrame(Duration.seconds(4.5), e -> {
            int next = (currentSlide + 1) % HERO_IMAGES.length;
            goToSlide(next, imgView, captionLbl, dots);
        }));
        sliderTimeline.setCycleCount(Timeline.INDEFINITE);
        sliderTimeline.play();

        // Hover zoom animation
        imgView.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(400), imgView);
            st.setToX(1.04); st.setToY(1.04);
            st.play();
        });
        imgView.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(400), imgView);
            st.setToX(1.0); st.setToY(1.0);
            st.play();
        });

        return sliderRoot;
    }

    private static Button buildArrowBtn(String symbol) {
        Button btn = new Button(symbol);
        btn.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.bgPrimary() + "aa; -fx-text-fill: " + GOLD() + ";" +
            "-fx-font-size: 28px; -fx-background-radius: 50%; -fx-min-width: 48px;" +
            "-fx-min-height: 48px; -fx-cursor: hand; -fx-border-color: " + BORDER_GOLD() + "88;" +
            "-fx-border-radius: 50%;"
        );
        btn.setOnMouseEntered(e -> btn.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.btnBg() + "; -fx-text-fill: " + com.museum.frontend.util.ThemeManager.btnText() + ";" +
            "-fx-font-size: 28px; -fx-background-radius: 50%; -fx-min-width: 48px;" +
            "-fx-min-height: 48px; -fx-cursor: hand; -fx-border-color: " + BORDER_GOLD() + ";" +
            "-fx-border-radius: 50%;"
        ));
        btn.setOnMouseExited(e -> btn.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.bgPrimary() + "aa; -fx-text-fill: " + GOLD() + ";" +
            "-fx-font-size: 28px; -fx-background-radius: 50%; -fx-min-width: 48px;" +
            "-fx-min-height: 48px; -fx-cursor: hand; -fx-border-color: " + BORDER_GOLD() + "88;" +
            "-fx-border-radius: 50%;"
        ));
        return btn;
    }

    private static void goToSlide(int idx, ImageView iv, Label caption, Label[] dots) {
        currentSlide = idx;
        FadeTransition ft = new FadeTransition(Duration.millis(350), iv);
        ft.setFromValue(1); ft.setToValue(0);
        ft.setOnFinished(e -> {
            loadSlideImage(idx, iv, caption, dots);
            FadeTransition fadeIn = new FadeTransition(Duration.millis(500), iv);
            fadeIn.setFromValue(0); fadeIn.setToValue(1);
            fadeIn.play();
        });
        ft.play();
    }

    private static void loadSlideImage(int idx, ImageView iv, Label caption, Label[] dots) {
        Platform.runLater(() -> {
            // UPDATED: load from classpath using getResource() instead of direct URL.
            // HERO_IMAGES[idx] is a classpath path like "/images/img1.jpg".
            // This works correctly from both the IDE and a packaged JAR.
            try {
                java.net.URL resource = WelcomeController.class.getResource(HERO_IMAGES[idx]);
                if (resource != null) {
                    // Load at native 1400×800 — images are pre-sized to this resolution.
                    // smooth=true ensures bilinear interpolation when JavaFX scales to viewport.
                    Image img = new Image(resource.toExternalForm(), 1400, 800, false, true, true);
                    iv.setImage(img);
                } else {
                    System.err.println("[WelcomeController] Slide image not found: " + HERO_IMAGES[idx]
                        + "  — ensure it exists at src/main/resources" + HERO_IMAGES[idx]);
                }
            } catch (Exception e) {
                System.err.println("[WelcomeController] Failed to load slide " + idx + ": " + e.getMessage());
            }
            caption.setText(HERO_CAPTIONS[idx]);
            for (int i = 0; i < dots.length; i++) {
                dots[i].setStyle(i == idx
                    ? "-fx-text-fill: " + GOLD() + "; -fx-font-size: 10px; -fx-cursor: hand;"
                    : "-fx-text-fill: " + SEPIA_DARK() + "; -fx-font-size: 10px; -fx-cursor: hand;"
                );
            }
        });
    }

    // ── 3 NAVIGATION PANELS ───────────────────────────────────────────────────
    private static VBox buildPanelSection() {
        VBox section = new VBox(32);
        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(60, 40, 60, 40));
        section.setStyle("-fx-background-color: " + BG_PARCHMENT() + ";");

        // Section heading
        VBox headingBox = new VBox(10);
        headingBox.setAlignment(Pos.CENTER);

        Label sectionTitle = new Label("Explore the Collection");
        sectionTitle.setStyle(
            "-fx-text-fill: " + GOLD() + "; -fx-font-size: 30px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Cinzel', 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        Label sectionSub = new Label("Journey through centuries of Indian heritage");
        sectionSub.setStyle(
            "-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 14px; -fx-font-style: italic;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        Label divider = new Label("━━━━━━━  ◆  ━━━━━━━");
        divider.setStyle("-fx-text-fill: " + BORDER_GOLD() + "; -fx-font-size: 12px;");

        headingBox.getChildren().addAll(sectionTitle, sectionSub, divider);

        // 3 Cards row
        HBox cardsRow = new HBox(30);
        cardsRow.setAlignment(Pos.CENTER);

        VBox card1 = buildNavPanel(
            "🗿", "Artifacts",
            "Explore our curated collection of\n40+ historical artifacts spanning\ncenturies of Indian civilisation.",
            "Browse Collection",
            () -> GalleryController.show(null, null)
        );

        VBox card2 = buildNavPanel(
            "📂", "Browse",
            "Filter by categories, dynasties,\nregions and materials.\nDiscover India's artistic traditions.",
            "Browse Categories",
            () -> CategoriesController.show()
        );

        VBox card3 = buildNavPanel(
            "🔐", "Admin Panel",
            "Manage the museum archive.\nAdd, edit, or remove artifact\nrecords from the database.",
            "Open Admin Panel",
            () -> AdminController.show()
        );

        cardsRow.getChildren().addAll(card1, card2, card3);

        // Stats strip
        HBox statsStrip = buildStatsStrip();

        section.getChildren().addAll(headingBox, cardsRow, statsStrip);
        return section;
    }

    private static VBox buildNavPanel(String emoji, String title, String desc,
                                       String btnLabel, Runnable action) {
        VBox card = new VBox(18);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(36, 28, 36, 28));
        card.setMinWidth(280);
        card.setMaxWidth(300);
        card.setStyle(
            "-fx-background-color: " + BG_CARD() + ";" +
            "-fx-background-radius: 4;" +
            "-fx-border-color: " + com.museum.frontend.util.ThemeManager.bgCard() + "-hover;" +
            "-fx-border-radius: 4;" +
            "-fx-border-width: 1;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, #00000022, 12, 0, 0, 4);"
        );

        // Top ornament line
        Label topOrnament = new Label("── ◆ ──");
        topOrnament.setStyle("-fx-text-fill: " + BORDER_GOLD() + "; -fx-font-size: 11px;");

        Label emojiLbl = new Label(emoji);
        emojiLbl.setStyle("-fx-font-size: 44px;");

        Label titleLbl = new Label(title);
        titleLbl.setStyle(
            "-fx-text-fill: " + GOLD() + "; -fx-font-size: 20px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Cinzel', 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        Label descLbl = new Label(desc);
        descLbl.setStyle(
            "-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 12px; -fx-text-alignment: center;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif; -fx-line-spacing: 3;"
        );
        descLbl.setAlignment(Pos.CENTER);
        descLbl.setWrapText(true);

        Button btn = new Button(btnLabel);
        btn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: " + GOLD() + ";" +
            "-fx-border-color: " + BORDER_GOLD() + "; -fx-border-radius: 3; -fx-background-radius: 3;" +
            "-fx-padding: 9 22 9 22; -fx-font-size: 12px; -fx-cursor: hand;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        // Bottom ornament
        Label bottomOrnament = new Label("── ◆ ──");
        bottomOrnament.setStyle("-fx-text-fill: " + BORDER_GOLD() + "; -fx-font-size: 11px;");

        card.getChildren().addAll(topOrnament, emojiLbl, titleLbl, descLbl, btn, bottomOrnament);

        // Hover effect
        String defaultStyle = card.getStyle();
        card.setOnMouseEntered(e -> {
            card.setStyle(
                "-fx-background-color: " + BG_CARD_HOVER() + ";" +
                "-fx-background-radius: 4;" +
                "-fx-border-color: " + GOLD() + ";" +
                "-fx-border-radius: 4;" +
                "-fx-border-width: 1.5;" +
                "-fx-cursor: hand;" +
                "-fx-effect: dropshadow(gaussian, " + GOLD() + "55, 24, 0.25, 0, 0);"
            );
            btn.setStyle(
                "-fx-background-color: " + com.museum.frontend.util.ThemeManager.btnBg() + "; -fx-text-fill: " + com.museum.frontend.util.ThemeManager.btnText() + ";" +
                "-fx-border-color: " + GOLD() + "; -fx-border-radius: 3; -fx-background-radius: 3;" +
                "-fx-padding: 9 22 9 22; -fx-font-size: 12px; -fx-cursor: hand;" +
                "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
            );
            ScaleTransition st = new ScaleTransition(Duration.millis(200), card);
            st.setToX(1.03); st.setToY(1.03);
            st.play();
        });
        card.setOnMouseExited(e -> {
            card.setStyle(defaultStyle);
            btn.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: " + GOLD() + ";" +
                "-fx-border-color: " + BORDER_GOLD() + "; -fx-border-radius: 3; -fx-background-radius: 3;" +
                "-fx-padding: 9 22 9 22; -fx-font-size: 12px; -fx-cursor: hand;" +
                "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
            );
            ScaleTransition st = new ScaleTransition(Duration.millis(200), card);
            st.setToX(1.0); st.setToY(1.0);
            st.play();
        });
        card.setOnMouseClicked(e -> action.run());
        btn.setOnAction(e -> action.run());

        return card;
    }

    private static HBox buildStatsStrip() {
        HBox strip = new HBox(60);
        strip.setAlignment(Pos.CENTER);
        strip.setPadding(new Insets(28, 0, 0, 0));
        strip.getChildren().addAll(
            buildStat("40+", "Artifacts"),
            buildStatDivider(),
            buildStat("6",   "Categories"),
            buildStatDivider(),
            buildStat("10",  "Dynasties"),
            buildStatDivider(),
            buildStat("10",  "Regions"),
            buildStatDivider(),
            buildStat("4500+", "Years of History")
        );
        return strip;
    }

    private static Label buildStatDivider() {
        Label l = new Label("◆");
        l.setStyle("-fx-text-fill: " + BORDER_GOLD() + "; -fx-font-size: 10px;");
        return l;
    }

    private static VBox buildStat(String number, String label) {
        VBox stat = new VBox(5);
        stat.setAlignment(Pos.CENTER);
        Label numLbl = new Label(number);
        numLbl.setStyle(
            "-fx-text-fill: " + GOLD() + "; -fx-font-size: 26px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        Label lblLbl = new Label(label);
        lblLbl.setStyle(
            "-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 11px;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        stat.getChildren().addAll(numLbl, lblLbl);
        return stat;
    }

    // ── FEEDBACK PREVIEW SECTION ──────────────────────────────────────────────
    private static VBox buildFeedbackPreviewSection() {
        VBox section = new VBox(24);
        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(50, 60, 50, 60));
        section.setStyle("-fx-background-color: " + com.museum.frontend.util.ThemeManager.bgNav() + ";");

        Label title = new Label("What Visitors Say");
        title.setStyle(
            "-fx-text-fill: " + GOLD() + "; -fx-font-size: 26px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Cinzel', 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        Label div = new Label("━━━━━  ◆  ━━━━━");
        div.setStyle("-fx-text-fill: " + BORDER_GOLD() + "; -fx-font-size: 11px;");

        // Rating summary box - will be loaded async
        HBox summaryBox = new HBox(12);
        summaryBox.setAlignment(Pos.CENTER);
        Label ratingLbl = new Label("Loading rating...");
        ratingLbl.setStyle("-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 14px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        summaryBox.getChildren().add(ratingLbl);

        // Load rating from backend async
        Thread thread = new Thread(() -> {
            try {
                com.museum.frontend.util.FeedbackSummary summary = com.museum.frontend.util.ApiClient.getFeedbackSummary();
                Platform.runLater(() -> {
                    summaryBox.getChildren().clear();
                    if (summary != null) {
                        Label stars = new Label(buildStarString(summary.getAverageRating()));
                        stars.setStyle("-fx-text-fill: " + GOLD() + "; -fx-font-size: 22px;");
                        Label rText = new Label(
                            String.format("  %.1f out of 5  (based on %d visitors)",
                                summary.getAverageRating(), summary.getTotalCount())
                        );
                        rText.setStyle("-fx-text-fill: " + TEXT_CREAM() + "; -fx-font-size: 14px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
                        summaryBox.getChildren().addAll(stars, rText);
                    } else {
                        ratingLbl.setText("Be the first to leave a review!");
                        summaryBox.getChildren().add(ratingLbl);
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    summaryBox.getChildren().clear();
                    Label fallback = new Label("★★★★☆   Join thousands of visitors who love our museum");
                    fallback.setStyle("-fx-text-fill: " + GOLD() + "; -fx-font-size: 14px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
                    summaryBox.getChildren().add(fallback);
                });
            }
        });
        thread.setDaemon(true);
        thread.start();

        // Link to feedback screen
        Button feedbackBtn = new Button("✍  Leave a Review");
        feedbackBtn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: " + GOLD() + ";" +
            "-fx-border-color: " + BORDER_GOLD() + "; -fx-border-radius: 3; -fx-background-radius: 3;" +
            "-fx-padding: 10 28 10 28; -fx-font-size: 13px; -fx-cursor: hand;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        feedbackBtn.setOnAction(e -> FeedbackController.show());
        feedbackBtn.setOnMouseEntered(e -> feedbackBtn.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.btnBg() + "; -fx-text-fill: " + com.museum.frontend.util.ThemeManager.btnText() + ";" +
            "-fx-border-color: " + GOLD() + "; -fx-border-radius: 3; -fx-background-radius: 3;" +
            "-fx-padding: 10 28 10 28; -fx-font-size: 13px; -fx-cursor: hand;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        ));
        feedbackBtn.setOnMouseExited(e -> feedbackBtn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: " + GOLD() + ";" +
            "-fx-border-color: " + BORDER_GOLD() + "; -fx-border-radius: 3; -fx-background-radius: 3;" +
            "-fx-padding: 10 28 10 28; -fx-font-size: 13px; -fx-cursor: hand;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        ));

        section.getChildren().addAll(title, div, summaryBox, feedbackBtn);
        return section;
    }

    private static String buildStarString(double avg) {
        int full = (int) Math.floor(avg);
        boolean half = (avg - full) >= 0.4;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < full; i++) sb.append("★");
        if (half) sb.append("☆");
        while (sb.length() < 5) sb.append("☆");
        return sb.toString();
    }

    // ── FOOTER ────────────────────────────────────────────────────────────────
    private static HBox buildFooter() {
        HBox footer = new HBox(0);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(30, 50, 30, 50));
        footer.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.bgNav() + ";" +
            "-fx-border-color: " + com.museum.frontend.util.ThemeManager.bgCard() + "; -fx-border-width: 2 0 0 0;"
        );

        VBox leftBox = new VBox(8);
        leftBox.setAlignment(Pos.CENTER_LEFT);
        Label footerLogo = new Label("🏛  SMART MUSEUM EXPLORER");
        footerLogo.setStyle("-fx-text-fill: " + GOLD() + "; -fx-font-size: 16px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        Label footerTagline = new Label("India's Heritage — Digitally Preserved");
        footerTagline.setStyle("-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 12px; -fx-font-style: italic; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        leftBox.getChildren().addAll(footerLogo, footerTagline);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Contact info
        VBox contactBox = new VBox(8);
        contactBox.setAlignment(Pos.CENTER);
        Label contactTitle = new Label("Contact Us");
        contactTitle.setStyle("-fx-text-fill: " + GOLD() + "; -fx-font-size: 13px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        Label email = new Label("📧  museum@smartmuseum.in");
        email.setStyle("-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 12px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        Label phone = new Label("📞  +91 11 2301 9272");
        phone.setStyle("-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 12px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        Label address = new Label("📍  Janpath, New Delhi – 110001");
        address.setStyle("-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 12px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        contactBox.getChildren().addAll(contactTitle, email, phone, address);

        Region spacer2 = new Region();
        HBox.setHgrow(spacer2, Priority.ALWAYS);

        VBox hoursBox = new VBox(8);
        hoursBox.setAlignment(Pos.CENTER_RIGHT);
        Label hoursTitle = new Label("Opening Hours");
        hoursTitle.setStyle("-fx-text-fill: " + GOLD() + "; -fx-font-size: 13px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        Label hours1 = new Label("Tue – Sun:  10:00 AM – 6:00 PM");
        hours1.setStyle("-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 12px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        Label hours2 = new Label("Monday:  Closed");
        hours2.setStyle("-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 12px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        Label copyright = new Label("© 2025 Smart Museum Explorer");
        copyright.setStyle("-fx-text-fill: " + BORDER_GOLD() + "; -fx-font-size: 11px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        hoursBox.getChildren().addAll(hoursTitle, hours1, hours2, copyright);

        footer.getChildren().addAll(leftBox, spacer, contactBox, spacer2, hoursBox);
        return footer;
    }
}
