package com.museum.frontend.util;

import javafx.application.Platform;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URL;

/**
 * ─────────────────────────────────────────────────────────────────────────────
 *  MusicPlayer  —  Background Museum Music (Singleton)
 * ─────────────────────────────────────────────────────────────────────────────
 *
 *  Manages the looping background classical music for the museum.
 *  Music is ON by default and starts automatically when the app launches.
 *
 *  AUDIO FILE:
 *    Primary   → /audio/museum_music.mp3
 *    Fallback1 → /audio/background_music.mp3
 *    Fallback2 → /audio/background_music.wav
 *
 *  PUBLIC API:
 *    MusicPlayer.getInstance().play();         // start / resume from beginning
 *    MusicPlayer.getInstance().stop();         // stop cleanly
 *    MusicPlayer.getInstance().toggle();       // flip ON ↔ OFF, returns new state
 *    MusicPlayer.getInstance().isPlaying();    // true if music is currently playing
 *    MusicPlayer.getInstance().isMusicOn();    // true if user wants music ON
 *    MusicPlayer.getInstance().dispose();      // cleanup on app exit
 *
 *  TOGGLE BUTTON INTEGRATION:
 *    The toggle button lives in every top-bar via MusicButtonFactory.create().
 *    It always reflects the current state ("🔊 Music: ON" / "🔇 Music: OFF").
 *
 *  THREADING:
 *    All MediaPlayer calls are safe to invoke from any thread.
 *    Platform.runLater() is used for volume-fade steps.
 * ─────────────────────────────────────────────────────────────────────────────
 */
public class MusicPlayer {

    // ── Audio file lookup order ───────────────────────────────────────────────
    private static final String[] AUDIO_CANDIDATES = {
        "/audio/museum_music.mp3",
        "/audio/background_music.mp3",
        "/audio/background_music.wav"
    };

    private static final double TARGET_VOLUME = 0.45;
    private static final int    FADE_STEPS     = 60;
    private static final int    FADE_MILLIS    = 2500;  // 2.5 s fade-in

    // ── Singleton ─────────────────────────────────────────────────────────────
    private static volatile MusicPlayer instance;

    public static MusicPlayer getInstance() {
        if (instance == null) {
            synchronized (MusicPlayer.class) {
                if (instance == null) {
                    instance = new MusicPlayer();
                }
            }
        }
        return instance;
    }

    // ── State ─────────────────────────────────────────────────────────────────
    private MediaPlayer mediaPlayer;
    private boolean     initialised = false;
    private boolean     musicOn     = true;   // user preference: ON by default

    // ── Constructor ───────────────────────────────────────────────────────────
    private MusicPlayer() {
        init();
    }

    // ── Initialisation ────────────────────────────────────────────────────────
    private void init() {
        URL resource = resolveAudioUrl();
        if (resource == null) {
            System.err.println("[MusicPlayer] No background music file found.");
            System.err.println("[MusicPlayer] Place museum_music.mp3 at: src/main/resources/audio/museum_music.mp3");
            return;
        }

        try {
            System.out.println("[MusicPlayer] Loading: " + resource.toExternalForm());
            Media media = new Media(resource.toExternalForm());
            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);   // loop forever
            mediaPlayer.setVolume(0.0);                           // start silent; fade in on ready

            mediaPlayer.setOnReady(() -> {
                System.out.println("[MusicPlayer] Ready. Starting playback.");
                mediaPlayer.play();
                fadeVolume(0.0, TARGET_VOLUME, FADE_MILLIS);
            });

            mediaPlayer.setOnError(() ->
                System.err.println("[MusicPlayer] MediaPlayer error: "
                    + mediaPlayer.getError().getMessage())
            );

            initialised = true;

        } catch (Exception e) {
            System.err.println("[MusicPlayer] Failed to initialise: " + e.getMessage());
        }
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Start (or restart from beginning) background music.
     * Only takes effect if user preference is ON.
     */
    public void play() {
        if (!initialised || mediaPlayer == null) return;
        musicOn = true;
        mediaPlayer.stop();
        mediaPlayer.seek(javafx.util.Duration.ZERO);
        mediaPlayer.setVolume(0.0);
        mediaPlayer.play();
        fadeVolume(0.0, TARGET_VOLUME, FADE_MILLIS);
        System.out.println("[MusicPlayer] Music started.");
    }

    /**
     * Stop background music cleanly (user turned it off).
     */
    public void stop() {
        if (!initialised || mediaPlayer == null) return;
        musicOn = false;
        mediaPlayer.stop();
        System.out.println("[MusicPlayer] Music stopped.");
    }

    /**
     * Pause without changing user preference (used when leaving screen temporarily).
     */
    public void pause() {
        if (!initialised || mediaPlayer == null) return;
        mediaPlayer.pause();
    }

    /**
     * Resume if user preference is ON.
     */
    public void resume() {
        if (!initialised || mediaPlayer == null || !musicOn) return;
        mediaPlayer.play();
    }

    /**
     * Toggle music ON ↔ OFF.
     * When turned ON:  starts from beginning with fade-in.
     * When turned OFF: stops cleanly.
     *
     * @return true if music is now ON, false if now OFF
     */
    public boolean toggle() {
        if (musicOn) {
            stop();
        } else {
            play();
        }
        return musicOn;
    }

    /**
     * @return true if music is currently playing (MediaPlayer is in PLAYING status)
     */
    public boolean isPlaying() {
        return initialised
            && mediaPlayer != null
            && mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING;
    }

    /**
     * @return true if the user's music preference is ON (even if fading in)
     */
    public boolean isMusicOn() {
        return musicOn;
    }

    /**
     * @return true if MediaPlayer was successfully initialised
     */
    public boolean isInitialised() {
        return initialised;
    }

    /** Adjust volume (0.0 – 1.0). */
    public void setVolume(double volume) {
        if (mediaPlayer != null) {
            mediaPlayer.setVolume(Math.max(0.0, Math.min(1.0, volume)));
        }
    }

    /**
     * Dispose all resources. Call on app exit.
     */
    public void dispose() {
        if (mediaPlayer != null) {
            try {
                mediaPlayer.stop();
                mediaPlayer.dispose();
            } catch (Exception ignored) {}
            mediaPlayer = null;
        }
        initialised = false;
        instance    = null;
    }

    // ── Private Helpers ───────────────────────────────────────────────────────

    /**
     * Finds the first available audio file from AUDIO_CANDIDATES.
     * Uses ClassLoader (works in named modules + packaged JARs).
     */
    private static URL resolveAudioUrl() {
        ClassLoader cl = MusicPlayer.class.getClassLoader();
        for (String path : AUDIO_CANDIDATES) {
            // ClassLoader.getResource() does not take a leading "/"
            String clKey = path.startsWith("/") ? path.substring(1) : path;
            URL url = cl.getResource(clKey);
            if (url == null) {
                // Fallback: try Class.getResource() with leading "/"
                url = MusicPlayer.class.getResource(path);
            }
            if (url != null) {
                System.out.println("[MusicPlayer] Found audio: " + path);
                return url;
            }
        }
        return null;
    }

    /**
     * Fades volume from {@code from} to {@code to} over {@code millis} ms.
     * Runs on a daemon thread; uses Platform.runLater() for FX-thread safety.
     */
    private void fadeVolume(double from, double to, int millis) {
        if (mediaPlayer == null) return;
        final MediaPlayer player = mediaPlayer;   // capture ref for lambda safety
        long   delay = Math.max(1, millis / FADE_STEPS);
        double step  = (to - from) / FADE_STEPS;

        Thread t = new Thread(() -> {
            double current = from;
            for (int i = 0; i <= FADE_STEPS; i++) {
                final double vol = Math.max(0.0, Math.min(1.0, current));
                Platform.runLater(() -> {
                    if (player != null
                            && player.getStatus() != MediaPlayer.Status.DISPOSED) {
                        player.setVolume(vol);
                    }
                });
                current += step;
                try { Thread.sleep(delay); } catch (InterruptedException ignored) { break; }
            }
        });
        t.setDaemon(true);
        t.setName("MusicPlayer-Fade");
        t.start();
    }
}
