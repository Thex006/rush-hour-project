package rushhour.loader;

import java.util.Arrays;

import rushhour.model.Board;

/** Test helper: builds a board from a small text picture, which makes tests easy to read. */
public final class TestBoards {

    private TestBoards() {
    }

    public static Board of(String... rows) {
        try {
            return new LevelParser().parse(Arrays.asList(rows));
        } catch (LevelFormatException e) {
            throw new IllegalArgumentException(e);
        }
    }
}
