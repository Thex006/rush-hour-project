package rushhour.loader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import rushhour.model.Board;
import rushhour.model.Orientation;
import rushhour.model.Vehicle;

/** Factory: the one place that knows how to create starting boards, either the hardcoded default level or a level read from a file. */
public class BoardFactory {
    private static final Logger LOG = LoggerFactory.getLogger(BoardFactory.class);

    private final LevelParser parser;

    /** Creates a factory that uses the given parser for files. */
    public BoardFactory(LevelParser parser) {
        this.parser = parser;
    }

    /** Creates the hardcoded default 6 x 12 level. */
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

    /** Reads a level file. */
    public Board fromFile(Path file) throws IOException, LevelFormatException {
        Board board = parser.parse(Files.readAllLines(file, StandardCharsets.UTF_8));
        LOG.info("Loaded level {} ({}x{}, {} vehicles)", file, board.getRows(), board.getCols(), board.getVehicles().size());
        return board;
    }

    /** Reads a level file, or returns the default level if there is no file or the file is missing or invalid. */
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

    /** Writes a board to a level file. */
    public void toFile(Board board, Path file) throws IOException {
        Files.write(file, parser.format(board), StandardCharsets.UTF_8);
        LOG.info("Wrote level to {}", file);
    }
}
