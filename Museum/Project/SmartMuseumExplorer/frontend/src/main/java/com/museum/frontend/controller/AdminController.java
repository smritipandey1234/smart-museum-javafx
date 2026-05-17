package com.museum.frontend.controller;

import com.museum.frontend.MainApp;
import com.museum.frontend.model.ArtifactModel;
import com.museum.frontend.model.CategoryModel;
import com.museum.frontend.util.AdminSession;
import com.museum.frontend.util.ApiClient;
import com.museum.frontend.util.FeedbackEntry;
import com.museum.frontend.util.FeedbackSummary;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Admin Panel Controller — Vintage theme.
 * Allows admin to: view/add/edit/delete artifacts, view feedback.
 */
public class AdminController {

    // MODIFICATION: Background and text colors updated to light pastel palette (was dark brown/parchment theme)
    private static String BG_PARCHMENT() { return com.museum.frontend.util.ThemeManager.bgPrimary(); }
    private static String BG_CARD() { return com.museum.frontend.util.ThemeManager.bgCard(); }
    private static String GOLD() { return com.museum.frontend.util.ThemeManager.accent(); }
    private static String GOLD_LIGHT() { return com.museum.frontend.util.ThemeManager.accentLight(); }
    private static String SEPIA_DARK() { return com.museum.frontend.util.ThemeManager.textMuted(); }
    private static String TEXT_CREAM() { return com.museum.frontend.util.ThemeManager.textPrimary(); }
    private static String TEXT_MUTED() { return com.museum.frontend.util.ThemeManager.textMuted(); }
    private static String BORDER_GOLD() { return com.museum.frontend.util.ThemeManager.borderColor(); }

    private static TableView<ArtifactModel> table;

    public static void show() {
        if (!AdminSession.isAuthenticated()) {
            showLoginScreen();
            return;
        }
        showAdminPanel();
    }

    // ── LOGIN SCREEN ──────────────────────────────────────────────────────────
    private static void showLoginScreen() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + BG_PARCHMENT() + ";");

        VBox loginCard = new VBox(18);
        loginCard.setAlignment(Pos.CENTER_LEFT);
        loginCard.setPadding(new Insets(36, 40, 36, 40));
        loginCard.setMaxWidth(440);
        loginCard.setStyle(
            "-fx-background-color: " + BG_CARD() + ";" +
            "-fx-border-color: " + BORDER_GOLD() + "; -fx-border-radius: 4; -fx-background-radius: 4;" +
            "-fx-effect: dropshadow(gaussian, #00000022, 14, 0, 0, 3);"
        );

        Label topOrnament = new Label("◆ ─────────── ◆");
        topOrnament.setStyle("-fx-text-fill: " + BORDER_GOLD() + "; -fx-font-size: 12px;");

        Label iconLbl = new Label("🔐");
        iconLbl.setStyle("-fx-font-size: 36px;");

        Label titleLbl = new Label("Admin Login");
        titleLbl.setStyle(
            "-fx-text-fill: " + GOLD() + "; -fx-font-size: 24px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        Label hintLbl = new Label("Enter credentials to access the archive.");
        hintLbl.setStyle(
            "-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 12px; -fx-font-style: italic;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        Label userLbl = new Label("Username");
        userLbl.setStyle("-fx-text-fill: " + GOLD() + "; -fx-font-size: 12px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        TextField userField = new TextField();
        userField.setPromptText("admin");
        styleLoginField(userField);

        Label passLbl = new Label("Password");
        passLbl.setStyle("-fx-text-fill: " + GOLD() + "; -fx-font-size: 12px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        PasswordField passField = new PasswordField();
        passField.setPromptText("••••••••");
        styleLoginField(passField);

        Label statusLbl = new Label("");
        statusLbl.setStyle("-fx-text-fill: #EF4444; -fx-font-size: 12px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");

        Button loginBtn = new Button("Enter Admin Panel");
        loginBtn.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.btnBg() + "; -fx-text-fill: " + com.museum.frontend.util.ThemeManager.btnText() + "; -fx-font-weight: bold;" +
            "-fx-font-size: 14px; -fx-padding: 12 32 12 32; -fx-background-radius: 4;" +
            "-fx-cursor: hand; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        Runnable doLogin = () -> {
            String user = userField.getText().trim();
            String pass = passField.getText().trim();
            if ("admin".equals(user) && "admin123".equals(pass)) {
                AdminSession.login();
                showAdminPanel();
            } else {
                statusLbl.setText("⚠  Invalid credentials.");
            }
        };

        loginBtn.setOnAction(e -> doLogin.run());
        passField.setOnAction(e -> doLogin.run());

        Button backBtn = new Button("← Back to Museum");
        backBtn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: " + TEXT_MUTED() + ";" +
            "-fx-border-color: " + BORDER_GOLD() + "; -fx-border-radius: 4; -fx-background-radius: 4;" +
            "-fx-padding: 8 18 8 18; -fx-font-size: 12px; -fx-cursor: hand;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        backBtn.setOnAction(e -> HomeController.show());

        Label bottomOrnament = new Label("◆ ─────────── ◆");
        bottomOrnament.setStyle("-fx-text-fill: " + BORDER_GOLD() + "; -fx-font-size: 12px;");

        loginCard.getChildren().addAll(topOrnament, iconLbl, titleLbl, hintLbl,
            userLbl, userField, passLbl, passField, statusLbl, loginBtn, backBtn, bottomOrnament);

        StackPane center = new StackPane(loginCard);
        center.setStyle("-fx-background-color: " + BG_PARCHMENT() + ";");
        root.setCenter(center);

        Scene scene = new Scene(root, 1200, 800);
        MainApp.primaryStage.setScene(scene);
        com.museum.frontend.util.ThemeManager.applyTheme(scene);

        FadeTransition ft = new FadeTransition(Duration.millis(500), loginCard);
        ft.setFromValue(0); ft.setToValue(1);
        ft.play();
    }

    // ── ADMIN PANEL ───────────────────────────────────────────────────────────
    private static void showAdminPanel() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + BG_PARCHMENT() + ";");
        root.setTop(buildAdminTopBar());

        TabPane tabPane = new TabPane();
        tabPane.setStyle(
            "-fx-background-color: " + BG_PARCHMENT() + ";" +
            "-fx-tab-min-height: 40px;"
        );
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab artifactTab = new Tab("🗿  Artifacts");
        artifactTab.setStyle("-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif; -fx-font-size: 13px;");
        artifactTab.setContent(buildArtifactTablePane());

        Tab addTab = new Tab("＋  Add Artifact");
        addTab.setStyle("-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif; -fx-font-size: 13px;");
        addTab.setContent(buildArtifactForm(null, false));

        Tab feedbackTab = new Tab("✦  Feedback");
        feedbackTab.setStyle("-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif; -fx-font-size: 13px;");
        feedbackTab.setContent(buildFeedbackAdminPane());

        tabPane.getTabs().addAll(artifactTab, addTab, feedbackTab);
        root.setCenter(tabPane);

        Scene scene = new Scene(root, 1200, 800);
        MainApp.primaryStage.setScene(scene);
        com.museum.frontend.util.ThemeManager.applyTheme(scene);

        FadeTransition ft = new FadeTransition(Duration.millis(400), tabPane);
        ft.setFromValue(0); ft.setToValue(1);
        ft.play();
    }

    private static HBox buildAdminTopBar() {
        HBox bar = new HBox(16);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(14, 28, 14, 28));
        bar.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.bgNav() + ";" +
            "-fx-border-color: " + com.museum.frontend.util.ThemeManager.bgCard() + "; -fx-border-width: 0 0 1 0;"
        );

        Button backBtn = new Button("← Home");
        backBtn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: " + TEXT_MUTED() + ";" +
            "-fx-border-color: " + BORDER_GOLD() + "; -fx-border-radius: 4; -fx-background-radius: 4;" +
            "-fx-padding: 7 16 7 16; -fx-font-size: 12px; -fx-cursor: hand; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        backBtn.setOnAction(e -> HomeController.show());

        Label title = new Label("🔐  Admin Panel — Archive Management");
        title.setStyle(
            "-fx-text-fill: " + GOLD() + "; -fx-font-size: 17px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: " + TEXT_MUTED() + ";" +
            "-fx-border-color: " + SEPIA_DARK() + "; -fx-border-radius: 4; -fx-background-radius: 4;" +
            "-fx-padding: 7 16 7 16; -fx-font-size: 12px; -fx-cursor: hand; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        logoutBtn.setOnAction(e -> { AdminSession.logout(); showLoginScreen(); });

        bar.getChildren().addAll(backBtn, title, spacer, logoutBtn);
        return bar;
    }

    // ── ARTIFACT TABLE ────────────────────────────────────────────────────────
    @SuppressWarnings("unchecked")
    private static VBox buildArtifactTablePane() {
        VBox pane = new VBox(14);
        pane.setPadding(new Insets(20, 24, 24, 24));
        pane.setStyle("-fx-background-color: " + BG_PARCHMENT() + ";");

        table = new TableView<>();
        table.setStyle(
            "-fx-background-color: " + BG_CARD() + ";" +
            "-fx-border-color: " + BORDER_GOLD() + "; -fx-border-radius: 4;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<ArtifactModel, String> codeCol   = buildCol("Code",        "artifactCode", 100);
        TableColumn<ArtifactModel, String> nameCol   = buildCol("Name",        "name",         220);
        TableColumn<ArtifactModel, String> catCol    = buildCol("Category",    "categoryName", 130);
        TableColumn<ArtifactModel, String> dynCol    = buildCol("Dynasty",     "dynastyName",  130);
        TableColumn<ArtifactModel, String> matCol    = buildCol("Material",    "material",     110);
        TableColumn<ArtifactModel, String> periodCol = buildCol("Period",      "period",       140);

        TableColumn<ArtifactModel, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setMinWidth(160);
        actionsCol.setCellFactory(col -> new TableCell<>() {
            final Button editBtn = new Button("Edit");
            final Button delBtn  = new Button("Delete");
            {
                editBtn.setStyle(
                    "-fx-background-color: " + BORDER_GOLD() + "33; -fx-text-fill: " + GOLD() + ";" +
                    "-fx-border-color: " + BORDER_GOLD() + "; -fx-border-radius: 3; -fx-background-radius: 3;" +
                    "-fx-padding: 5 12 5 12; -fx-font-size: 11px; -fx-cursor: hand;"
                );
                delBtn.setStyle(
                    "-fx-background-color: #EF444433; -fx-text-fill: #EF4444;" +
                    "-fx-border-color: #EF4444; -fx-border-radius: 3; -fx-background-radius: 3;" +
                    "-fx-padding: 5 12 5 12; -fx-font-size: 11px; -fx-cursor: hand;"
                );
                editBtn.setOnAction(e -> {
                    ArtifactModel a = getTableView().getItems().get(getIndex());
                    showEditDialog(a);
                });
                delBtn.setOnAction(e -> {
                    ArtifactModel a = getTableView().getItems().get(getIndex());
                    confirmDelete(a);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); }
                else {
                    HBox box = new HBox(8, editBtn, delBtn);
                    box.setAlignment(Pos.CENTER);
                    setGraphic(box);
                }
            }
        });

        table.getColumns().addAll(codeCol, nameCol, catCol, dynCol, matCol, periodCol, actionsCol);

        Label loadingLbl = new Label("Loading artifacts…");
        loadingLbl.setStyle(
            "-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 14px;" +
            "-fx-font-style: italic; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        Button refreshBtn = new Button("⟳  Refresh");
        refreshBtn.setStyle(
            "-fx-background-color: " + BG_CARD() + "; -fx-text-fill: " + GOLD() + ";" +
            "-fx-border-color: " + BORDER_GOLD() + "; -fx-border-radius: 4; -fx-background-radius: 4;" +
            "-fx-padding: 8 18 8 18; -fx-font-size: 12px; -fx-cursor: hand;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        Runnable loadArtifacts = () -> {
            Thread t = new Thread(() -> {
                List<ArtifactModel> artifacts = ApiClient.getAllArtifacts();
                Platform.runLater(() -> {
                    table.getItems().setAll(artifacts);
                    loadingLbl.setText("Loaded " + artifacts.size() + " artifacts.");
                });
            });
            t.setDaemon(true);
            t.start();
        };

        refreshBtn.setOnAction(e -> loadArtifacts.run());
        loadArtifacts.run();

        pane.getChildren().addAll(new HBox(16, loadingLbl, refreshBtn), table);
        VBox.setVgrow(table, Priority.ALWAYS);
        return pane;
    }

    private static void showEditDialog(ArtifactModel artifact) {
        javafx.stage.Stage dialog = new javafx.stage.Stage();
        // FIX: set owner and modality so dialog stays in front and doesn't appear as separate taskbar entry
        dialog.initOwner(MainApp.primaryStage);
        dialog.initModality(javafx.stage.Modality.WINDOW_MODAL);
        dialog.setTitle("Edit Artifact \u2014 " + artifact.getName());
        dialog.setWidth(900);
        dialog.setHeight(600);
        ScrollPane formScroll = buildArtifactForm(artifact, true);
        Scene sc = new Scene(new BorderPane(formScroll), 900, 600);
        dialog.setScene(sc);
        dialog.show();
    }

    private static void confirmDelete(ArtifactModel artifact) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Artifact");
        alert.setHeaderText("Delete “" + artifact.getName() + "”?");
        alert.setContentText("This action cannot be undone.");
        alert.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                Thread t = new Thread(() -> {
                    boolean ok = ApiClient.deleteArtifact(artifact.getId());
                    Platform.runLater(() -> {
                        if (ok) table.getItems().remove(artifact);
                        else showAlert(Alert.AlertType.ERROR, "Error", "Could not delete artifact.");
                    });
                });
                t.setDaemon(true);
                t.start();
            }
        });
    }

    @SuppressWarnings("unchecked")
    private static <T> TableColumn<T, String> buildCol(String title, String property, int minWidth) {
        TableColumn<T, String> col = new TableColumn<>(title);
        col.setCellValueFactory(new PropertyValueFactory<>(property));
        col.setMinWidth(minWidth);
        col.setStyle("-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif; -fx-font-size: 12px;");
        return col;
    }

    // ── ADD / EDIT FORM ───────────────────────────────────────────────────────
    private static ScrollPane buildArtifactForm(ArtifactModel existing, boolean isEdit) {
        GridPane form = new GridPane();
        form.setHgap(16); form.setVgap(14);
        form.setPadding(new Insets(24));
        form.setStyle("-fx-background-color: " + BG_PARCHMENT() + ";");

        int row = 0;

        Label heading = new Label(isEdit ? "Edit Artifact" : "Add New Artifact");
        heading.setStyle(
            "-fx-text-fill: " + GOLD() + "; -fx-font-size: 20px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        form.add(heading, 0, row++, 4, 1);

        TextField codeField    = createField(existing != null ? existing.getArtifactCode() : "", "e.g. ART001");
        TextField nameField    = createField(existing != null ? existing.getName() : "", "Artifact name");
        TextField materialField = createField(existing != null ? existing.getMaterial() : "", "e.g. Bronze");
        TextField periodField  = createField(existing != null ? existing.getPeriod() : "", "e.g. 300 CE – 500 CE");
        TextField centuryField = createField(existing != null ? existing.getCentury() : "", "e.g. 4th Century CE");
        TextField museumField  = createField(existing != null ? existing.getMuseumName() : "", "Museum name");
        TextField deityField   = createField(existing != null ? existing.getDeityOrMotif() : "", "Deity / Motif");
        TextField sourceField  = createField(existing != null ? existing.getSourceUrl() : "", "Source URL");
        
        TextField imageUrlField = createField(existing != null ? existing.getResolvedImageUrl() : "", "Image URL or path");
        HBox imageInputBox = new HBox(8);
        Button browseBtn = new Button("Browse...");
        browseBtn.setStyle("-fx-background-color: " + com.museum.frontend.util.ThemeManager.accentLight() + "; -fx-text-fill: " + com.museum.frontend.util.ThemeManager.btnText() + "; -fx-border-color: #7C6B3A; -fx-border-radius: 3; -fx-background-radius: 3; -fx-cursor: hand; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif; -fx-font-size: 11px;");
        browseBtn.setOnAction(e -> {
            javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
            fc.setTitle("Select Artifact Image");
            fc.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif"));
            java.io.File file = fc.showOpenDialog(MainApp.primaryStage);
            if (file != null) {
                try {
                    // FIX: Copy to images/artifacts/ inside the JAR-relative folder,
                    // and store the path with a leading "/" so classpath lookup works.
                    java.io.File imagesDir = new java.io.File("images" + java.io.File.separator + "artifacts");
                    if (!imagesDir.exists()) imagesDir.mkdirs();
                    // Sanitize filename: replace spaces with underscores
                    String safeName = file.getName().replaceAll("\\s+", "_");
                    java.io.File destFile = new java.io.File(imagesDir, safeName);
                    if (!file.getAbsolutePath().equals(destFile.getAbsolutePath())) {
                        java.nio.file.Files.copy(file.toPath(), destFile.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    }
                    imageUrlField.setText("/images/artifacts/" + safeName);
                } catch (Exception ex) {
                    ex.printStackTrace();
                    imageUrlField.setText(file.getAbsolutePath());
                }
            }
        });
        HBox.setHgrow(imageUrlField, Priority.ALWAYS);
        imageInputBox.getChildren().addAll(imageUrlField, browseBtn);

        TextArea descArea = new TextArea(existing != null ? existing.getDescription() : "");
        descArea.setPromptText("Detailed description…");
        descArea.setPrefRowCount(4);
        styleInput(descArea);

        // Category combo
        ComboBox<CategoryModel> categoryCombo = new ComboBox<>();
        styleCombo(categoryCombo);
        Thread catThread = new Thread(() -> {
            List<CategoryModel> cats = ApiClient.getCategories();
            if (cats.isEmpty()) cats = ApiClient.deriveCategoriesFromArtifacts();
            final List<CategoryModel> finalCats = cats;
            Platform.runLater(() -> {
                categoryCombo.getItems().setAll(finalCats);
                if (existing != null) {
                    finalCats.stream().filter(c -> c.getId() != null &&
                            c.getId().equals(existing.getCategoryId()))
                            .findFirst().ifPresent(categoryCombo::setValue);
                }
            });
        });
        catThread.setDaemon(true); catThread.start();

        ComboBox<CategoryModel> dynastyCombo = new ComboBox<>();
        styleCombo(dynastyCombo);
        Thread dynThread = new Thread(() -> {
            List<CategoryModel> dyns = ApiClient.getDynasties();
            if (dyns.isEmpty()) dyns = ApiClient.deriveDynastiesFromArtifacts();
            final List<CategoryModel> finalDyns = dyns;
            Platform.runLater(() -> {
                dynastyCombo.getItems().setAll(finalDyns);
                if (existing != null) {
                    finalDyns.stream().filter(d -> d.getId() != null &&
                            d.getId().equals(existing.getDynastyId()))
                            .findFirst().ifPresent(dynastyCombo::setValue);
                }
            });
        });
        dynThread.setDaemon(true); dynThread.start();

        ComboBox<CategoryModel> regionCombo = new ComboBox<>();
        styleCombo(regionCombo);
        Thread regThread = new Thread(() -> {
            List<CategoryModel> regs = ApiClient.getRegions();
            Platform.runLater(() -> {
                regionCombo.getItems().setAll(regs);
                if (existing != null) {
                    regs.stream().filter(r -> r.getId() != null &&
                            r.getId().equals(existing.getRegionId()))
                            .findFirst().ifPresent(regionCombo::setValue);
                }
            });
        });
        regThread.setDaemon(true); regThread.start();

        addFormRow(form, row++, "Artifact Code *", codeField,     "Name *",        nameField);
        addFormRow(form, row++, "Material",        materialField, "Period",         periodField);
        addFormRow(form, row++, "Century",         centuryField,  "Museum",         museumField);
        addFormRow(form, row++, "Deity / Motif",   deityField,    "Source URL",     sourceField);
        addFormRow(form, row++, "Image URL",        imageInputBox, "Category",       categoryCombo);

        addFormLabel(form, row, 0, "Dynasty");
        form.add(dynastyCombo, 1, row);
        addFormLabel(form, row, 2, "Region");
        form.add(regionCombo, 3, row++);

        addFormLabel(form, row, 0, "Description");
        form.add(descArea, 1, row++, 3, 1);

        Label statusLbl = new Label("");
        statusLbl.setStyle("-fx-font-size: 13px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");

        Button saveBtn = new Button(isEdit ? "Update Artifact" : "Add Artifact");
        saveBtn.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.btnBg() + "; -fx-text-fill: " + com.museum.frontend.util.ThemeManager.btnText() + "; -fx-font-weight: bold;" +
            "-fx-font-size: 14px; -fx-padding: 12 32 12 32; -fx-background-radius: 4;" +
            "-fx-cursor: hand; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        saveBtn.setOnAction(e -> {
            if (nameField.getText().isBlank() || codeField.getText().isBlank()) {
                statusLbl.setText("Artifact Code and Name are required.");
                statusLbl.setStyle("-fx-text-fill: #EF4444; -fx-font-size: 13px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
                return;
            }
            ArtifactModel artifact = new ArtifactModel();
            artifact.setArtifactCode(codeField.getText().trim());
            artifact.setName(nameField.getText().trim());
            artifact.setMaterial(materialField.getText().trim());
            artifact.setPeriod(periodField.getText().trim());
            artifact.setCentury(centuryField.getText().trim());
            artifact.setMuseumName(museumField.getText().trim());
            artifact.setDeityOrMotif(deityField.getText().trim());
            artifact.setSourceUrl(sourceField.getText().trim());
            String imageValue = imageUrlField.getText().trim();
            artifact.setImageUrl(imageValue);
            artifact.setImagePath(imageValue);
            artifact.setDescription(descArea.getText().trim());
            if (categoryCombo.getValue() != null) artifact.setCategoryId(categoryCombo.getValue().getId());
            if (dynastyCombo.getValue()  != null) artifact.setDynastyId(dynastyCombo.getValue().getId());
            if (regionCombo.getValue()   != null) artifact.setRegionId(regionCombo.getValue().getId());

            Thread saveThread = new Thread(() -> {
                ArtifactModel result = isEdit
                    ? ApiClient.updateArtifact(existing.getId(), artifact)
                    : ApiClient.createArtifact(artifact);
                Platform.runLater(() -> {
                    if (result != null) {
                        statusLbl.setStyle("-fx-text-fill: #10B981; -fx-font-size: 13px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
                        statusLbl.setText("✦  Saved: " + result.getArtifactCode());
                    } else {
                        statusLbl.setStyle("-fx-text-fill: #EF4444; -fx-font-size: 13px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
                        statusLbl.setText("Save failed. Is the backend running?");
                    }
                });
            });
            saveThread.setDaemon(true);
            saveThread.start();
        });

        HBox btnRow = new HBox(20, saveBtn, statusLbl);
        btnRow.setAlignment(Pos.CENTER_LEFT);
        form.add(btnRow, 0, row, 4, 1);

        ScrollPane scroll = new ScrollPane(form);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: " + BG_PARCHMENT() + "; -fx-background: " + BG_PARCHMENT() + ";");
        return scroll;
    }

    // ── FEEDBACK ADMIN PANE ───────────────────────────────────────────────────
    private static ScrollPane buildFeedbackAdminPane() {
        VBox pane = new VBox(20);
        pane.setPadding(new Insets(28, 32, 32, 32));
        pane.setStyle("-fx-background-color: " + BG_PARCHMENT() + ";");

        Label heading = new Label("Visitor Feedback Overview");
        heading.setStyle(
            "-fx-text-fill: " + GOLD() + "; -fx-font-size: 22px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        // Summary
        Label summaryLbl = new Label("Loading summary…");
        summaryLbl.setStyle("-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 14px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");

        VBox feedbackList = new VBox(14);
        feedbackList.setMaxWidth(900);

        Thread t = new Thread(() -> {
            FeedbackSummary summary = ApiClient.getFeedbackSummary();
            List<FeedbackEntry> entries = ApiClient.getAllFeedback();
            Platform.runLater(() -> {
                if (summary != null && summary.getTotalCount() > 0) {
                    summaryLbl.setText(
                        String.format("⭐  Average: %.1f / 5  —  Total Reviews: %d",
                            summary.getAverageRating(), summary.getTotalCount())
                    );
                    summaryLbl.setStyle("-fx-text-fill: " + GOLD_LIGHT() + "; -fx-font-size: 15px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
                } else {
                    summaryLbl.setText("No feedback yet.");
                }
                if (entries == null || entries.isEmpty()) {
                    feedbackList.getChildren().add(new Label("No feedback entries found."));
                } else {
                    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");
                    for (FeedbackEntry fe : entries) {
                        HBox row = new HBox(24);
                        row.setPadding(new Insets(14, 18, 14, 18));
                        row.setStyle(
                            "-fx-background-color: " + BG_CARD() + ";" +
                            "-fx-border-color: " + BORDER_GOLD() + "88;" +
                            "-fx-border-radius: 4; -fx-background-radius: 4;"
                        );

                        VBox left = new VBox(5);
                        Label nameLbl = new Label(fe.getVisitorName());
                        nameLbl.setStyle("-fx-text-fill: " + TEXT_CREAM() + "; -fx-font-weight: bold; -fx-font-size: 13px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
                        Label dateLbl = new Label(fe.getCreatedAt() != null ? fe.getCreatedAt().format(fmt) : "");
                        dateLbl.setStyle("-fx-text-fill: " + SEPIA_DARK() + "; -fx-font-size: 11px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
                        left.getChildren().addAll(nameLbl, dateLbl);
                        left.setMinWidth(180);

                        Label starsLbl = new Label(buildStarString(fe.getRating()));
                        starsLbl.setStyle("-fx-text-fill: " + GOLD() + "; -fx-font-size: 16px;");
                        starsLbl.setMinWidth(90);

                        Label commentLbl = new Label(fe.getComment() != null ? fe.getComment() : "(No comment)");
                        commentLbl.setStyle("-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 12px; -fx-font-style: italic; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
                        commentLbl.setWrapText(true);
                        HBox.setHgrow(commentLbl, Priority.ALWAYS);

                        row.getChildren().addAll(left, starsLbl, commentLbl);
                        feedbackList.getChildren().add(row);
                    }
                }
            });
        });
        t.setDaemon(true);
        t.start();

        pane.getChildren().addAll(heading, summaryLbl, feedbackList);

        ScrollPane scroll = new ScrollPane(pane);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: " + BG_PARCHMENT() + "; -fx-background: " + BG_PARCHMENT() + ";");
        return scroll;
    }

    // ── HELPERS ───────────────────────────────────────────────────────────────

    private static String buildStarString(int rating) {
        String s = "★".repeat(Math.max(0, Math.min(5, rating)));
        while (s.length() < 5) s += "☆";
        return s;
    }

    private static void styleLoginField(TextInputControl f) {
        f.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.bgPrimary() + "; -fx-text-fill: " + TEXT_CREAM() + ";" +
            "-fx-border-color: " + BORDER_GOLD() + "; -fx-border-radius: 3; -fx-background-radius: 3;" +
            "-fx-padding: 10 14 10 14; -fx-font-size: 13px; -fx-prompt-text-fill: " + SEPIA_DARK() + ";" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
    }

    private static void styleInput(TextInputControl field) {
        field.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.bgPrimary() + "; -fx-text-fill: " + TEXT_CREAM() + ";" +
            "-fx-border-color: " + BORDER_GOLD() + "; -fx-border-radius: 3; -fx-background-radius: 3;" +
            "-fx-padding: 9 12 9 12; -fx-font-size: 12px; -fx-prompt-text-fill: " + SEPIA_DARK() + ";" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
    }

    private static TextField createField(String value, String prompt) {
        TextField field = new TextField(value != null ? value : "");
        field.setPromptText(prompt);
        styleInput(field);
        return field;
    }

    private static <T> void styleCombo(ComboBox<T> combo) {
        combo.setMaxWidth(Double.MAX_VALUE);
        combo.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.accentLight() + "; -fx-border-color: " + BORDER_GOLD() + ";" +
            "-fx-border-radius: 3; -fx-background-radius: 3; -fx-font-size: 12px;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        combo.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.toString());
                setStyle("-fx-text-fill: " + TEXT_CREAM() + "; -fx-background-color: " + com.museum.frontend.util.ThemeManager.bgNav() + ";");
            }
        });
        combo.setCellFactory(list -> new ListCell<>() {
            @Override protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.toString());
                setStyle("-fx-text-fill: " + com.museum.frontend.util.ThemeManager.accentLight() + "; -fx-background-color: " + com.museum.frontend.util.ThemeManager.bgCard() + ";");
            }
        });
    }

    private static void addFormRow(GridPane grid, int row, String l1, javafx.scene.Node f1,
                                   String l2, javafx.scene.Node f2) {
        addFormLabel(grid, row, 0, l1);
        grid.add(f1, 1, row);
        addFormLabel(grid, row, 2, l2);
        grid.add(f2, 3, row);
    }

    private static void addFormLabel(GridPane grid, int row, int col, String text) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 12px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        grid.add(lbl, col, row);
    }

    private static void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
