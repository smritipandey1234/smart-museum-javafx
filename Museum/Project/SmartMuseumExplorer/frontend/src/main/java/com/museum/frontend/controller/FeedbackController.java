package com.museum.frontend.controller;

import com.museum.frontend.MainApp;
import com.museum.frontend.util.ApiClient;
import com.museum.frontend.util.FeedbackEntry;
import com.museum.frontend.util.FeedbackSummary;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.util.List;

/**
 * Feedback & Rating Screen.
 * Visitors can submit a name, comment, and 1-5 star rating.
 * Shows all past feedback and average rating.
 */
public class FeedbackController {

    // MODIFICATION: Background and text colors updated to light pastel palette (was dark brown/parchment theme)
    private static String BG_PARCHMENT() { return com.museum.frontend.util.ThemeManager.bgPrimary(); }
    private static String BG_CARD() { return com.museum.frontend.util.ThemeManager.bgCard(); }
    private static String GOLD() { return com.museum.frontend.util.ThemeManager.accent(); }
    private static String GOLD_LIGHT() { return com.museum.frontend.util.ThemeManager.accentLight(); }
    private static String SEPIA_DARK() { return com.museum.frontend.util.ThemeManager.textMuted(); }
    private static String TEXT_CREAM() { return com.museum.frontend.util.ThemeManager.textPrimary(); }
    private static String TEXT_MUTED() { return com.museum.frontend.util.ThemeManager.textMuted(); }
    private static String BORDER_GOLD() { return com.museum.frontend.util.ThemeManager.borderColor(); }

    private static int selectedRating = 0;
    private static Label[] starLabels = new Label[5];

    public static void show() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + BG_PARCHMENT() + ";");

        root.setTop(buildTopBar());

        VBox content = new VBox(0);
        content.setStyle("-fx-background-color: " + BG_PARCHMENT() + ";");
        content.getChildren().addAll(
            buildFormSection(),
            buildFeedbackListSection()
        );

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background-color: " + BG_PARCHMENT() + "; -fx-background: " + BG_PARCHMENT() + ";");
        root.setCenter(scroll);

        Scene scene = new Scene(root, 1200, 800);
        MainApp.primaryStage.setScene(scene);
        com.museum.frontend.util.ThemeManager.applyTheme(scene);

        FadeTransition ft = new FadeTransition(Duration.millis(500), content);
        ft.setFromValue(0); ft.setToValue(1);
        ft.play();
    }

    private static HBox buildTopBar() {
        HBox bar = new HBox(16);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(14, 28, 14, 28));
        bar.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.bgNav() + ";" +
            "-fx-border-color: " + com.museum.frontend.util.ThemeManager.bgCard() + "; -fx-border-width: 0 0 1 0;"
        );

        Button backBtn = new Button("← Back to Museum");
        backBtn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: " + TEXT_MUTED() + ";" +
            "-fx-border-color: " + BORDER_GOLD() + "; -fx-border-radius: 4; -fx-background-radius: 4;" +
            "-fx-padding: 7 18 7 18; -fx-font-size: 12px; -fx-cursor: hand;" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        backBtn.setOnAction(e -> WelcomeController.show());

        Label title = new Label("🏛  Visitor Feedback & Reviews");
        title.setStyle(
            "-fx-text-fill: " + GOLD() + "; -fx-font-size: 18px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Cinzel', 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );

        bar.getChildren().addAll(backBtn, title);
        return bar;
    }

    // ── SUBMISSION FORM ───────────────────────────────────────────────────────
    private static VBox buildFormSection() {
        VBox section = new VBox(24);
        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(50, 60, 50, 60));
        section.setStyle("-fx-background-color: " + BG_PARCHMENT() + ";");

        Label heading = new Label("Share Your Experience");
        heading.setStyle(
            "-fx-text-fill: " + GOLD() + "; -fx-font-size: 28px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Cinzel', 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        Label sub = new Label("Your feedback helps us preserve and present heritage better.");
        sub.setStyle("-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 13px; -fx-font-style: italic; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        Label div = new Label("━━━━━  ◆  ━━━━━");
        div.setStyle("-fx-text-fill: " + BORDER_GOLD() + "; -fx-font-size: 11px;");

        // Form card
        VBox card = new VBox(20);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(36, 40, 36, 40));
        card.setMaxWidth(700);
        card.setStyle(
            "-fx-background-color: " + BG_CARD() + ";" +
            "-fx-border-color: " + com.museum.frontend.util.ThemeManager.bgCard() + "-hover;" +
            "-fx-border-radius: 4; -fx-background-radius: 4;" +
            "-fx-effect: dropshadow(gaussian, #00000022, 12, 0, 0, 4);"
        );

        // Name
        Label nameLbl = new Label("Your Name");
        nameLbl.setStyle("-fx-text-fill: " + GOLD() + "; -fx-font-size: 13px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        TextField nameField = new TextField();
        nameField.setPromptText("Enter your name...");
        styleTextField(nameField);
        nameField.setMaxWidth(Double.MAX_VALUE);

        // Comment
        Label commentLbl = new Label("Your Comment");
        commentLbl.setStyle("-fx-text-fill: " + GOLD() + "; -fx-font-size: 13px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        TextArea commentArea = new TextArea();
        commentArea.setPromptText("Tell us about your experience...");
        commentArea.setPrefRowCount(4);
        styleTextArea(commentArea);
        commentArea.setMaxWidth(Double.MAX_VALUE);

        // Star rating
        Label ratingLbl = new Label("Your Rating");
        ratingLbl.setStyle("-fx-text-fill: " + GOLD() + "; -fx-font-size: 13px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");

        HBox starsRow = new HBox(10);
        starsRow.setAlignment(Pos.CENTER_LEFT);
        selectedRating = 0;
        starLabels = new Label[5];

        for (int i = 1; i <= 5; i++) {
            final int val = i;
            Label star = new Label("☆");
            star.setStyle("-fx-font-size: 32px; -fx-text-fill: " + SEPIA_DARK() + "; -fx-cursor: hand;");
            star.setOnMouseEntered(e -> highlightStars(val));
            star.setOnMouseExited(e -> highlightStars(selectedRating));
            star.setOnMouseClicked(e -> {
                selectedRating = val;
                highlightStars(val);
            });
            starLabels[i - 1] = star;
            starsRow.getChildren().add(star);
        }

        Label ratingHint = new Label("  Click to rate");
        ratingHint.setStyle("-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 12px; -fx-font-style: italic; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        starsRow.getChildren().add(ratingHint);

        // Status label
        Label statusLbl = new Label("");
        statusLbl.setStyle("-fx-font-size: 13px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        statusLbl.setWrapText(true);

        // Submit button
        Button submitBtn = new Button("✦  Submit Feedback");
        submitBtn.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.btnBg() + "; -fx-text-fill: " + com.museum.frontend.util.ThemeManager.btnText() + "; -fx-font-weight: bold;" +
            "-fx-font-size: 14px; -fx-padding: 12 36 12 36; -fx-background-radius: 4;" +
            "-fx-cursor: hand; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        submitBtn.setOnMouseEntered(e -> submitBtn.setStyle(
            "-fx-background-color: #E0D4FF; -fx-text-fill: " + com.museum.frontend.util.ThemeManager.btnText() + "; -fx-font-weight: bold;" +
            "-fx-font-size: 14px; -fx-padding: 12 36 12 36; -fx-background-radius: 4;" +
            "-fx-cursor: hand; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;" +
            "-fx-effect: dropshadow(gaussian, " + GOLD() + "88, 14, 0.2, 0, 0);"
        ));
        submitBtn.setOnMouseExited(e -> submitBtn.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.btnBg() + "; -fx-text-fill: " + com.museum.frontend.util.ThemeManager.btnText() + "; -fx-font-weight: bold;" +
            "-fx-font-size: 14px; -fx-padding: 12 36 12 36; -fx-background-radius: 4;" +
            "-fx-cursor: hand; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        ));

        submitBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            String comment = commentArea.getText().trim();
            if (name.isEmpty()) {
                statusLbl.setStyle("-fx-text-fill: #EF4444; -fx-font-size: 13px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
                statusLbl.setText("⚠  Please enter your name.");
                return;
            }
            if (selectedRating == 0) {
                statusLbl.setStyle("-fx-text-fill: #EF4444; -fx-font-size: 13px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
                statusLbl.setText("⚠  Please select a star rating.");
                return;
            }
            submitBtn.setDisable(true);
            submitBtn.setText("Submitting...");

            Thread t = new Thread(() -> {
                boolean success = ApiClient.submitFeedback(name, comment, selectedRating);
                Platform.runLater(() -> {
                    if (success) {
                        statusLbl.setStyle("-fx-text-fill: #10B981; -fx-font-size: 13px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
                        statusLbl.setText("✦  Thank you! Your feedback has been recorded.");
                        nameField.clear();
                        commentArea.clear();
                        selectedRating = 0;
                        highlightStars(0);
                        // Reload page to show new feedback
                        FeedbackController.show();
                    } else {
                        statusLbl.setStyle("-fx-text-fill: #EF4444; -fx-font-size: 13px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
                        statusLbl.setText("✦  Could not submit feedback. Please check backend is running.");
                        submitBtn.setDisable(false);
                        submitBtn.setText("✦  Submit Feedback");
                    }
                });
            });
            t.setDaemon(true);
            t.start();
        });

        card.getChildren().addAll(
            nameLbl, nameField,
            commentLbl, commentArea,
            ratingLbl, starsRow,
            statusLbl, submitBtn
        );

        section.getChildren().addAll(heading, sub, div, card);
        return section;
    }

    // ── FEEDBACK LIST ─────────────────────────────────────────────────────────
    private static VBox buildFeedbackListSection() {
        VBox section = new VBox(24);
        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(40, 60, 60, 60));
        section.setStyle("-fx-background-color: " + com.museum.frontend.util.ThemeManager.bgNav() + ";");

        Label heading = new Label("Visitor Reviews");
        heading.setStyle(
            "-fx-text-fill: " + GOLD() + "; -fx-font-size: 24px; -fx-font-weight: bold;" +
            "-fx-font-family: 'Cinzel', 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
        Label div = new Label("━━━━━  ◆  ━━━━━");
        div.setStyle("-fx-text-fill: " + BORDER_GOLD() + "; -fx-font-size: 11px;");

        // Summary label
        Label summaryLbl = new Label("Loading reviews...");
        summaryLbl.setStyle("-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 13px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");

        VBox listBox = new VBox(16);
        listBox.setMaxWidth(800);

        section.getChildren().addAll(heading, div, summaryLbl, listBox);

        // Load feedback async
        Thread t = new Thread(() -> {
            FeedbackSummary summary = ApiClient.getFeedbackSummary();
            List<FeedbackEntry> entries = ApiClient.getAllFeedback();
            Platform.runLater(() -> {
                if (summary != null) {
                    String stars = buildStarDisplay(summary.getAverageRating());
                    summaryLbl.setStyle("-fx-text-fill: " + GOLD_LIGHT() + "; -fx-font-size: 15px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
                    summaryLbl.setText(stars + String.format("  %.1f out of 5  (based on %d visitors)",
                        summary.getAverageRating(), summary.getTotalCount()));
                }
                if (entries == null || entries.isEmpty()) {
                    Label noLbl = new Label("Be the first to leave a review above!");
                    noLbl.setStyle("-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 13px; -fx-font-style: italic; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
                    listBox.getChildren().add(noLbl);
                } else {
                    for (FeedbackEntry fe : entries) {
                        listBox.getChildren().add(buildFeedbackCard(fe));
                    }
                }
            });
        });
        t.setDaemon(true);
        t.start();

        return section;
    }

    private static VBox buildFeedbackCard(FeedbackEntry fe) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20, 24, 20, 24));
        card.setMaxWidth(800);
        card.setStyle(
            "-fx-background-color: " + BG_CARD() + ";" +
            "-fx-border-color: " + com.museum.frontend.util.ThemeManager.bgCard() + "-hover;" +
            "-fx-border-radius: 4; -fx-background-radius: 4;" +
            "-fx-effect: dropshadow(gaussian, #00000015, 8, 0, 0, 2);"
        );

        HBox header = new HBox(16);
        header.setAlignment(Pos.CENTER_LEFT);

        Label nameLbl = new Label(fe.getVisitorName());
        nameLbl.setStyle("-fx-text-fill: " + TEXT_CREAM() + "; -fx-font-size: 14px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");

        Region spc = new Region();
        HBox.setHgrow(spc, Priority.ALWAYS);

        Label starsLbl = new Label(buildStarDisplay(fe.getRating()));
        starsLbl.setStyle("-fx-text-fill: " + GOLD() + "; -fx-font-size: 16px;");

        Label dateLbl = new Label(fe.getCreatedAt() != null ? fe.getCreatedAt().toString().substring(0, 10) : "");
        dateLbl.setStyle("-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 11px; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");

        header.getChildren().addAll(nameLbl, spc, starsLbl, dateLbl);

        Label sep = new Label("── ◆ ──");
        sep.setStyle("-fx-text-fill: " + SEPIA_DARK() + "; -fx-font-size: 10px;");

        Label commentLbl = new Label(fe.getComment() != null && !fe.getComment().isBlank()
            ? "\"" + fe.getComment() + "\""
            : "(No comment)");
        commentLbl.setStyle("-fx-text-fill: " + TEXT_MUTED() + "; -fx-font-size: 13px; -fx-font-style: italic; -fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;");
        commentLbl.setWrapText(true);
        commentLbl.setMaxWidth(750);

        card.getChildren().addAll(header, sep, commentLbl);
        return card;
    }

    // ── HELPERS ───────────────────────────────────────────────────────────────
    private static void highlightStars(int count) {
        for (int i = 0; i < 5; i++) {
            if (starLabels[i] == null) continue;
            if (i < count) {
                starLabels[i].setText("★");
                starLabels[i].setStyle("-fx-font-size: 32px; -fx-text-fill: " + GOLD() + "; -fx-cursor: hand;");
            } else {
                starLabels[i].setText("☆");
                starLabels[i].setStyle("-fx-font-size: 32px; -fx-text-fill: " + SEPIA_DARK() + "; -fx-cursor: hand;");
            }
        }
    }

    private static String buildStarDisplay(double rating) {
        int full = (int) Math.floor(rating);
        boolean half = (rating - full) >= 0.4;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < full; i++) sb.append("★");
        if (half) sb.append("☆");
        while (sb.length() < 5) sb.append("☆");
        return sb.toString();
    }

    private static void styleTextField(TextField f) {
        f.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.bgPrimary() + "; -fx-text-fill: " + TEXT_CREAM() + ";" +
            "-fx-border-color: " + BORDER_GOLD() + "; -fx-border-radius: 3; -fx-background-radius: 3;" +
            "-fx-padding: 10 14 10 14; -fx-font-size: 13px; -fx-prompt-text-fill: " + SEPIA_DARK() + ";" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif;"
        );
    }

    private static void styleTextArea(TextArea ta) {
        ta.setStyle(
            "-fx-background-color: " + com.museum.frontend.util.ThemeManager.bgPrimary() + "; -fx-text-fill: " + TEXT_CREAM() + ";" +
            "-fx-border-color: " + BORDER_GOLD() + "; -fx-border-radius: 3; -fx-background-radius: 3;" +
            "-fx-padding: 10 14 10 14; -fx-font-size: 13px; -fx-prompt-text-fill: " + SEPIA_DARK() + ";" +
            "-fx-font-family: 'Segoe UI', 'Roboto', 'Helvetica', sans-serif; -fx-wrap-text: true;"
        );
    }
}
