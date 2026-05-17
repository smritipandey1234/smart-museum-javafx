package com.museum.frontend;

import com.museum.frontend.controller.WelcomeController;
import com.museum.frontend.util.MusicPlayer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/**
 * Smart Museum Explorer - JavaFX Main Application
 * Entry point for the desktop frontend.
 */
public class MainApp extends Application {

    // Global stage reference so controllers can switch scenes
    public static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;

        // FIX: Null-safe font loading — stream may be null if font resource is absent
        try {
            var fontStream = MainApp.class.getResourceAsStream("/fonts/Cinzel-Regular.ttf");
            if (fontStream != null) {
                Font.loadFont(fontStream, 14);
            }
        } catch (Exception ignored) {
            // Font not available — system fonts will be used as fallback
        }

        // Set window properties
        stage.setTitle("Smart Museum Explorer");
        stage.setWidth(1200);
        stage.setHeight(800);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setResizable(true);

        // Start at Welcome Screen
        WelcomeController.show();

        stage.show();

        // ── AUTO-START background music ───────────────────────────────────────
        // MusicPlayer initialises lazily; play() is safe even if audio file is absent.
        MusicPlayer.getInstance().play();

        // Clean up MediaPlayer when the window is closed
        stage.setOnCloseRequest(e -> MusicPlayer.getInstance().dispose());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
