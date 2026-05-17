package com.museum.frontend.controller;

import com.museum.frontend.MainApp;
import com.museum.frontend.model.CategoryModel;
import com.museum.frontend.util.ApiClient;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.util.List;

/**
 * Categories Screen — Vintage theme.
 * Shows all artifact categories as clickable parchment-style cards.
 */
public class CategoriesController {

    // MODIFICATION: Background and text colors updated to light pastel palette (was dark brown/parchment theme)
    private static String BG_PARCHMENT() { return com.museum.frontend.util.ThemeManager.bgPrimary(); }
    private static String BG_CARD() { return com.museum.frontend.util.ThemeManager.bgCard(); }
    private static String BG_CARD_HOVER() { return com.museum.frontend.util.ThemeManager.bgCardHover(); }
    private static String GOLD() { return com.museum.frontend.util.ThemeManager.accent(); }
    private static String SEPIA_DARK() { return com.museum.frontend.util.ThemeManager.textMuted(); }
    private static String TEXT_MUTED() { return com.museum.frontend.util.ThemeManager.textMuted(); }
    private static String BORDER_GOLD() { return com.museum.frontend.util.ThemeManager.borderColor(); }

    private static final String[][] CATEGORY_META = {
        {"Sculptures",     "🗿", "Stone, bronze, and terracotta figurines"},
        {"Coins",          "🪙", "Gold, silver, copper numismatic history"},
        {"Inscriptions",   "📜", "Royal edicts and temple records"},
        {"Ritual Objects", "🔱", "Sacred items for worship and ceremony"},
        {"Paintings",      "🖼", "Miniature art and mural traditions"},
        {"Manuscripts",    "📖", "Illustrated texts and royal chronicles"},
    };

    public static void show() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + BG_PARCHMENT() + ";");

        // Top bar
        HBox topBar = new HBox(16);
        topBar.setPadding(new Insets(14, 24, 14, 24));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.bgNav() + ";" +
            "-fx-border-color: " + com.museum.frontend.util.ThemeManager.bgCard() + "; -fx-border-width: 0 0 1 0;"
        );

        Button backBtn = new Button("← Home");
        backBtn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 12px;" +
            "-fx-cursor: hand; -fx-border-color: " + BORDER_GOLD() + ";" +
            "-fx-border-radius: 4; -fx-background-radius: 4; -fx-padding: 7 16 7 16;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        backBtn.setOnAction(e -> HomeController.show());

        Label titleLbl = new Label("📂  Browse by Category");
        titleLbl.setStyle(
            "-fx-text-fill: " + GOLD() + "; -fx-font-size: 18px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        topBar.getChildren().addAll(backBtn, titleLbl);
        root.setTop(topBar);

        // Loading
        Label loadingLbl = new Label("Retrieving categories from the archive…");
        loadingLbl.setStyle(
            "-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 14px;" +
            "-fx-font-style: italic; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        root.setCenter(new StackPane(loadingLbl));

        Scene scene = new Scene(root, 1200, 800);
        MainApp.primaryStage.setScene(scene);
        com.museum.frontend.util.ThemeManager.applyTheme(scene);

        Thread t = new Thread(() -> {
            List<CategoryModel> categories = ApiClient.getCategories();
            if (categories == null || categories.isEmpty()) {
                categories = ApiClient.deriveCategoriesFromArtifacts();
            }
            List<CategoryModel> finalCategories = categories;
            Platform.runLater(() -> {
                VBox content = buildCategoryGrid(finalCategories);
                ScrollPane scroll = new ScrollPane(content);
                scroll.setFitToWidth(true);
                scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
                scroll.setStyle(
                    "-fx-background-color: " + BG_PARCHMENT() + "; -fx-background: " + BG_PARCHMENT() + ";"
                );
                root.setCenter(scroll);

                FadeTransition ft = new FadeTransition(Duration.millis(500), content);
                ft.setFromValue(0); ft.setToValue(1);
                ft.play();
            });
        });
        t.setDaemon(true);
        t.start();
    }

    private static VBox buildCategoryGrid(List<CategoryModel> categories) {
        VBox container = new VBox(36);
        container.setPadding(new Insets(40, 40, 50, 40));
        container.setStyle("-fx-background-color: " + BG_PARCHMENT() + ";");

        VBox headingBox = new VBox(10);
        headingBox.setAlignment(Pos.CENTER);
        Label sectionTitle = new Label("Choose a Category to Explore");
        sectionTitle.setStyle(
            "-fx-text-fill: " + GOLD() + "; -fx-font-size: 28px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Cinzel', 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        Label sub = new Label("Each collection spans centuries of Indian craftsmanship");
        sub.setStyle(
            "-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 13px; -fx-font-style: italic;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        Label div = new Label("━━━━━  ◆  ━━━━━");
        div.setStyle("-fx-text-fill: " + BORDER_GOLD() + "; -fx-font-size: 11px;");
        headingBox.getChildren().addAll(sectionTitle, sub, div);

        FlowPane grid = new FlowPane();
        grid.setHgap(26);
        grid.setVgap(26);
        grid.setAlignment(Pos.CENTER);

        for (CategoryModel cat : categories) {
            grid.getChildren().add(buildCategoryCard(cat));
        }

        container.getChildren().addAll(headingBox, grid);
        return container;
    }

    private static VBox buildCategoryCard(CategoryModel cat) {
        String emoji = "📦";
        String description = "Heritage artifacts";
        for (String[] meta : CATEGORY_META) {
            if (meta[0].equalsIgnoreCase(cat.getName())) {
                emoji = meta[1];
                description = meta[2];
                break;
            }
        }

        VBox card = new VBox(16);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(36, 26, 36, 26));
        card.setMinWidth(210);
        card.setMaxWidth(210);
        card.setStyle(
            "-fx-background-color: " + BG_CARD() + "; -fx-background-radius: 4;" +
            "-fx-border-color: " + BORDER_GOLD() + "; -fx-border-radius: 4; -fx-border-width: 1;" +
            "-fx-cursor: hand; -fx-effect: dropshadow(gaussian, #00000015, 10, 0, 0, 2);"
        );

        Label topOrnament = new Label("── ◆ ──");
        topOrnament.setStyle("-fx-text-fill: " + BORDER_GOLD() + "; -fx-font-size: 10px;");

        Label emojiLbl = new Label(emoji);
        emojiLbl.setStyle("-fx-font-size: 42px;");

        Label nameLbl = new Label(cat.getName());
        nameLbl.setStyle(
            "-fx-text-fill: " + GOLD() + "; -fx-font-size: 16px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Cinzel', 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        Label descLbl = new Label(description);
        descLbl.setStyle(
            "-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 12px; -fx-text-alignment: center;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        descLbl.setAlignment(Pos.CENTER);
        descLbl.setWrapText(true);

        Label arrow = new Label("Explore →");
        arrow.setStyle(
            "-fx-text-fill: " + SEPIA_DARK() + "; -fx-font-size: 12px;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        card.getChildren().addAll(topOrnament, emojiLbl, nameLbl, descLbl, arrow);

        card.setOnMouseEntered(e -> {
            card.setStyle(
                "-fx-background-color: " + BG_CARD_HOVER() + "; -fx-background-radius: 4;" +
                "-fx-border-color: " + GOLD() + "; -fx-border-radius: 4; -fx-border-width: 1.5;" +
                "-fx-cursor: hand; -fx-effect: dropshadow(gaussian, " + GOLD() + "55, 18, 0.2, 0, 0);"
            );
            arrow.setStyle(
                "-fx-text-fill: " + GOLD() + "; -fx-font-size: 12px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
            );
            ScaleTransition st = new ScaleTransition(Duration.millis(150), card);
            st.setToX(1.04); st.setToY(1.04); st.play();
        });
        card.setOnMouseExited(e -> {
            card.setStyle(
                "-fx-background-color: " + BG_CARD() + "; -fx-background-radius: 4;" +
                "-fx-border-color: " + BORDER_GOLD() + "; -fx-border-radius: 4; -fx-border-width: 1;" +
                "-fx-cursor: hand; -fx-effect: dropshadow(gaussian, #00000015, 10, 0, 0, 2);"
            );
            arrow.setStyle(
                "-fx-text-fill: " + SEPIA_DARK() + "; -fx-font-size: 12px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
            );
            ScaleTransition st = new ScaleTransition(Duration.millis(150), card);
            st.setToX(1.0); st.setToY(1.0); st.play();
        });
        card.setOnMouseClicked(e -> GalleryController.show(null, cat.getId()));

        return card;
    }
}
