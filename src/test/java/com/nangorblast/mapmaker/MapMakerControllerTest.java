package com.nangorblast.mapmaker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.virtual.DefaultVirtualTerminal;
import com.nangorblast.map.MapValidator;
import com.nangorblast.util.Position;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Menguji MapMakerController dengan terminal virtual Lanterna: tombol dimasukkan lebih dulu,
 * lalu controller dijalankan sampai habis. Setiap skrip diakhiri tanda EOF agar tidak menggantung.
 */
class MapMakerControllerTest {

    /** Map valid: Green Garden dengan Remote Detonator 'r' di (3,1). */
    private static final List<String> VALID = List.of(
            "##############",
            "#P.rD...D...X#",
            "#.#.###.#.D..#",
            "#.#...#..E##.#",
            "#D..R...R....#",
            "###.###.###E.#",
            "#.E.D...#....#",
            "#.###.#...B..#",
            "#E....D.....E#",
            "##############");

    @TempDir
    Path tempDir;

    private MapStorage storage;
    private DefaultVirtualTerminal terminal;
    private MapMakerController controller;

    @BeforeEach
    void setUp() throws IOException {
        storage = new MapStorage(tempDir.resolve("custom_maps"));
        terminal = new DefaultVirtualTerminal(new TerminalSize(80, 25));
        TerminalScreen screen = new TerminalScreen(terminal);
        screen.startScreen();
        controller = new MapMakerController(screen, storage, new MapValidator());
    }

    // ---------- bantu ----------

    /** Memasukkan tombol berurutan: String = ketikan karakter, KeyType = tombol khusus, Integer = ulang tombol sebelumnya. */
    private void keys(Object... steps) {
        for (int i = 0; i < steps.length; i++) {
            Object step = steps[i];
            if (step instanceof KeyType type) {
                int times = (i + 1 < steps.length && steps[i + 1] instanceof Integer n) ? n : 1;
                for (int t = 0; t < times; t++) {
                    terminal.addInput(new KeyStroke(type));
                }
            } else if (step instanceof String text) {
                for (char c : text.toCharArray()) {
                    terminal.addInput(new KeyStroke(c, false, false));
                }
            }
        }
        terminal.addInput(new KeyStroke(KeyType.EOF));
    }

    private void runEditor(Object... steps) throws IOException {
        keys(steps);
        controller.run();
    }

    private void saveValidMap(String name) throws Exception {
        storage.save(name, VALID);
    }

    // ---------- kursor dan menempatkan ----------

    @Test
    void typingASymbol_placesItAtTheCursor() throws IOException {
        runEditor(KeyType.ArrowRight, "D", "Q", "y");

        assertEquals('D', controller.editor().get(new Position(2, 1)));
    }

    @Test
    void cursor_stopsAtTheMapEdges() throws IOException {
        runEditor(KeyType.ArrowLeft, 5, KeyType.ArrowUp, 5, "Q");

        assertEquals(new Position(0, 0), controller.cursor());
    }

    @Test
    void cursor_stopsAtTheBottomRightEdge() throws IOException {
        runEditor(KeyType.ArrowRight, 30, KeyType.ArrowDown, 30, "Q");

        assertEquals(new Position(MapEditor.WIDTH - 1, MapEditor.HEIGHT - 1), controller.cursor());
    }

    @Test
    void spaceAndBackspace_eraseTheCell() throws IOException {
        runEditor("D", " ", KeyType.ArrowRight, "D", KeyType.Backspace, "Q", "y");

        assertEquals('.', controller.editor().get(new Position(1, 1)));
        assertEquals('.', controller.editor().get(new Position(2, 1)));
    }

    @Test
    void placingPlayerTwice_movesIt() throws IOException {
        runEditor("P", KeyType.ArrowRight, "P", "Q", "y");

        assertEquals(1, controller.editor().count('P'));
        assertEquals('P', controller.editor().get(new Position(2, 1)));
        assertEquals('.', controller.editor().get(new Position(1, 1)));
    }

    @Test
    void unknownKey_showsAnError() throws IOException {
        runEditor("z", "Q");

        assertTrue(controller.messageIsError());
        assertTrue(controller.message().contains("tidak dikenal"));
    }

    // ---------- validasi ----------

    @Test
    void validate_onBlankMap_explainsWhichRuleFails() throws IOException {
        runEditor("V", "Q");

        assertTrue(controller.messageIsError());
        assertTrue(controller.message().contains("pemain"));
    }

    @Test
    void validate_onValidMap_reportsSuccess() throws Exception {
        saveValidMap("valid");

        runEditor("O", KeyType.Enter, "V", "Q");

        assertFalse(controller.messageIsError());
        assertTrue(controller.message().contains("valid"));
    }

    // ---------- simpan ----------

    @Test
    void save_invalidMap_isRefusedAndNothingIsWritten() throws Exception {
        runEditor("D", "W", "Q", "y");

        assertTrue(controller.messageIsError());
        assertTrue(controller.message().contains("Tidak bisa disimpan"));
        assertEquals(List.of(), storage.listNames());
    }

    @Test
    void save_validMapUnderANewName_writesTheFileAndMarksItSaved() throws Exception {
        saveValidMap("valid");

        runEditor("O", KeyType.Enter,
                KeyType.ArrowRight, "D",            // (2,1) menjadi D; masih valid
                "W", KeyType.Backspace, 5, "copy1", KeyType.Enter,
                "Q");

        assertTrue(storage.exists("copy1"));
        assertEquals('D', storage.load("copy1").get(1).charAt(2));
        assertEquals(VALID, storage.load("valid")); // map asal tidak berubah
        assertEquals("copy1", controller.currentName());
        assertFalse(controller.editor().isModified());
        assertTrue(controller.message().startsWith("Tersimpan"));
    }

    @Test
    void save_emptyNameIsRejectedAndThePromptStaysOpen() throws Exception {
        saveValidMap("valid");

        runEditor("O", KeyType.Enter, KeyType.ArrowRight, "D",
                "W", KeyType.Backspace, 5, KeyType.Enter,   // nama kosong ditolak
                "x", KeyType.Enter,                         // lalu nama sah
                "Q");

        assertTrue(storage.exists("x"));
    }

    @Test
    void save_charactersThatAreNotAllowedInNamesAreIgnored() throws Exception {
        saveValidMap("valid");

        runEditor("O", KeyType.Enter, KeyType.ArrowRight, "D",
                "W", KeyType.Backspace, 5, "a/b c", KeyType.Enter,
                "Q");

        assertTrue(storage.exists("abc"));
    }

    @Test
    void save_overExistingName_asksBeforeOverwriting() throws Exception {
        saveValidMap("other");
        saveValidMap("valid");
        List<String> originalOther = storage.load("other");

        runEditor("O", KeyType.ArrowDown, KeyType.Enter,          // buka "valid"
                KeyType.ArrowRight, "D",
                "W", KeyType.Backspace, 5, "other", KeyType.Enter, // nama sudah ada
                "n",                                               // jangan timpa
                "Q", "n");

        assertEquals(originalOther, storage.load("other"));
        assertTrue(controller.editor().isModified());
    }

    @Test
    void save_overExistingName_overwritesWhenConfirmed() throws Exception {
        saveValidMap("other");
        saveValidMap("valid");
        List<String> originalOther = storage.load("other");

        runEditor("O", KeyType.ArrowDown, KeyType.Enter,
                KeyType.ArrowRight, "D",
                "W", KeyType.Backspace, 5, "other", KeyType.Enter,
                "y",
                "Q");

        assertFalse(originalOther.equals(storage.load("other")));
        assertEquals('D', storage.load("other").get(1).charAt(2));
    }

    @Test
    void save_sameNameAsTheOpenedMap_doesNotAskToOverwrite() throws Exception {
        saveValidMap("valid");

        runEditor("O", KeyType.Enter, KeyType.ArrowRight, "D",
                "W", KeyType.Enter,   // nama awal "valid" dipakai lagi
                "Q");

        assertEquals('D', storage.load("valid").get(1).charAt(2));
        assertFalse(controller.editor().isModified());
    }

    // ---------- buka, baru, keluar ----------

    @Test
    void open_withNoSavedMaps_saysSo() throws IOException {
        runEditor("O", "Q");

        assertFalse(controller.messageIsError());
        assertTrue(controller.message().contains("Belum ada map"));
    }

    @Test
    void open_loadsTheChosenMap() throws Exception {
        saveValidMap("valid");

        runEditor("O", KeyType.Enter, "Q");

        assertEquals(VALID, controller.editor().toLayout());
        assertEquals("valid", controller.currentName());
    }

    @Test
    void open_escapeCancels() throws Exception {
        saveValidMap("valid");

        runEditor("O", KeyType.Escape, "Q");

        assertNull(controller.currentName());
        assertTrue(controller.message().contains("dibatalkan"));
    }

    @Test
    void open_aFileWithWrongShape_showsAnErrorInsteadOfCrashing() throws Exception {
        storage.save("broken", List.of("#####", "#...#"));

        runEditor("O", KeyType.Enter, "Q");

        assertTrue(controller.messageIsError());
        assertNull(controller.currentName());
    }

    @Test
    void newMap_withUnsavedChanges_clearsTheEditorWhenConfirmed() throws IOException {
        runEditor("D", "N", "y", "Q");

        assertEquals('.', controller.editor().get(new Position(1, 1)));
        assertNull(controller.currentName());
    }

    @Test
    void newMap_withUnsavedChanges_keepsTheEditorWhenDeclined() throws IOException {
        runEditor("D", "N", "n", "Q", "y");

        assertEquals('D', controller.editor().get(new Position(1, 1)));
    }

    @Test
    void quit_withUnsavedChanges_needsConfirmation() throws IOException {
        // Jika Q pertama langsung keluar, "E" di bawah tidak pernah ditempatkan.
        runEditor("D", "Q", "n", KeyType.ArrowRight, "E", "Q", "y");

        assertEquals('E', controller.editor().get(new Position(2, 1)));
    }

    @Test
    void escape_quitsLikeQ() throws IOException {
        runEditor(KeyType.Escape, KeyType.ArrowRight, "E");

        // Esc pada map tanpa perubahan langsung keluar, jadi "E" tidak terbaca.
        assertEquals('.', controller.editor().get(new Position(2, 1)));
    }

    @Test
    void endOfInputInsideADialog_alsoStopsTheEditor() throws IOException {
        // Q membuka konfirmasi; EOF terbaca di sana, lalu run() harus berakhir (bukan menunggu lagi).
        runEditor("D", "Q");

        assertEquals('D', controller.editor().get(new Position(1, 1)));
    }

    @Test
    void endOfInput_stopsTheEditor() throws IOException {
        runEditor();

        assertEquals(new Position(1, 1), controller.cursor());
    }

    // ---------- main map buatan ----------

    @Test
    void chooseMapToPlay_returnsThePathOfAValidMap() throws Exception {
        saveValidMap("valid");
        keys(KeyType.Enter);

        Optional<Path> chosen = controller.chooseMapToPlay();

        assertEquals(Optional.of(storage.pathOf("valid")), chosen);
        assertTrue(Files.exists(chosen.get()));
    }

    @Test
    void chooseMapToPlay_aMapThatIsNotPlayable_isRefusedWithANotice() throws Exception {
        storage.save("broken", MapEditor.blank().toLayout());
        keys(KeyType.Enter, "x"); // pilih, lalu tutup pemberitahuan

        assertEquals(Optional.empty(), controller.chooseMapToPlay());
    }

    @Test
    void chooseMapToPlay_withoutMaps_returnsEmpty() throws Exception {
        keys("x"); // menutup pemberitahuan

        assertEquals(Optional.empty(), controller.chooseMapToPlay());
    }

    @Test
    void chooseMapToPlay_escapeCancels() throws Exception {
        saveValidMap("valid");
        keys(KeyType.Escape);

        assertEquals(Optional.empty(), controller.chooseMapToPlay());
    }

    @Test
    void chooseMapToPlay_arrowKeysPickTheSecondMap() throws Exception {
        saveValidMap("alpha");
        saveValidMap("beta");
        keys(KeyType.ArrowDown, KeyType.Enter);

        assertEquals(Optional.of(storage.pathOf("beta")), controller.chooseMapToPlay());
    }
}
