package com.museum.frontend.controller;

import com.museum.frontend.MainApp;
import com.museum.frontend.model.ArtifactModel;
import com.museum.frontend.util.ApiClient;
import com.museum.frontend.util.MusicButtonFactory;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.io.File;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.*;

/**
 * Gallery Screen — Vintage theme.
 * Artifact grid with sepia filter, grain effect, hover zoom.
 */
public class GalleryController {

    // MODIFICATION: Background and text colors updated to light pastel palette (was dark brown/parchment theme)
    private static String BG_PARCHMENT() { return com.museum.frontend.util.ThemeManager.bgPrimary(); }
    private static String BG_CARD() { return com.museum.frontend.util.ThemeManager.bgCard(); }
    private static String BG_CARD_HOVER() { return com.museum.frontend.util.ThemeManager.bgCardHover(); }
    private static String GOLD() { return com.museum.frontend.util.ThemeManager.accent(); }
    private static String SEPIA_DARK() { return com.museum.frontend.util.ThemeManager.textMuted(); }
    private static String TEXT_CREAM() { return com.museum.frontend.util.ThemeManager.textPrimary(); }
    private static String TEXT_MUTED() { return com.museum.frontend.util.ThemeManager.textMuted(); }
    private static String BORDER_GOLD() { return com.museum.frontend.util.ThemeManager.borderColor(); }

    public static void show(String searchQuery, Long categoryId) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + BG_PARCHMENT() + ";");
        root.setTop(buildTopBar(searchQuery));

        Label loadingLabel = new Label("Retrieving artifacts from the archive…");
        loadingLabel.setStyle(
            "-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 15px;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif; -fx-font-style: italic;"
        );
        StackPane loadingPane = new StackPane(loadingLabel);
        loadingPane.setStyle("-fx-background-color: " + BG_PARCHMENT() + ";");
        root.setCenter(loadingPane);

        Scene scene = new Scene(root, 1200, 800);
        MainApp.primaryStage.setScene(scene);
        com.museum.frontend.util.ThemeManager.applyTheme(scene);

        Thread loaderThread = new Thread(() -> {
            List<ArtifactModel> artifacts;
            if (searchQuery != null && !searchQuery.isBlank()) {
                artifacts = ApiClient.searchArtifacts(searchQuery);
            } else if (categoryId != null) {
                artifacts = ApiClient.getArtifactsByCategory(categoryId);
            } else {
                artifacts = ApiClient.getAllArtifacts();
            }

            final List<ArtifactModel> loadedArtifacts = artifacts;
            Platform.runLater(() -> {
                ScrollPane gallery = buildGallery(loadedArtifacts);
                root.setCenter(gallery);

                FadeTransition ft = new FadeTransition(Duration.millis(400), gallery);
                ft.setFromValue(0); ft.setToValue(1);
                ft.play();
            });
        });
        loaderThread.setDaemon(true);
        loaderThread.start();
    }

    private static HBox buildTopBar(String searchQuery) {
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
        backBtn.setOnAction(e -> {
            // ── STOP artifact music when returning home ────────────────────
            com.museum.frontend.util.AudioManager.getInstance().stopMusic();
            HomeController.show();
        });

        Label titleLbl = new Label("Artifact Gallery");
        titleLbl.setStyle(
            "-fx-text-fill: " + GOLD() + "; -fx-font-size: 18px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        TextField searchField = new TextField(searchQuery != null ? searchQuery : "");
        searchField.setPromptText("Search the archive…");
        searchField.setPrefWidth(260);
        searchField.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.bgPrimary() + "; -fx-text-fill: " + TEXT_CREAM() + ";" +
            "-fx-border-color: " + BORDER_GOLD() + "; -fx-border-radius: 20; -fx-background-radius: 20;" +
            "-fx-padding: 8 18 8 18; -fx-font-size: 13px;" +
            "-fx-prompt-text-fill: " + SEPIA_DARK() + "; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        Button searchBtn = new Button("Search");
        searchBtn.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.btnBg() + "; -fx-text-fill: " + com.museum.frontend.util.ThemeManager.btnText() + "; -fx-font-weight: bold;" +
            "-fx-padding: 8 20 8 20; -fx-background-radius: 6; -fx-cursor: hand; -fx-font-size: 13px;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        searchBtn.setOnAction(e -> GalleryController.show(searchField.getText(), null));
        searchField.setOnAction(e -> GalleryController.show(searchField.getText(), null));

        topBar.getChildren().addAll(backBtn, titleLbl, spacer, searchField, searchBtn,
                new Label("  "), MusicButtonFactory.create());
        return topBar;
    }

    private static ScrollPane buildGallery(List<ArtifactModel> artifacts) {
        VBox container = new VBox(18);
        container.setPadding(new Insets(20, 24, 28, 24));
        container.setStyle("-fx-background-color: " + BG_PARCHMENT() + ";");

        // Filter Panel
        VBox filterPanel = new VBox(12);
        filterPanel.setPadding(new Insets(16, 20, 16, 20));
        filterPanel.setStyle(
            "-fx-background-color: " + BG_CARD() + ";" +
            "-fx-border-color: " + BORDER_GOLD() + "44; -fx-border-radius: 6; -fx-background-radius: 6;" +
            "-fx-effect: dropshadow(gaussian, #00000010, 4, 0, 0, 2);"
        );
        
        Label filterTitle = new Label("Refine Search");
        filterTitle.setStyle("-fx-text-fill: " + GOLD() + "; -fx-font-size: 14px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");

        FlowPane filterBar = new FlowPane(16, 12);
        filterBar.setAlignment(Pos.BOTTOM_LEFT);

        ComboBox<String> categoryFilter = new ComboBox<>();
        categoryFilter.getItems().add("All Categories");
        categoryFilter.getItems().addAll(distinctValues(artifacts, "category"));
        categoryFilter.setValue("All Categories");

        ComboBox<String> dynastyFilter = new ComboBox<>();
        dynastyFilter.getItems().add("All Dynasties");
        dynastyFilter.getItems().addAll(distinctValues(artifacts, "dynasty"));
        dynastyFilter.setValue("All Dynasties");

        TextField deityFilter = new TextField();
        deityFilter.setPromptText("Deity / Motif");
        deityFilter.setPrefWidth(160);

        TextField materialFilter = new TextField();
        materialFilter.setPromptText("Material");
        materialFilter.setPrefWidth(160);

        styleFilterControl(categoryFilter);
        styleFilterControl(dynastyFilter);
        styleFilterControl(deityFilter);
        styleFilterControl(materialFilter);

        Button applyBtn = new Button("Apply Filters");
        applyBtn.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.btnBg() + "; -fx-text-fill: " + com.museum.frontend.util.ThemeManager.btnText() + "; -fx-font-weight: bold;" +
            "-fx-padding: 8 16 8 16; -fx-background-radius: 4; -fx-cursor: hand; -fx-font-size: 12px;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        Button clearBtn = new Button("Clear");
        clearBtn.setStyle(
            "-fx-background-color: " + BG_CARD() + "; -fx-text-fill: " + TEXT_MUTED() + ";" +
            "-fx-border-color: " + BORDER_GOLD() + "; -fx-padding: 8 16 8 16; -fx-border-radius: 4;" +
            "-fx-cursor: hand; -fx-font-size: 12px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        VBox catBox = new VBox(4, new Label("Category"), categoryFilter);
        VBox dynBox = new VBox(4, new Label("Dynasty"), dynastyFilter);
        VBox deiBox = new VBox(4, new Label("Deity / Motif"), deityFilter);
        VBox matBox = new VBox(4, new Label("Material"), materialFilter);
        for (VBox b : new VBox[]{catBox, dynBox, deiBox, matBox}) {
            ((Label)b.getChildren().get(0)).setStyle("-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 11px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        }

        HBox btnBox = new HBox(10, applyBtn, clearBtn);
        btnBox.setAlignment(Pos.BOTTOM_LEFT);

        filterBar.getChildren().addAll(catBox, dynBox, deiBox, matBox, btnBox);
        filterPanel.getChildren().addAll(filterTitle, filterBar);

        FlowPane grid = new FlowPane();
        grid.setHgap(20);
        grid.setVgap(20);
        grid.setPrefWrapLength(1100);

        Runnable refresh = () -> {
            List<ArtifactModel> filtered = new ArrayList<>();
            for (ArtifactModel a : artifacts) {
                if (!"All Categories".equals(categoryFilter.getValue()) &&
                        !equalsIgnoreCase(a.getCategoryName(), categoryFilter.getValue())) continue;
                if (!"All Dynasties".equals(dynastyFilter.getValue()) &&
                        !equalsIgnoreCase(a.getDynastyName(), dynastyFilter.getValue())) continue;
                if (!containsIgnoreCase(a.getDeityOrMotif(), deityFilter.getText())) continue;
                if (!containsIgnoreCase(a.getMaterial(), materialFilter.getText())) continue;
                filtered.add(a);
            }
            populateGrid(grid, filtered);
        };

        applyBtn.setOnAction(e -> refresh.run());
        clearBtn.setOnAction(e -> {
            categoryFilter.setValue("All Categories");
            dynastyFilter.setValue("All Dynasties");
            deityFilter.clear(); materialFilter.clear();
            refresh.run();
        });
        refresh.run();
        container.getChildren().addAll(filterPanel, grid);

        ScrollPane scrollPane = new ScrollPane(container);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: " + BG_PARCHMENT() + "; -fx-background: " + BG_PARCHMENT() + ";");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return scrollPane;
    }

    private static void populateGrid(FlowPane grid, List<ArtifactModel> artifacts) {
        grid.getChildren().clear();
        if (artifacts.isEmpty()) {
            Label emptyLbl = new Label("No artifacts found. Try different filters.");
            emptyLbl.setStyle(
                "-fx-text-fill: " + SEPIA_DARK() + "; -fx-font-size: 16px;" +
                "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif; -fx-font-style: italic;"
            );
            grid.getChildren().add(emptyLbl);
            return;
        }
        Label countLbl = new Label("Showing " + artifacts.size() + " artifacts");
        countLbl.setStyle(
            "-fx-text-fill: " + SEPIA_DARK() + "; -fx-font-size: 12px;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        countLbl.setPrefWidth(1100);
        grid.getChildren().add(countLbl);

        for (ArtifactModel artifact : artifacts) {
            grid.getChildren().add(buildArtifactCard(artifact));
        }
    }

    private static VBox buildArtifactCard(ArtifactModel artifact) {
        VBox card = new VBox(0);
        card.setMinWidth(200);
        card.setMaxWidth(200);
        card.setStyle(
            "-fx-background-color: " + BG_CARD() + ";" +
            "-fx-background-radius: 4;" +
            "-fx-border-color: " + com.museum.frontend.util.ThemeManager.bgCard() + "-hover;" +
            "-fx-border-radius: 4;" +
            "-fx-border-width: 1;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, #00000018, 8, 0, 0, 2);"
        );

        StackPane imagePane = new StackPane();
        imagePane.setMinHeight(160); imagePane.setMaxHeight(160);
        imagePane.setStyle("-fx-background-color: " + com.museum.frontend.util.ThemeManager.bgNav() + "; -fx-background-radius: 4 4 0 0;");

        ImageView imageView = loadArtifactImage(artifact.getResolvedImageUrl(), 200, 160);

        // Sepia effect on card
        

        Label categoryBadge = new Label(artifact.getCategoryName() != null ? artifact.getCategoryName() : "");
        categoryBadge.setStyle(
            "-fx-background-color: " + BORDER_GOLD() + "33; -fx-text-fill: " + GOLD() + ";" +
            "-fx-border-color: " + BORDER_GOLD() + "66; -fx-border-radius: 20; -fx-background-radius: 20;" +
            "-fx-padding: 3 8 3 8; -fx-font-size: 10px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        StackPane.setAlignment(categoryBadge, Pos.BOTTOM_LEFT);
        StackPane.setMargin(categoryBadge, new Insets(0, 0, 8, 8));

        imagePane.getChildren().addAll(imageView, categoryBadge);

        VBox textBox = new VBox(6);
        textBox.setPadding(new Insets(12));

        Label nameLbl = new Label(artifact.getName());
        nameLbl.setStyle(
            "-fx-text-fill: " + TEXT_CREAM() + "; -fx-font-size: 12px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        nameLbl.setWrapText(true);
        nameLbl.setMaxWidth(180);

        Label periodLbl = new Label("Period: " + (artifact.getPeriod() != null ? artifact.getPeriod() : "Unknown"));
        periodLbl.setStyle("-fx-text-fill: " + SEPIA_DARK() + "; -fx-font-size: 11px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");

        Label materialLbl = new Label("Material: " + (artifact.getMaterial() != null ? artifact.getMaterial() : "Unknown"));
        materialLbl.setStyle("-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 11px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");

        Label sep = new Label("── ◆ ──");
        sep.setStyle("-fx-text-fill: " + BORDER_GOLD() + "88; -fx-font-size: 9px;");

        textBox.getChildren().addAll(nameLbl, periodLbl, materialLbl, sep);
        card.getChildren().addAll(imagePane, textBox);

        Rectangle clip = new Rectangle(200, 260);
        clip.setArcWidth(8); clip.setArcHeight(8);
        card.setClip(clip);

        // Hover: reveal colour, zoom
        card.setOnMouseEntered(e -> {
            card.setStyle(
                "-fx-background-color: " + BG_CARD_HOVER() + ";" +
                "-fx-background-radius: 4;" +
                "-fx-border-color: " + GOLD() + ";" +
                "-fx-border-radius: 4;" +
                "-fx-border-width: 1.5;" +
                "-fx-cursor: hand;" +
                "-fx-effect: dropshadow(gaussian, " + GOLD() + "44, 16, 0.2, 0, 0);"
            );
            
            ScaleTransition st = new ScaleTransition(Duration.millis(200), card);
            st.setToX(1.04); st.setToY(1.04);
            st.play();
        });
        card.setOnMouseExited(e -> {
            card.setStyle(
                "-fx-background-color: " + BG_CARD() + ";" +
                "-fx-background-radius: 4;" +
                "-fx-border-color: " + com.museum.frontend.util.ThemeManager.bgCard() + "-hover;" +
            "-fx-border-radius: 4;" +
                "-fx-border-width: 1;" +
                "-fx-cursor: hand;" +
                "-fx-effect: dropshadow(gaussian, #00000018, 8, 0, 0, 2);"
            );
            
            ScaleTransition st = new ScaleTransition(Duration.millis(200), card);
            st.setToX(1.0); st.setToY(1.0);
            st.play();
        });

        card.setOnMouseClicked(e -> ArtifactDetailController.show(artifact));
        return card;
    }

    // ── IMAGE LOADING ─────────────────────────────────────────────────────────

    static ImageView loadArtifactImage(String imagePath, double width, double height) {
        ImageView imageView = new ImageView();
        imageView.setFitWidth(width);
        imageView.setFitHeight(height);
        imageView.setPreserveRatio(false);

        Image image = tryLoadImage(imagePath, width, height);
        if (image == null) image = createPlaceholderImage((int) width, (int) height);
        imageView.setImage(image);
        return imageView;
    }

    /**
     * Supported image extensions tried during fuzzy filename matching.
     */
    private static final String[] IMAGE_EXTENSIONS = {".jpg", ".jpeg", ".png", ".gif", ".webp"};

    /**
     * Normalise a filename stem for fuzzy matching:
     * lower-case, collapse runs of spaces/underscores/hyphens to a single underscore.
     */
    private static String normaliseStem(String raw) {
        return raw.trim().toLowerCase(Locale.ROOT)
                  .replaceAll("[\\s_\\-]+", "_");
    }

    /**
     * Build a list of candidate classpath paths to try for a given image path.
     * Handles:
     *  - exact path as-is
     *  - strip leading "/" and re-prefix with "/images/" or "/images/artifacts/"
     *  - fuzzy: lower-case, spaces→underscore, hyphen→underscore, and vice-versa
     *  - multiple extensions: .jpg, .jpeg, .png, .gif, .webp
     */
    private static List<String> candidateClasspathPaths(String imagePath) {
        List<String> candidates = new LinkedHashSet<String>() {{  // preserve insertion order, no dupes
            // ── 1. Exact path (with leading / ensured) ───────────────────────
            String exact = imagePath.startsWith("/") ? imagePath : "/" + imagePath;
            add(exact);

            // ── 2. Extract stem (filename without extension) ─────────────────
            String filename = exact.contains("/") ? exact.substring(exact.lastIndexOf('/') + 1) : exact;
            String stem = filename.contains(".")
                    ? filename.substring(0, filename.lastIndexOf('.'))
                    : filename;
            String dirPart = exact.contains("/") ? exact.substring(0, exact.lastIndexOf('/') + 1) : "/";

            // ── 3. Try all extensions on the exact stem ───────────────────────
            for (String ext : IMAGE_EXTENSIONS) {
                add(dirPart + stem + ext);
            }

            // ── 4. Try normalized stem (spaces / hyphens → underscores) ──────
            String normStem = normaliseStem(stem);
            for (String ext : IMAGE_EXTENSIONS) {
                add(dirPart + normStem + ext);
            }

            // ── 5. Try common root prefixes in case the path is wrong ─────────
            for (String prefix : new String[]{"/images/artifacts/", "/images/"}) {
                for (String ext : IMAGE_EXTENSIONS) {
                    add(prefix + stem + ext);
                    add(prefix + normStem + ext);
                }
            }
        }}.stream().collect(java.util.stream.Collectors.toList());
        return candidates;
    }

    private static Image tryLoadImage(String imagePath, double width, double height) {
        if (imagePath == null || imagePath.isBlank()) return null;

        // ── 1. Try as HTTP/HTTPS URL (remote images) ─────────────────────────
        if (imagePath.startsWith("http://") || imagePath.startsWith("https://")) {
            try {
                // backgroundLoading=true is safe here; we mark error check via isError()
                Image remote = new Image(imagePath, width, height, false, true, false);
                if (!remote.isError()) return remote;
            } catch (Exception e) {
                System.err.println("[Museum] Remote image failed: " + imagePath + " → " + e.getMessage());
            }
            return null;
        }

        // ── 2. Try classpath resources (works in IDE, Maven, and packaged JAR) ─
        //      IMPORTANT: In Java 9+ named modules, Class.getResource("/path") can
        //      return null for resources not matching the module's package layout.
        //      Using ClassLoader.getResource() (no leading "/") bypasses this and
        //      searches the entire unnamed classpath resource space — which is where
        //      Maven copies src/main/resources/** at build time.
        ClassLoader cl = GalleryController.class.getClassLoader();
        for (String candidate : candidateClasspathPaths(imagePath)) {
            // ClassLoader.getResource() does NOT use a leading "/"
            String clKey = candidate.startsWith("/") ? candidate.substring(1) : candidate;
            URL resource = cl.getResource(clKey);
            if (resource == null) {
                // Fallback: try the Class-level getResource (leading "/" is kept)
                resource = GalleryController.class.getResource(candidate);
            }
            if (resource != null) {
                try {
                    Image img = new Image(resource.toExternalForm(), width, height, false, true, false);
                    if (!img.isError()) {
                        if (!candidate.equals(imagePath.startsWith("/") ? imagePath : "/" + imagePath)) {
                            System.out.println("[Museum] Image resolved via fuzzy match: "
                                    + imagePath + " → " + candidate);
                        }
                        return img;
                    }
                } catch (Exception e) {
                    System.err.println("[Museum] Classpath image error for " + candidate + ": " + e.getMessage());
                }
            }
        }

        // ── 3. Try as filesystem path (absolute or relative to working dir) ──
        List<File> fsAttempts = Arrays.asList(
                new File(imagePath),
                new File(System.getProperty("user.dir"), imagePath),
                new File(System.getProperty("user.dir"), ".." + File.separator + imagePath)
        );
        for (File file : fsAttempts) {
            if (file.exists() && file.isFile()) {
                try {
                    Image local = new Image(file.toURI().toString(), width, height, false, true, false);
                    if (!local.isError()) return local;
                } catch (Exception e) {
                    System.err.println("[Museum] Filesystem image error for " + file + ": " + e.getMessage());
                }
            }
        }

        // ── 4. Last resort: try loading via InputStream to avoid URL issues ──
        ClassLoader cl2 = GalleryController.class.getClassLoader();
        for (String candidate : candidateClasspathPaths(imagePath)) {
            String clKey = candidate.startsWith("/") ? candidate.substring(1) : candidate;
            try (InputStream is = cl2.getResourceAsStream(clKey)) {
                if (is != null) {
                    Image img = new Image(is, width, height, false, true);
                    if (!img.isError()) {
                        System.out.println("[Museum] Image loaded via InputStream: " + clKey);
                        return img;
                    }
                }
            } catch (Exception e) {
                // silently continue
            }
        }

        System.err.println("[Museum] WARN: Could not load image for path: " + imagePath);
        return null;
    }

    private static Image createPlaceholderImage(int width, int height) {
        WritableImage placeholder = new WritableImage(Math.max(1, width), Math.max(1, height));
        PixelWriter writer = placeholder.getPixelWriter();
        for (int y = 0; y < height; y++) {
            double ratio = (double) y / height;
            int r = (int)(42 + ratio * 18);
            int g = (int)(29 + ratio * 12);
            int b = (int)(14 + ratio * 8);
            for (int x = 0; x < width; x++) {
                writer.setArgb(x, y, (0xFF << 24) | (r << 16) | (g << 8) | b);
            }
        }
        return placeholder;
    }

    // ── HELPERS ───────────────────────────────────────────────────────────────

    private static void styleFilterControl(javafx.scene.Node node) {
        node.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.bgPrimary() + "; -fx-text-fill: " + TEXT_CREAM() + ";" +
            "-fx-border-color: " + BORDER_GOLD() + "; -fx-border-radius: 4; -fx-background-radius: 4;" +
            "-fx-padding: 7 10 7 10; -fx-font-size: 12px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
    }

    private static List<String> distinctValues(List<ArtifactModel> artifacts, String type) {
        LinkedHashSet<String> set = new LinkedHashSet<>();
        for (ArtifactModel a : artifacts) {
            String value = "category".equals(type) ? a.getCategoryName() : a.getDynastyName();
            if (value != null && !value.isBlank()) set.add(value);
        }
        return new ArrayList<>(set);
    }

    private static boolean containsIgnoreCase(String value, String query) {
        if (query == null || query.isBlank()) return true;
        if (value == null) return false;
        return value.toLowerCase(Locale.ROOT).contains(query.trim().toLowerCase(Locale.ROOT));
    }

    private static boolean equalsIgnoreCase(String a, String b) {
        if (a == null || b == null) return false;
        return a.equalsIgnoreCase(b);
    }
}
