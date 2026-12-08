package com.rockola.model;

import java.nio.file.Path;

/**
 * Represents a single audio or video track discovered on disk.
 */
public record MediaItem(
        String title,
        String folderName,
        Path filePath,
        String extension,
        boolean isVideo
) {
    @Override
    public String toString() {
        return (isVideo ? "[VIDEO] " : "[AUDIO] ") + title;
    }
}
