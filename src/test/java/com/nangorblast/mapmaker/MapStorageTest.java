package com.nangorblast.mapmaker;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.nangorblast.exception.MapStorageException;
import com.nangorblast.util.Position;

class MapStorageTest {

    @TempDir
    Path tempDir;

    private static final List<String> LAYOUT = MapEditor.blank().toLayout();

    private MapStorage storageInNewFolder() {
        return new MapStorage(tempDir.resolve("custom_maps"));
    }

    // ---------- nama ----------

    @Test
    void isValidName_acceptsLettersDigitsUnderscoreAndDash() {
        assertTrue(MapStorage.isValidName("map1"));
        assertTrue(MapStorage.isValidName("My_Map-2"));
        assertTrue(MapStorage.isValidName("a"));
        assertTrue(MapStorage.isValidName("x".repeat(MapStorage.MAX_NAME_LENGTH)));
    }

    @Test
    void isValidName_rejectsEverythingElse() {
        assertFalse(MapStorage.isValidName(null));
        assertFalse(MapStorage.isValidName(""));
        assertFalse(MapStorage.isValidName("has space"));
        assertFalse(MapStorage.isValidName("../secret"));
        assertFalse(MapStorage.isValidName("a/b"));
        assertFalse(MapStorage.isValidName("a\\b"));
        assertFalse(MapStorage.isValidName("map.txt"));
        assertFalse(MapStorage.isValidName("x".repeat(MapStorage.MAX_NAME_LENGTH + 1)));
    }

    @Test
    void pathOf_staysInsideTheStorageFolderAndAddsTheExtension() throws MapStorageException {
        MapStorage storage = storageInNewFolder();

        assertEquals(tempDir.resolve("custom_maps").resolve("level1.txt"), storage.pathOf("level1"));
        assertThrows(MapStorageException.class, () -> storage.pathOf("../level1"));
    }

    // ---------- simpan dan muat ----------

    @Test
    void save_createsTheFolderAndWritesOneLinePerRowWithTrailingNewline() throws Exception {
        MapStorage storage = storageInNewFolder();

        storage.save("level1", LAYOUT);

        String content = Files.readString(storage.pathOf("level1"), StandardCharsets.UTF_8);
        assertEquals(String.join("\n", LAYOUT) + "\n", content);
        assertFalse(content.contains("\r"));
    }

    @Test
    void load_returnsWhatWasSaved() throws MapStorageException {
        MapStorage storage = storageInNewFolder();
        storage.save("level1", LAYOUT);

        assertEquals(LAYOUT, storage.load("level1"));
    }

    @Test
    void save_overwritesAnExistingMap() throws MapStorageException {
        MapStorage storage = storageInNewFolder();
        storage.save("level1", LAYOUT);
        MapEditor edited = MapEditor.blank();
        edited.place(new Position(2, 2), 'D');

        storage.save("level1", edited.toLayout());

        assertEquals(edited.toLayout(), storage.load("level1"));
    }

    @Test
    void load_missingMap_throwsMapStorageException() {
        MapStorage storage = storageInNewFolder();

        MapStorageException e = assertThrows(MapStorageException.class, () -> storage.load("nothing"));
        assertTrue(e.getMessage().contains("nothing"));
    }

    @Test
    void saveAndLoad_withInvalidName_throwMapStorageException() {
        MapStorage storage = storageInNewFolder();

        assertThrows(MapStorageException.class, () -> storage.save("../evil", LAYOUT));
        assertThrows(MapStorageException.class, () -> storage.load("a b"));
        assertThrows(MapStorageException.class, () -> storage.exists(""));
    }

    @Test
    void exists_reflectsWhetherTheMapIsSaved() throws MapStorageException {
        MapStorage storage = storageInNewFolder();
        assertFalse(storage.exists("level1"));

        storage.save("level1", LAYOUT);

        assertTrue(storage.exists("level1"));
    }

    // ---------- daftar ----------

    @Test
    void listNames_missingFolder_returnsEmptyList() throws MapStorageException {
        assertEquals(List.of(), storageInNewFolder().listNames());
    }

    @Test
    void listNames_isSortedIgnoringCase() throws MapStorageException {
        MapStorage storage = storageInNewFolder();
        storage.save("beta", LAYOUT);
        storage.save("Alpha", LAYOUT);
        storage.save("gamma", LAYOUT);

        assertEquals(List.of("Alpha", "beta", "gamma"), storage.listNames());
    }

    @Test
    void listNames_ignoresFilesThatAreNotValidMaps() throws IOException, MapStorageException {
        MapStorage storage = storageInNewFolder();
        storage.save("good", LAYOUT);
        Path folder = storage.getDirectory();
        Files.writeString(folder.resolve("notes.md"), "x");
        Files.writeString(folder.resolve("bad name.txt"), "x");
        Files.createDirectory(folder.resolve("folder.txt"));

        assertEquals(List.of("good"), storage.listNames());
    }
}