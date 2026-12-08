package com.rockola.media;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class MediaLibraryTest {
    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Test
    public void scansAudioAndVideoAndSearchesByTitle() throws Exception {
        Path tempDir = temporaryFolder.getRoot().toPath();
        Path artist = Files.createDirectories(tempDir.resolve("Artist"));
        Files.writeString(artist.resolve("Song.mp3"), "audio");
        Files.writeString(artist.resolve("Clip.mp4"), "video");
        Files.writeString(artist.resolve("ignored.txt"), "ignored");

        MediaLibrary library = new MediaLibrary();
        library.scan(tempDir, Map.of(".mp3", "AUDIO", ".mp4", "VIDEO"));

        assertEquals(2, library.getAllItems().size());
        assertEquals(1, library.search("song").size());
        assertTrue(library.getFolderNames().contains("Artist"));
    }
}
