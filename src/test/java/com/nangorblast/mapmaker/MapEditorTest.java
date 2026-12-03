package com.nangorblast.mapmaker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nangorblast.exception.InvalidMapException;
import com.nangorblast.util.Position;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class MapEditorTest {

    private static final Position INSIDE = new Position(3, 4);

    // ---------- map kosong ----------

    @Test
    void blank_hasWallsOnTheBorderAndFloorInside() {
        MapEditor editor = MapEditor.blank();

        assertEquals('#', editor.get(new Position(0, 0)));
        assertEquals('#', editor.get(new Position(MapEditor.WIDTH - 1, MapEditor.HEIGHT - 1)));
        assertEquals('.', editor.get(new Position(1, 1)));
        assertEquals(2 * MapEditor.WIDTH + 2 * (MapEditor.HEIGHT - 2), editor.count('#'));
        assertFalse(editor.isModified());
    }

    @Test
    void blank_layoutHasTheMapDimensions() {
        List<String> layout = MapEditor.blank().toLayout();

        assertEquals(MapEditor.HEIGHT, layout.size());
        layout.forEach(row -> assertEquals(MapEditor.WIDTH, row.length()));
    }

    // ---------- menempatkan dan menghapus ----------

    @Test
    void place_setsTheSymbolAndMarksTheMapModified() {
        MapEditor editor = MapEditor.blank();

        editor.place(INSIDE, 'D');

        assertEquals('D', editor.get(INSIDE));
        assertTrue(editor.isModified());
    }

    @Test
    void place_sameSymbolAgain_doesNotMarkModified() {
        MapEditor editor = MapEditor.blank();

        editor.place(INSIDE, '.');

        assertFalse(editor.isModified());
    }

    @Test
    void erase_turnsTheCellIntoFloor() {
        MapEditor editor = MapEditor.blank();
        editor.place(INSIDE, 'R');

        editor.erase(INSIDE);

        assertEquals('.', editor.get(INSIDE));
    }

    @Test
    void place_acceptsEverySymbolOfTheLegend() {
        MapEditor editor = MapEditor.blank();
        for (char symbol : "#.DRPEBX+fsrh".toCharArray()) {
            editor.place(INSIDE, symbol);
            assertEquals(symbol, editor.get(INSIDE));
        }
    }

    @Test
    void place_rejectsUnknownSymbolsAndPositionsOutsideTheMap() {
        MapEditor editor = MapEditor.blank();

        assertThrows(IllegalArgumentException.class, () -> editor.place(INSIDE, 'Z'));
        assertThrows(IllegalArgumentException.class, () -> editor.place(new Position(-1, 0), 'D'));
        assertThrows(IllegalArgumentException.class,
                () -> editor.place(new Position(MapEditor.WIDTH, 0), 'D'));
        assertThrows(IllegalArgumentException.class, () -> editor.get(new Position(0, MapEditor.HEIGHT)));
    }

    // ---------- simbol tunggal ----------

    @Test
    void uniqueSymbols_moveInsteadOfDuplicating() {
        for (char symbol : "PBX".toCharArray()) {
            MapEditor editor = MapEditor.blank();
            Position first = new Position(1, 1);
            Position second = new Position(5, 5);

            editor.place(first, symbol);
            editor.place(second, symbol);

            assertEquals(1, editor.count(symbol), "simbol " + symbol);
            assertEquals('.', editor.get(first));
            assertEquals(symbol, editor.get(second));
        }
    }

    @Test
    void enemiesAndRemoteDetonators_canBePlacedManyTimes() {
        MapEditor editor = MapEditor.blank();

        editor.place(new Position(1, 1), 'E');
        editor.place(new Position(2, 1), 'E');
        editor.place(new Position(3, 1), 'r');
        editor.place(new Position(4, 1), 'r');

        assertEquals(2, editor.count('E'));
        assertEquals(2, editor.count('r'));
    }

    // ---------- layout ----------

    @Test
    void toLayout_returnsACopy() {
        MapEditor editor = MapEditor.blank();
        List<String> layout = editor.toLayout();

        layout.set(0, "x");

        assertEquals('#', editor.get(new Position(0, 0)));
    }

    @Test
    void fromLayout_roundTripsWhatToLayoutProduces() throws InvalidMapException {
        MapEditor original = MapEditor.blank();
        original.place(INSIDE, 'D');
        original.place(new Position(5, 5), 'P');

        MapEditor copy = MapEditor.fromLayout(original.toLayout());

        assertEquals(original.toLayout(), copy.toLayout());
        assertFalse(copy.isModified());
    }

    @Test
    void fromLayout_acceptsIncompleteMapsSoTheyCanBeContinued() throws InvalidMapException {
        // blank() tidak punya P, E, B, X, r: tidak valid untuk dimainkan, tetapi bentuknya benar.
        MapEditor editor = MapEditor.fromLayout(MapEditor.blank().toLayout());

        assertEquals(0, editor.count('P'));
    }

    @Test
    void fromLayout_rejectsWrongSizeAndUnknownSymbols() {
        List<String> tooShort = MapEditor.blank().toLayout().subList(0, 9);
        List<String> narrow = new ArrayList<>(MapEditor.blank().toLayout());
        narrow.set(2, "#...#");
        List<String> unknown = new ArrayList<>(MapEditor.blank().toLayout());
        unknown.set(2, "#Z............#".substring(0, MapEditor.WIDTH));

        assertThrows(InvalidMapException.class, () -> MapEditor.fromLayout(tooShort));
        assertThrows(InvalidMapException.class, () -> MapEditor.fromLayout(narrow));
        assertThrows(InvalidMapException.class, () -> MapEditor.fromLayout(unknown));
        assertThrows(InvalidMapException.class, () -> MapEditor.fromLayout(null));
    }

    // ---------- status tersimpan ----------

    @Test
    void markSaved_clearsTheModifiedFlag() {
        MapEditor editor = MapEditor.blank();
        editor.place(INSIDE, 'D');

        editor.markSaved();

        assertFalse(editor.isModified());
    }
}
