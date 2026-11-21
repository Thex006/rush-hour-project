package rushhour.io;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import rushhour.model.Board;
import rushhour.model.Orientation;
import rushhour.model.Vehicle;

/**
 * <b>Factory:</b> the one place that knows how to create starting boards,
 * either the hardcoded default level or a level read from a file.
 * <p>
 * Callers just ask for "a board" and do not need to know where it comes
 * from or what to do when a file is broken.
 */
public class BoardFactory {
    /** Logger for this class. */
    private static final Logger LOG = LoggerFactory.getLogger(BoardFactory.class);

    /** Parser for level files. */
    private final LevelParser parser;

    /**
     * Creates a factory that uses the given parser for files.
     *
     * @param parser the level parser
     */
    public BoardFactory(LevelParser parser) {
        this.parser = parser;
    }

    /**
     * Creates the hardcoded default 6 x 12 level.
     * <pre>
     *   abcdefghijkl
     * 1 ....C......K
     * 2 ....C..DDD.K
     * 3 .AA.C....E.K   A (human) must exit on the right
     * 4 J.FFF.G..EBB   B (machine) must exit on the left
     * 5 J.....G.H...
     * 6 ..II....H...
     * </pre>
     *
     * @return a new default board
     */
    public Board createDefault() {
        Board board = new Board(6, 12);
        board.addVehicle(new Vehicle('A', Orientation.HORIZONTAL, 2, 2, 1));
        board.addVehicle(new Vehicle('B', Orientation.HORIZONTAL, 2, 3, 10));
        board.addVehicle(new Vehicle('C', Orientation.VERTICAL, 3, 0, 4));
        board.addVehicle(new Vehicle('D', Orientation.HORIZONTAL, 3, 1, 7));
        board.addVehicle(new Vehicle('E', Orientation.VERTICAL, 2, 2, 9));
        board.addVehicle(new Vehicle('F', Orientation.HORIZONTAL, 3, 3, 2));
        board.addVehicle(new Vehicle('G', Orientation.VERTICAL, 2, 3, 6));
        board.addVehicle(new Vehicle('H', Orientation.VERTICAL, 2, 4, 8));
        board.addVehicle(new Vehicle('I', Orientation.HORIZONTAL, 2, 5, 2));
        board.addVehicle(new Vehicle('J', Orientation.VERTICAL, 2, 3, 0));
        board.addVehicle(new Vehicle('K', Orientation.VERTICAL, 3, 0, 11));
        return board;
    }

    /**
     * Reads a level file.
     *
     * @param file the path of the .txt level file
     * @return the board in the file
     * @throws IOException          if the file cannot be read
     * @throws LevelFormatException if the content is not a valid level
     */
    public Board fromFile(Path file) throws IOException, LevelFormatException {
        Board board = parser.parse(Files.readAllLines(file, StandardCharsets.UTF_8));
        LOG.info("Loaded level {} ({}x{}, {} vehicles)", file, board.getRows(), board.getCols(), board.getVehicles().size());
        return board;
    }

    /**
     * Reads a level file, or returns the default level if there is no file
     * or the file is missing or invalid.
     *
     * @param file the level file, may be {@code null}
     * @return the board from the file, or the default board
     */
    public Board fromFileOrDefault(Path file) {
        if (file == null) {
            LOG.info("No level file given, using the default level");
            return createDefault();
        }
        try {
            return fromFile(file);
        } catch (IOException | LevelFormatException e) {
            LOG.warn("Could not load level {} ({}), using the default level", file, e.getMessage());
            return createDefault();
        }
    }

    /**
     * Writes a board to a level file.
     *
     * @param board the board to write
     * @param file  the file to create or overwrite
     * @throws IOException if the file cannot be written
     */
    public void toFile(Board board, Path file) throws IOException {
        Files.write(file, parser.format(board), StandardCharsets.UTF_8);
        LOG.info("Wrote level to {}", file);
    }
}
