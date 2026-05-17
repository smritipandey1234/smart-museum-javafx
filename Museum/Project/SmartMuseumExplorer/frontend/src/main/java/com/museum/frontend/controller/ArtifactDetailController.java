package com.museum.frontend.controller;

import com.museum.frontend.MainApp;
import com.museum.frontend.model.ArtifactModel;
import com.museum.frontend.util.MusicButtonFactory;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Artifact Detail Screen — Vintage theme.
 * Scroll/roll opening animation when an artifact card is clicked.
 */
public class ArtifactDetailController {

    // MODIFICATION: Background and text colors updated to light pastel palette (was dark brown/parchment theme)
    private static String BG_PARCHMENT() { return com.museum.frontend.util.ThemeManager.bgPrimary(); }
    private static String BG_CARD() { return com.museum.frontend.util.ThemeManager.bgCard(); }
    private static String GOLD() { return com.museum.frontend.util.ThemeManager.accent(); }
    private static String GOLD_LIGHT() { return com.museum.frontend.util.ThemeManager.accentLight(); }
    private static String SEPIA_DARK() { return com.museum.frontend.util.ThemeManager.textMuted(); }
    private static String TEXT_CREAM() { return com.museum.frontend.util.ThemeManager.textPrimary(); }
    private static String TEXT_MUTED() { return com.museum.frontend.util.ThemeManager.textMuted(); }
    private static String BORDER_GOLD() { return com.museum.frontend.util.ThemeManager.borderColor(); }

    public static void show(ArtifactModel artifact) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + BG_PARCHMENT() + ";");
        root.setTop(buildTopBar(artifact));

        // ── Scroll roll container — starts clipped to 0 height, then expands
        VBox contentWrap = new VBox(0);
        contentWrap.setStyle("-fx-background-color: " + BG_PARCHMENT() + ";");

        HBox contentArea = buildContentArea(artifact);

        // Clip used for the "unrolling scroll" effect
        Rectangle clip = new Rectangle(1200, 0);
        contentWrap.setClip(clip);
        contentWrap.getChildren().add(contentArea);

        ScrollPane mainScroll = new ScrollPane(contentWrap);
        mainScroll.setFitToWidth(true);
        mainScroll.setStyle("-fx-background-color: " + BG_PARCHMENT() + "; -fx-background: " + BG_PARCHMENT() + ";");
        root.setCenter(mainScroll);

        Scene scene = new Scene(root, 1200, 800);
        MainApp.primaryStage.setScene(scene);
        com.museum.frontend.util.ThemeManager.applyTheme(scene);

        // ── START per-artifact background music ───────────────────────────────
        com.museum.frontend.util.AudioManager.getInstance().playForArtifact(artifact.getId());
        // ──────────────────────────────────────────────────────────────────────

        // ── SCROLL / ROLL OPEN ANIMATION ──────────────────────────────────────
        // 1. Fade in from slightly above (slide down like unrolling a parchment)
        contentArea.setTranslateY(-40);
        contentArea.setOpacity(0);

        // Animate clip height from 0 → full
        Timeline unroll = new Timeline(
            new KeyFrame(Duration.ZERO,
                new KeyValue(clip.heightProperty(), 0, Interpolator.EASE_IN)),
            new KeyFrame(Duration.millis(500),
                new KeyValue(clip.heightProperty(), 900, Interpolator.EASE_OUT))
        );

        // Animate content sliding down and fading in
        FadeTransition fade = new FadeTransition(Duration.millis(600), contentArea);
        fade.setFromValue(0); fade.setToValue(1);

        TranslateTransition slide = new TranslateTransition(Duration.millis(500), contentArea);
        slide.setFromY(-40); slide.setToY(0);

        ParallelTransition entrance = new ParallelTransition(unroll, fade, slide);
        entrance.play();

        // After animation, remove clip so scrolling works properly
        entrance.setOnFinished(e -> contentWrap.setClip(null));
    }

    private static HBox buildTopBar(ArtifactModel artifact) {
        HBox topBar = new HBox(16);
        topBar.setPadding(new Insets(14, 24, 14, 24));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.bgNav() + ";" +
            "-fx-border-color: " + com.museum.frontend.util.ThemeManager.bgCard() + "; -fx-border-width: 0 0 1 0;"
        );

        Button backBtn = new Button("← Back to Gallery");
        backBtn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: " + TEXT_MUTED() + ";" +
            "-fx-font-size: 12px; -fx-cursor: hand;" +
            "-fx-border-color: " + BORDER_GOLD() + "; -fx-border-radius: 4; -fx-background-radius: 4;" +
            "-fx-padding: 7 16 7 16; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        backBtn.setOnAction(e -> {
            // ── STOP artifact music on back navigation ─────────────────────
            com.museum.frontend.util.AudioManager.getInstance().stopMusic();
            GalleryController.show(null, null);
        });

        Label titleBar = new Label("Artifact Details");
        titleBar.setStyle(
            "-fx-text-fill: " + GOLD() + "; -fx-font-size: 16px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        Label codeBadge = new Label(artifact.getArtifactCode() != null ? artifact.getArtifactCode() : "");
        codeBadge.setStyle(
            "-fx-background-color: " + BORDER_GOLD() + "33; -fx-text-fill: " + GOLD() + ";" +
            "-fx-border-color: " + BORDER_GOLD() + "88; -fx-border-radius: 20; -fx-background-radius: 20;" +
            "-fx-padding: 4 14 4 14; -fx-font-size: 12px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        topBar.getChildren().addAll(backBtn, titleBar, spacer, codeBadge,
                new Label("  "), MusicButtonFactory.create());
        return topBar;
    }

    private static HBox buildContentArea(ArtifactModel artifact) {
        HBox contentArea = new HBox(40);
        contentArea.setPadding(new Insets(36));
        contentArea.setStyle("-fx-background-color: " + BG_PARCHMENT() + ";");

        VBox imageBox = buildImageBox(artifact);
        ScrollPane detailScroll = buildDetailPanel(artifact);
        HBox.setHgrow(detailScroll, Priority.ALWAYS);

        contentArea.getChildren().addAll(imageBox, detailScroll);
        return contentArea;
    }

    private static VBox buildImageBox(ArtifactModel artifact) {
        VBox imageBox = new VBox(18);
        imageBox.setAlignment(Pos.TOP_CENTER);
        imageBox.setMinWidth(360);
        imageBox.setMaxWidth(360);

        // Parchment-style frame container
        StackPane imageContainer = new StackPane();
        imageContainer.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.bgNav() + ";" +
            "-fx-border-color: " + BORDER_GOLD() + "; -fx-border-width: 3;" +
            "-fx-border-radius: 4; -fx-background-radius: 4;" +
            "-fx-padding: 6;" +
            "-fx-effect: dropshadow(gaussian, #00000022, 16, 0, 0, 4);"
        );
        imageContainer.setMinSize(340, 340);
        imageContainer.setMaxSize(340, 340);

        ImageView imageView = GalleryController.loadArtifactImage(artifact.getResolvedImageUrl(), 328, 328);

        // Apply sepia effect
        

        Rectangle clip = new Rectangle(328, 328);
        clip.setArcWidth(8); clip.setArcHeight(8);
        imageView.setClip(clip);

        // Hover: remove sepia on hover (reveal original colour)
        imageContainer.setOnMouseEntered(e -> {
            
            ScaleTransition st = new ScaleTransition(Duration.millis(300), imageView);
            st.setToX(1.05); st.setToY(1.05);
            st.play();
        });
        imageContainer.setOnMouseExited(e -> {
            
            ScaleTransition st = new ScaleTransition(Duration.millis(300), imageView);
            st.setToX(1.0); st.setToY(1.0);
            st.play();
        });

        imageContainer.getChildren().add(imageView);

        Label catBadge = new Label(artifact.getCategoryName() != null
            ? "  " + artifact.getCategoryName() + "  " : "");
        catBadge.setStyle(
            "-fx-background-color: " + BORDER_GOLD() + "33; -fx-text-fill: " + GOLD() + ";" +
            "-fx-border-color: " + BORDER_GOLD() + "88; -fx-border-radius: 20; -fx-background-radius: 20;" +
            "-fx-padding: 5 14 5 14; -fx-font-size: 12px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        Label imageNote = new Label("Hover to reveal original colours");
        imageNote.setStyle("-fx-text-fill: " + SEPIA_DARK() + "; -fx-font-size: 10px; -fx-font-style: italic; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");

        imageBox.getChildren().addAll(imageContainer, catBadge, imageNote);
        return imageBox;
    }

    private static ScrollPane buildDetailPanel(ArtifactModel artifact) {
        VBox details = new VBox(24);
        details.setPadding(new Insets(0, 24, 24, 0));

        Label nameLabel = new Label(artifact.getName());
        nameLabel.setStyle(
            "-fx-text-fill: " + TEXT_CREAM() + "; -fx-font-size: 28px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Cinzel', 'Segoe UI', 'Roboto', 'Helvetica', sans-serif; -fx-wrap-text: true;"
        );
        nameLabel.setWrapText(true);

        Label goldSep = new Label("◆ ─────────────────────────── ◆");
        goldSep.setStyle("-fx-text-fill: " + BORDER_GOLD() + "88; -fx-font-size: 10px;");

        // Meta grid
        GridPane metaGrid = new GridPane();
        metaGrid.setHgap(30);
        metaGrid.setVgap(14);
        metaGrid.setPadding(new Insets(12));
        metaGrid.setStyle(
            "-fx-background-color: " + BG_CARD() + ";" +
            "-fx-border-color: " + BORDER_GOLD() + "88;" +
            "-fx-border-radius: 4; -fx-background-radius: 4;" +
            "-fx-padding: 16;"
        );

        int row = 0;
        addMetaRow(metaGrid, row++, "Dynasty",     artifact.getDynastyName());
        addMetaRow(metaGrid, row++, "Region",      artifact.getRegionName());
        addMetaRow(metaGrid, row++, "Material",    artifact.getMaterial());
        addMetaRow(metaGrid, row++, "Period",      artifact.getPeriod());
        addMetaRow(metaGrid, row++, "Century",     artifact.getCentury());
        addMetaRow(metaGrid, row++, "Museum",      artifact.getMuseumName());
        addMetaRow(metaGrid, row++, "Deity / Motif", artifact.getDeityOrMotif());

        Label descHeading = new Label("Description");
        descHeading.setStyle(
            "-fx-text-fill: " + GOLD() + "; -fx-font-size: 16px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        Label descSep = new Label("── ◆ ──");
        descSep.setStyle("-fx-text-fill: " + BORDER_GOLD() + "; -fx-font-size: 11px;");

        Label descText = new Label(artifact.getDescription() != null
            ? artifact.getDescription() : "No description available.");
        descText.setStyle(
            "-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 13px; -fx-line-spacing: 6;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        descText.setWrapText(true);
        descText.setMaxWidth(600);

        details.getChildren().addAll(nameLabel, goldSep, metaGrid, descHeading, descSep, descText);

        if (artifact.getSourceUrl() != null && !artifact.getSourceUrl().isBlank()) {
            Label sourceLabel = new Label("Source: " + artifact.getSourceUrl());
            sourceLabel.setStyle(
                "-fx-text-fill: " + GOLD_LIGHT() + "; -fx-font-size: 12px;" +
                "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
            );
            sourceLabel.setWrapText(true);
            details.getChildren().add(sourceLabel);
        }

        ScrollPane scrollPane = new ScrollPane(details);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return scrollPane;
    }

    private static void addMetaRow(GridPane grid, int row, String key, String value) {
        Label keyLbl = new Label(key);
        keyLbl.setStyle(
            "-fx-text-fill: " + SEPIA_DARK() + "; -fx-font-size: 12px; -fx-min-width: 140;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        Label valLbl = new Label(value != null && !value.isBlank() ? value : "—");
        valLbl.setStyle(
            "-fx-text-fill: " + TEXT_CREAM() + "; -fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        valLbl.setWrapText(true);
        valLbl.setMaxWidth(350);

        grid.add(keyLbl, 0, row);
        grid.add(valLbl, 1, row);
    }
}
