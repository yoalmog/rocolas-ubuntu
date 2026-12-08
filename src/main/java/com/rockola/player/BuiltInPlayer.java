package com.rockola.player;

import com.rockola.model.MediaItem;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.util.Duration;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Built-in JavaFX media player (audio + video) with queue management,
 * pause/seek controls, and automatic FFmpeg cache fallback for legacy codecs.
 */
public class BuiltInPlayer {
    private static final Set<String> NEEDS_TRANSCODE_EXTS = Set.of(
            ".avi", ".mpg", ".mpeg", ".mkv", ".wmv", ".webm", ".mov", ".ogg", ".flac"
    );

    private final MediaView mediaView = new MediaView();
    private final ObservableList<MediaItem> queue = FXCollections.observableArrayList();
    private final ObjectProperty<MediaItem> currentTrack = new SimpleObjectProperty<>();
    private final StringProperty statusText = new SimpleStringProperty("מוכן / Ready");
    private final ObjectProperty<Duration> currentTime = new SimpleObjectProperty<>(Duration.ZERO);
    private final ObjectProperty<Duration> totalDuration = new SimpleObjectProperty<>(Duration.ZERO);
    private final BooleanProperty paused = new SimpleBooleanProperty(false);

    private final Path cacheDir = Path.of(System.getProperty("user.home"), ".rockola-ubuntu", "cache");
    private final ExecutorService transcodeExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "ffmpeg-transcode");
        t.setDaemon(true);
        return t;
    });

    private MediaPlayer activePlayer;
    private double volume = 0.85;
    private volatile long playGeneration = 0;

    public MediaView getMediaView() { return mediaView; }
    public ObservableList<MediaItem> getQueue() { return queue; }
    public ObjectProperty<MediaItem> currentTrackProperty() { return currentTrack; }
    public StringProperty statusTextProperty() { return statusText; }
    public ObjectProperty<Duration> currentTimeProperty() { return currentTime; }
    public ObjectProperty<Duration> totalDurationProperty() { return totalDuration; }
    public BooleanProperty pausedProperty() { return paused; }

    public void setVolumePercent(int percent) {
        this.volume = Math.max(0.0, Math.min(1.0, percent / 100.0));
        if (activePlayer != null) {
            activePlayer.setVolume(this.volume);
        }
    }

    public int getVolumePercent() {
        return (int) Math.round(volume * 100.0);
    }

    public void enqueue(MediaItem item) {
        if (item == null) {
            return;
        }
        if (activePlayer == null && currentTrack.get() == null && queue.isEmpty()) {
            playNow(item);
        } else {
            queue.add(item);
        }
    }

    public void removeAt(int index) {
        if (index >= 0 && index < queue.size()) {
            queue.remove(index);
        }
    }

    public void removeLastQueued() {
        if (!queue.isEmpty()) {
            queue.remove(queue.size() - 1);
        } else if (activePlayer != null) {
            stop();
        }
    }

    public void skipNext() {
        if (!queue.isEmpty()) {
            MediaItem next = queue.remove(0);
            playNow(next);
        } else {
            stop();
        }
    }

    public void togglePause() {
        if (activePlayer == null) {
            return;
        }
        if (paused.get()) {
            activePlayer.play();
            paused.set(false);
            MediaItem item = currentTrack.get();
            if (item != null) {
                statusText.set("מנגן: " + item.title());
            }
        } else {
            activePlayer.pause();
            paused.set(true);
            MediaItem item = currentTrack.get();
            if (item != null) {
                statusText.set("מושהה: " + item.title());
            }
        }
    }

    public void seekTo(Duration target) {
        if (activePlayer != null && target != null) {
            activePlayer.seek(target);
        }
    }

    public void playNow(MediaItem item) {
        disposeActivePlayer();
        final long gen = ++playGeneration;
        currentTrack.set(item);
        paused.set(false);
        currentTime.set(Duration.ZERO);
        totalDuration.set(Duration.ZERO);

        if (NEEDS_TRANSCODE_EXTS.contains(item.extension().toLowerCase())) {
            transcodeAndPlay(item, gen);
        } else {
            startMediaUri(item, item.filePath(), gen, true);
        }
    }

    private void startMediaUri(MediaItem item, Path playablePath, long gen, boolean allowFallback) {
        if (gen != playGeneration) {
            return;
        }
        statusText.set("טוען: " + item.title());
        try {
            Media media = new Media(playablePath.toUri().toString());
            MediaPlayer player = new MediaPlayer(media);
            player.setVolume(volume);

            player.setOnReady(() -> {
                if (gen != playGeneration) {
                    player.dispose();
                    return;
                }
                totalDuration.set(media.getDuration());
                statusText.set("מנגן: " + item.title());
            });
            player.currentTimeProperty().addListener((obs, o, t) -> {
                if (gen == playGeneration && t != null) {
                    currentTime.set(t);
                }
            });
            player.setOnEndOfMedia(() -> {
                if (gen == playGeneration) {
                    skipNext();
                }
            });
            player.setOnError(() -> {
                if (gen != playGeneration) {
                    return;
                }
                if (allowFallback) {
                    transcodeAndPlay(item, gen);
                } else {
                    String msg = player.getError() != null ? player.getError().getMessage() : "Playback error";
                    statusText.set("שגיאת ניגון: " + msg);
                    skipNext();
                }
            });

            activePlayer = player;
            mediaView.setMediaPlayer(player);
            player.play();
        } catch (Exception e) {
            if (allowFallback) {
                transcodeAndPlay(item, gen);
            } else {
                statusText.set("פורמט לא נתמך: " + item.title());
                skipNext();
            }
        }
    }

    private void transcodeAndPlay(MediaItem item, long gen) {
        statusText.set("ממיר פורמט לניגון מובנה: " + item.title());
        transcodeExecutor.submit(() -> {
            try {
                Files.createDirectories(cacheDir);
                String outExt = item.isVideo() ? ".mp4" : ".mp3";
                Path cached = cacheDir.resolve(sha256Short(item.filePath().toString()) + outExt);

                if (!Files.exists(cached) || Files.size(cached) == 0) {
                    ProcessBuilder pb = item.isVideo()
                            ? new ProcessBuilder(
                                    "ffmpeg", "-y", "-i", item.filePath().toString(),
                                    "-c:v", "libx264", "-preset", "ultrafast", "-crf", "23",
                                    "-pix_fmt", "yuv420p",
                                    "-c:a", "aac", "-b:a", "192k",
                                    "-movflags", "+faststart",
                                    cached.toString())
                            : new ProcessBuilder(
                                    "ffmpeg", "-y", "-i", item.filePath().toString(),
                                    "-vn", "-c:a", "libmp3lame", "-q:a", "2",
                                    cached.toString());
                    pb.redirectErrorStream(true);
                    Process p = pb.start();
                    p.getInputStream().transferTo(java.io.OutputStream.nullOutputStream());
                    int exit = p.waitFor();
                    if (exit != 0 || !Files.exists(cached)) {
                        Files.deleteIfExists(cached);
                        Platform.runLater(() -> {
                            if (gen == playGeneration) {
                                statusText.set("לא ניתן לנגן (בדוק ffmpeg): " + item.title());
                                skipNext();
                            }
                        });
                        return;
                    }
                }

                Platform.runLater(() -> startMediaUri(item, cached, gen, false));
            } catch (Exception e) {
                Platform.runLater(() -> {
                    if (gen == playGeneration) {
                        statusText.set("שגיאת המרה: " + item.title());
                        skipNext();
                    }
                });
            }
        });
    }

    public void stop() {
        playGeneration++;
        disposeActivePlayer();
        currentTrack.set(null);
        paused.set(false);
        currentTime.set(Duration.ZERO);
        totalDuration.set(Duration.ZERO);
        statusText.set("ממתין / Idle");
    }

    private void disposeActivePlayer() {
        if (activePlayer != null) {
            try {
                activePlayer.stop();
                activePlayer.dispose();
            } catch (Exception ignored) {
            }
            activePlayer = null;
        }
        mediaView.setMediaPlayer(null);
    }

    private static String sha256Short(String input) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256")
                .digest(input.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(digest).substring(0, 20);
    }
}
