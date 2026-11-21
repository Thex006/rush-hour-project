package rushhour.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import rushhour.model.Board;

/**
 * Tests for {@link BoardFactory}: the default level, loading files and the fallback.
 */
class BoardFactoryTest {
    private final BoardFactory factory = new BoardFactory(new LevelParser());

    /** Temporary folder, deleted after each test. */
    @TempDir
    Path tempDir;

    /** The default level is 6x12, playable, and the heroes are on different rows. */
    @Test
    void defaultLevelIsPlayable() {
        Board board = factory.createDefault();
        assertEquals(6, board.getRows());
        assertEquals(12, board.getCols());
        assertTrue(board.isReadyForPlay());
        assertNotEquals(board.getVehicle('A').getRow(), board.getVehicle('B').getRow());
    }

    /** The default level matches levels/default.txt. */
    @Test
    void defaultLevelMatchesFile() throws Exception {
        Board fromFile = factory.fromFile(Path.of("levels", "default.txt"));
        assertEquals(factory.createDefault().toString(), fromFile.toString());
    }

    /** A valid file is loaded. */
    @Test
    void loadsFile() throws Exception {
        Path file = tempDir.resolve("level.txt");
        Files.write(file, List.of("AA..", "..BB"));
        Board board = factory.fromFile(file);
        assertEquals("AA..\n..BB\n", board.toString());
        assertEquals(board.toString(), factory.fromFileOrDefault(file).toString());
    }

    /** fromFile reports a missing file. */
    @Test
    void fromFileFailsForMissingFile() {
        assertThrows(IOException.class, () -> factory.fromFile(tempDir.resolve("missing.txt")));
    }

    /** No file, a missing file or a broken file all fall back to the default level. */
    @Test
    void fallsBackToDefault() throws IOException {
        String expected = factory.createDefault().toString();
        assertEquals(expected, factory.fromFileOrDefault(null).toString());
        assertEquals(expected, factory.fromFileOrDefault(tempDir.resolve("missing.txt")).toString());
        Path broken = tempDir.resolve("broken.txt");
        Files.write(broken, List.of("AA.", "BB..."));
        assertEquals(expected, factory.fromFileOrDefault(broken).toString());
    }

    /** A board written with toFile can be read back. */
    @Test
    void writeAndReadBack() throws Exception {
        Path file = tempDir.resolve("out.txt");
        Board board = factory.createDefault();
        factory.toFile(board, file);
        assertEquals(board.toString(), factory.fromFile(file).toString());
    }
}
