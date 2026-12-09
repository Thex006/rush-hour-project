package rushhour.loader;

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

/** Tests for BoardFactory: the default level, loading files and the fallback. */
class BoardFactoryTest {
    private final BoardFactory factory = new BoardFactory(new LevelParser());

    @TempDir
    Path tempDir;

    @Test
    void defaultLevelIsPlayable() {
        Board board = factory.createDefault();
        assertEquals(6, board.getRows());
        assertEquals(12, board.getCols());
        assertTrue(board.isReadyForPlay());
        assertNotEquals(board.getVehicle('A').getRow(), board.getVehicle('B').getRow());
    }

    @Test
    void defaultLevelMatchesFile() throws Exception {
        Board fromFile = factory.fromFile(Path.of("levels", "default.txt"));
        assertEquals(factory.createDefault().toString(), fromFile.toString());
    }

    @Test
    void loadsFile() throws Exception {
        Path file = tempDir.resolve("level.txt");
        Files.write(file, List.of("AA..", "..BB"));
        Board board = factory.fromFile(file);
        assertEquals("AA..\n..BB\n", board.toString());
        assertEquals(board.toString(), factory.fromFileOrDefault(file).toString());
    }

    @Test
    void fromFileFailsForMissingFile() {
        assertThrows(IOException.class, () -> factory.fromFile(tempDir.resolve("missing.txt")));
    }

    @Test
    void fallsBackToDefault() throws IOException {
        String expected = factory.createDefault().toString();
        assertEquals(expected, factory.fromFileOrDefault(null).toString());
        assertEquals(expected, factory.fromFileOrDefault(tempDir.resolve("missing.txt")).toString());
        Path broken = tempDir.resolve("broken.txt");
        Files.write(broken, List.of("AA.", "BB..."));
        assertEquals(expected, factory.fromFileOrDefault(broken).toString());
    }

    @Test
    void writeAndReadBack() throws Exception {
        Path file = tempDir.resolve("out.txt");
        Board board = factory.createDefault();
        factory.toFile(board, file);
        assertEquals(board.toString(), factory.fromFile(file).toString());
    }
}
