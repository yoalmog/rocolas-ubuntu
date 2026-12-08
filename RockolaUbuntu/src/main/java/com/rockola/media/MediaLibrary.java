package com.rockola.media;

import com.rockola.model.MediaItem;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * Scans the configured hard-drive media folder for audio and video files.
 */
public class MediaLibrary {
    private final Map<String, List<MediaItem>> folders = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    private final List<MediaItem> allItems = new ArrayList<>();

    public void scan(Path rootDir, Map<String, String> enabledFormats) {
        folders.clear();
        allItems.clear();

        if (rootDir == null || !Files.isDirectory(rootDir)) {
            return;
        }

        try (Stream<Path> walk = Files.walk(rootDir, 4)) {
            walk.filter(Files::isRegularFile).forEach(file -> {
                String fileName = file.getFileName().toString();
                int dot = fileName.lastIndexOf('.');
                if (dot < 0) {
                    return;
                }
                String ext = fileName.substring(dot).toLowerCase();
                String tipo = enabledFormats.get(ext);
                if (tipo == null) {
                    return;
                }

                Path rel = rootDir.relativize(file);
                String folderName = rel.getNameCount() > 1 ? rel.getName(0).toString() : "General";
                String title = fileName.substring(0, dot);
                boolean isVideo = "VIDEO".equalsIgnoreCase(tipo);

                MediaItem item = new MediaItem(title, folderName, file, ext, isVideo);
                folders.computeIfAbsent(folderName, k -> new ArrayList<>()).add(item);
                allItems.add(item);
            });
        } catch (IOException ignored) {
            // Unreadable subdirectories are skipped while preserving readable media.
        }

        Comparator<MediaItem> byTitle = Comparator.comparing(MediaItem::title, String.CASE_INSENSITIVE_ORDER);
        folders.values().forEach(list -> list.sort(byTitle));
        allItems.sort(byTitle);
    }

    public List<String> getFolderNames() {
        return new ArrayList<>(folders.keySet());
    }

    public List<MediaItem> getItemsInFolder(String folderName) {
        return folders.getOrDefault(folderName, List.of());
    }

    public List<MediaItem> search(String query) {
        if (query == null || query.isBlank()) {
            return List.copyOf(allItems);
        }
        String needle = query.trim().toLowerCase();
        List<MediaItem> result = new ArrayList<>();
        for (MediaItem item : allItems) {
            if (item.title().toLowerCase().contains(needle) || item.folderName().toLowerCase().contains(needle)) {
                result.add(item);
            }
        }
        return result;
    }

    public List<MediaItem> getAllItems() {
        return List.copyOf(allItems);
    }

    public Map<String, Integer> getStats() {
        Map<String, Integer> stats = new LinkedHashMap<>();
        int videos = (int) allItems.stream().filter(MediaItem::isVideo).count();
        stats.put("folders", folders.size());
        stats.put("total", allItems.size());
        stats.put("videos", videos);
        stats.put("audio", allItems.size() - videos);
        return stats;
    }
}
