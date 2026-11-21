package rushhour;

import java.util.Arrays;

import rushhour.io.LevelFormatException;
import rushhour.io.LevelParser;
import rushhour.model.Board;

/**
 * Test helper: builds a board from a small text picture, which makes tests easy to read.
 */
public final class TestBoards {

    /**
     * Not used: only static helpers.
     */
    private TestBoards() {
    }

    /**
     * Builds a board from rows such as "AA.C".
     *
     * @param rows the rows of the picture
     * @return the board
     */
    public static Board of(String... rows) {
        try {
            return new LevelParser().parse(Arrays.asList(rows));
        } catch (LevelFormatException e) {
            throw new IllegalArgumentException(e);
        }
    }
}
