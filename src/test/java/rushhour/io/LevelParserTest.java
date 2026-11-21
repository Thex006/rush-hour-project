package rushhour.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import rushhour.model.Board;
import rushhour.model.Orientation;
import rushhour.model.Vehicle;

/**
 * Tests for {@link LevelParser}: reading and writing the text level format.
 */
class LevelParserTest {
    private final LevelParser parser = new LevelParser();

    /** A valid level gives the right size and vehicles. */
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

    /** Lower-case letters are the same vehicle as upper-case ones. */
    @Test
    void lowerCaseIsAccepted() throws LevelFormatException {
        Board board = parser.parse(List.of("aa..", "bb.."));
        assertTrue(board.isReadyForPlay());
    }

    /** format() and parse() are inverse operations. */
    @Test
    void roundTrip() throws LevelFormatException {
        Board original = new BoardFactory(parser).createDefault();
        Board copy = parser.parse(parser.format(original));
        assertEquals(original.toString(), copy.toString());
    }

    /** An empty file is invalid. */
    @Test
    void rejectsEmpty() {
        assertThrows(LevelFormatException.class, () -> parser.parse(List.of("# only a comment", "")));
    }

    /** All rows must have the same length. */
    @Test
    void rejectsRaggedRows() {
        assertThrows(LevelFormatException.class, () -> parser.parse(List.of("AA..", "BB...")));
    }

    /** A vehicle of a single cell is invalid. */
    @Test
    void rejectsSingleCell() {
        assertThrows(LevelFormatException.class, () -> parser.parse(List.of("AA.C", "BB..")));
    }

    /** A vehicle must be a straight line. */
    @Test
    void rejectsLShape() {
        assertThrows(LevelFormatException.class, () -> parser.parse(List.of("CC..", "C...")));
    }

    /** A vehicle must not have a gap. */
    @Test
    void rejectsGap() {
        assertThrows(LevelFormatException.class, () -> parser.parse(List.of("C.C.", "....")));
    }

    /** Unknown characters are rejected. */
    @Test
    void rejectsBadCharacter() {
        assertThrows(LevelFormatException.class, () -> parser.parse(List.of("AA.*", "....")));
    }

    /** A vertical hero car is rejected (heroes exit left/right). */
    @Test
    void rejectsVerticalHero() {
        assertThrows(LevelFormatException.class, () -> parser.parse(List.of("A...", "A...")));
    }

    /** Too many columns are rejected. */
    @Test
    void rejectsTooWide() {
        assertThrows(LevelFormatException.class, () -> parser.parse(List.of(".".repeat(27))));
    }
}
