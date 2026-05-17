package com.museum.frontend.util;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URL;

/**
 * ─────────────────────────────────────────────────────────────────────────────
 *  AudioManager  —  Per-Artifact Background Music
 * ─────────────────────────────────────────────────────────────────────────────
 *
 *  Plays a unique audio track whenever an artifact detail screen opens, and
 *  stops it immediately when the user navigates away (Back button / screen switch).
 *
 *  KEY GUARANTEES:
 *   • Only ONE MediaPlayer instance is alive at any time — no overlapping audio.
 *   • The previous track is fully stopped and disposed before a new one starts.
 *   • Fails silently if an audio file is missing — the app never crashes.
 *   • Non-blocking: audio runs on JavaFX's internal media thread.
 *
 *  AUDIO FILE NAMING CONVENTION:
 *   • Default fallback  → /resources/audio/artifact_default.mp3
 *   • Per-artifact      → /resources/audio/artifact_<artifactId>.mp3
 *                         e.g. artifact_1.mp3, artifact_42.mp3
 *
 *  ADDING AUDIO FILES:
 *   1. Place .mp3 files in:  frontend/src/main/resources/audio/
 *   2. Name them:            artifact_<id>.mp3   (where <id> matches ArtifactModel.getId())
 *   3. Provide a fallback:   artifact_default.mp3   (used when no id-specific file exists)
 *
 *  USAGE:
 *   // When artifact detail screen opens:
 *   AudioManager.getInstance().playForArtifact(artifact.getId());
 *
 *   // When Back button is clicked or screen changes:
 *   AudioManager.getInstance().stopMusic();
 * ─────────────────────────────────────────────────────────────────────────────
 */
public class AudioManager {

    // ── Singleton ─────────────────────────────────────────────────────────────
    private static AudioManager instance;

    public static AudioManager getInstance() {
        if (instance == null) {
            instance = new AudioManager();
        }
        return instance;
    }

    private AudioManager() {}   // private constructor — use getInstance()

    // ── State ─────────────────────────────────────────────────────────────────
    private MediaPlayer currentPlayer;
    private Long        currentArtifactId;  // tracks which artifact is playing

    // ── Audio directory (classpath-relative) ──────────────────────────────────
    private static final String AUDIO_DIR     = "/audio/";
    private static final String FILE_PREFIX   = "artifact_";
    private static final String FILE_EXT      = ".mp3";
    private static final String DEFAULT_TRACK = AUDIO_DIR + FILE_PREFIX + "default" + FILE_EXT;

    // ── Public API ─────────────────────────────────────────────────────────────

    /**
     * Starts music for the given artifact.
     *
     * Lookup order:
     *   1. /audio/artifact_<artifactId>.mp3   — artifact-specific track
     *   2. /audio/artifact_default.mp3        — shared fallback track
     *   3. Silent (no crash)                  — if both are absent
     *
     * If the same artifact is already playing, this is a no-op (no restart).
     *
     * @param artifactId  the ID of the artifact being displayed
     */
    public void playForArtifact(Long artifactId) {
        // No-op if same artifact is already playing
        if (artifactId != null && artifactId.equals(currentArtifactId) && isPlaying()) {
            return;
        }

        // Stop whatever is currently playing
        stopMusic();

        // Resolve the audio file URL
        URL audioUrl = resolveAudioUrl(artifactId);
        if (audioUrl == null) {
            System.out.println("[AudioManager] No audio file found for artifact id=" + artifactId
                + ". Skipping playback.");
            return;
        }

        try {
            Media  media  = new Media(audioUrl.toExternalForm());
            MediaPlayer player = new MediaPlayer(media);

            // Loop the track while on the artifact screen
            player.setCycleCount(MediaPlayer.INDEFINITE);

            // Gentle volume — won't overpower the UI
            player.setVolume(0.5);

            // Graceful error handling — never propagate to the UI
            player.setOnError(() -> {
                System.err.println("[AudioManager] MediaPlayer error for artifact "
                    + artifactId + ": " + player.getError().getMessage());
            });

            // Fade in on ready
            player.setOnReady(() -> {
                player.setVolume(0.0);
                fadeIn(player, 0.5, 1500);   // fade to 50% over 1.5 s
                player.play();
            });

            currentPlayer     = player;
            currentArtifactId = artifactId;

            System.out.println("[AudioManager] Playing: " + audioUrl.toExternalForm());

        } catch (Exception e) {
            System.err.println("[AudioManager] Failed to start audio for artifact "
                + artifactId + ": " + e.getMessage());
        }
    }

    /**
     * Stops and releases the current audio track immediately.
     * Safe to call when no audio is playing.
     */
    public void stopMusic() {
        if (currentPlayer != null) {
            try {
                currentPlayer.stop();
                currentPlayer.dispose();
            } catch (Exception ignored) {
                // Dispose should never throw, but guard defensively
            }
            currentPlayer     = null;
            currentArtifactId = null;
        }
    }

    /**
     * Plays a music file directly by classpath path (e.g. "/audio/my_track.mp3").
     * Stops any currently playing track first.
     *
     * @param classpathPath  resource path from the classpath root
     */
    public void playMusic(String classpathPath) {
        stopMusic();

        URL url = AudioManager.class.getResource(classpathPath);
        if (url == null) {
            System.err.println("[AudioManager] playMusic() — file not found: " + classpathPath);
            return;
        }

        try {
            Media       media  = new Media(url.toExternalForm());
            MediaPlayer player = new MediaPlayer(media);
            player.setCycleCount(MediaPlayer.INDEFINITE);
            player.setVolume(0.5);
            player.setOnError(() ->
                System.err.println("[AudioManager] Error playing " + classpathPath
                    + ": " + player.getError().getMessage())
            );
            player.play();
            currentPlayer     = player;
            currentArtifactId = null;
        } catch (Exception e) {
            System.err.println("[AudioManager] playMusic() failed: " + e.getMessage());
        }
    }

    /** @return true if audio is currently loaded and playing */
    public boolean isPlaying() {
        return currentPlayer != null
            && currentPlayer.getStatus() == MediaPlayer.Status.PLAYING;
    }

    /**
     * Cleans up all resources.
     * Call on application exit to avoid native-media resource leaks.
     */
    public void dispose() {
        stopMusic();
        instance = null;
    }

    // ── Private Helpers ────────────────────────────────────────────────────────

    /**
     * Resolves the best available audio URL for the given artifact ID.
     *
     * Lookup order:
     *   /audio/artifact_<id>.mp3  →  /audio/artifact_default.mp3  →  null
     */
    private URL resolveAudioUrl(Long artifactId) {
        // 1. Try artifact-specific file
        if (artifactId != null) {
            String specificPath = AUDIO_DIR + FILE_PREFIX + artifactId + FILE_EXT;
            URL url = AudioManager.class.getResource(specificPath);
            if (url != null) return url;
        }

        // 2. Fall back to the shared default track
        URL defaultUrl = AudioManager.class.getResource(DEFAULT_TRACK);
        if (defaultUrl != null) return defaultUrl;

        // 3. No audio file found
        return null;
    }

    /**
     * Fades the volume from 0 to {@code targetVolume} over {@code durationMs} ms.
     * Runs on a daemon thread — does not block the JavaFX thread.
     */
    private void fadeIn(MediaPlayer player, double targetVolume, int durationMs) {
        int    steps = 50;
        long   delay = durationMs / steps;
        double step  = targetVolume / steps;

        Thread t = new Thread(() -> {
            double vol = 0.0;
            for (int i = 0; i <= steps; i++) {
                final double v = Math.min(targetVolume, vol);
                javafx.application.Platform.runLater(() -> {
                    if (player != null
                            && player.getStatus() != MediaPlayer.Status.DISPOSED) {
                        player.setVolume(v);
                    }
                });
                vol += step;
                try { Thread.sleep(delay); } catch (InterruptedException ignored) {}
            }
        });
        t.setDaemon(true);
        t.start();
    }
}
