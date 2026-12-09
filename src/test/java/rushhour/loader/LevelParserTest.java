package rushhour.loader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import rushhour.model.Board;
import rushhour.model.Orientation;
import rushhour.model.Vehicle;

/** Tests for LevelParser: reading and writing the text level format. */
class LevelParserTest {
    private final LevelParser parser = new LevelParser();

    @Test
    void parsesValidLevel() throws LevelFormatException {
        Board board = parser.parse(List.of(
                "# comment line",
                "",
                "...C....",
                "AA.C....",
                ".....BB."));
        assertEquals(3, board.getRows());
        assertEquals(8, board.getCols());
        assertEquals(3, board.getVehicles().size());
        Vehicle c = board.getVehicle('C');
        assertEquals(Orientation.VERTICAL, c.getOrientation());
        assertEquals(2, c.getLength());
        assertEquals(0, c.getRow());
        assertEquals(3, c.getCol());
        assertEquals(Orientation.HORIZONTAL, board.getVehicle('B').getOrientation());
    }

    @Test
    void lowerCaseIsAccepted() throws LevelFormatException {
        Board board = parser.parse(List.of("aa..", "bb.."));
        assertTrue(board.isReadyForPlay());
    }

    @Test
    void roundTrip() throws LevelFormatException {
        Board original = new BoardFactory(parser).createDefault();
        Board copy = parser.parse(parser.format(original));
        assertEquals(original.toString(), copy.toString());
    }

    @Test
    void rejectsEmpty() {
        assertThrows(LevelFormatException.class, () -> parser.parse(List.of("# only a comment", "")));
    }

    @Test
    void rejectsRaggedRows() {
        assertThrows(LevelFormatException.class, () -> parser.parse(List.of("AA..", "BB...")));
    }

    @Test
    void rejectsSingleCell() {
        assertThrows(LevelFormatException.class, () -> parser.parse(List.of("AA.C", "BB..")));
    }

    @Test
    void rejectsLShape() {
        assertThrows(LevelFormatException.class, () -> parser.parse(List.of("CC..", "C...")));
    }

    @Test
    void rejectsGap() {
        assertThrows(LevelFormatException.class, () -> parser.parse(List.of("C.C.", "....")));
    }

    @Test
    void rejectsBadCharacter() {
        assertThrows(LevelFormatException.class, () -> parser.parse(List.of("AA.*", "....")));
    }

    @Test
    void rejectsVerticalHero() {
        assertThrows(LevelFormatException.class, () -> parser.parse(List.of("A...", "A...")));
    }

    @Test
    void rejectsTooWide() {
        assertThrows(LevelFormatException.class, () -> parser.parse(List.of(".".repeat(27))));
    }
}
