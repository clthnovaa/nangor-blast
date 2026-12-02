package com.nangorblast.map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nangorblast.exception.InvalidMapException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

// Unit test untuk {@link MapValidator}. Layout dasar = Green Garden + satu Remote Detonator di (3,1). 
class MapValidatorTest {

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

    private final MapValidator validator = new MapValidator();

    // Salinan layout dengan sel (x, y) diganti menjadi {@code symbol}. 
    private static List<String> with(List<String> base, int x, int y, char symbol) {
        List<String> copy = new ArrayList<>(base);
        StringBuilder row = new StringBuilder(copy.get(y));
        row.setCharAt(x, symbol);
        copy.set(y, row.toString());
        return copy;
    }

    private static char[][] toArray(List<String> lines) {
        char[][] layout = new char[lines.size()][];
        for (int y = 0; y < lines.size(); y++) {
            layout[y] = lines.get(y).toCharArray();
        }
        return layout;
    }

    private void assertInvalid(List<String> layout) {
        assertThrows(InvalidMapException.class, () -> validator.validate(layout));
    }

    // layout valid

    @Test
    void validLayout_passesForBothOverloads() {
        assertDoesNotThrow(() -> validator.validate(VALID));
        assertDoesNotThrow(() -> validator.validate(toArray(VALID)));
    }

    @Test
    void powerUpSymbolsInLayout_areAccepted() {
        List<String> layout = with(with(with(VALID, 2, 1, '+'), 5, 1, 'f'), 6, 1, 's');
        layout = with(layout, 7, 1, 'h');
        assertInvalidFalse(layout);
    }

    @Test
    void multipleRemoteDetonators_areAccepted() {
        assertInvalidFalse(with(VALID, 2, 1, 'r'));
    }

    @Test
    void destructibleAndReinforcedBlocks_doNotCountAsWalls() {

        // Pintu keluar hanya bisa dicapai lewat block yang bisa dihancurkan.
        List<String> layout = with(with(VALID, 11, 1, 'D'), 12, 2, 'R');
        assertInvalidFalse(layout);
    }

    private void assertInvalidFalse(List<String> layout) {
        assertDoesNotThrow(() -> validator.validate(layout));
    }

    // ukuran

    @Test
    void wrongHeight_isRejected() {
        assertInvalid(VALID.subList(0, 9));
    }

    @Test
    void wrongWidth_isRejected() {
        List<String> layout = new ArrayList<>(VALID);
        layout.set(3, layout.get(3).substring(1));
        assertInvalid(layout);
    }

    @Test
    void nullOrEmptyLayout_isRejected() {
        assertThrows(InvalidMapException.class, () -> validator.validate((List<String>) null));
        assertThrows(InvalidMapException.class, () -> validator.validate((char[][]) null));
        assertInvalid(List.of());
    }

    // simbol 

    @Test
    void unknownSymbol_isRejectedAndNamedInMessage() {
        InvalidMapException e = assertThrows(InvalidMapException.class,
                () -> validator.validate(with(VALID, 2, 2, 'Z')));
        assertTrue(e.getMessage().contains("'Z'"));
    }

    @Test
    void symbolsOfOtherMaps_areRejected() {
        assertInvalid(with(VALID, 2, 1, 'W')); // Water Tile milik Blue Resort
    }

    // jumlah spawn

    @Test
    void playerSpawn_mustBeExactlyOne() {
        assertInvalid(with(VALID, 1, 1, '.'));
        assertInvalid(with(VALID, 2, 1, 'P'));
    }

    @Test
    void normalEnemySpawns_mustBeExactlyFive() {
        assertInvalid(with(VALID, 9, 3, '.'));
        assertInvalid(with(VALID, 2, 1, 'E'));
    }

    @Test
    void bossSpawn_mustBeExactlyOne() {
        assertInvalid(with(VALID, 10, 7, '.'));
        assertInvalid(with(VALID, 2, 1, 'B'));
    }

    @Test
    void exit_mustBeExactlyOne() {
        assertInvalid(with(VALID, 12, 1, '.'));
        assertInvalid(with(VALID, 2, 1, 'X'));
    }

    @Test
    void remoteDetonator_isRequired() {
        assertInvalid(with(VALID, 3, 1, '.'));
    }


    // jangkauan

    @Test
    void bossEnclosedByWalls_isRejected() {
        List<String> layout = with(with(with(with(VALID, 9, 7, '#'), 11, 7, '#'), 10, 6, '#'), 10, 8, '#');
        assertInvalid(layout);
    }

    @Test
    void exitEnclosedByWalls_isRejected() {
        assertInvalid(with(with(VALID, 11, 1, '#'), 12, 2, '#'));
    }

    @Test
    void remoteDetonatorOnlyInUnreachablePocket_isRejected() {
        // r di sudut (0,0) yang dikelilingi tembok, r asli dihapus.
        assertInvalid(with(with(VALID, 3, 1, '.'), 0, 0, 'r'));
    }
}
