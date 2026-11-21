package rushhour.db;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import rushhour.TestBoards;
import rushhour.io.BoardFactory;
import rushhour.io.LevelParser;
import rushhour.model.Board;

/**
 * Tests for {@link JdbcBoardDao} with an in-memory H2 database (fresh for every test).
 */
class JdbcBoardDaoTest {
    private static int counter = 0;
    private JdbcBoardDao dao;

    /** Creates a new, empty in-memory database for each test. */
    @BeforeEach
    void setUp() {
        counter++;
        dao = new JdbcBoardDao("jdbc:h2:mem:test" + counter + ";DB_CLOSE_DELAY=-1");
    }

    /** A saved board is loaded back exactly as it was. */
    @Test
    void saveAndLoad() {
        Board board = new BoardFactory(new LevelParser()).createDefault();
        int id = dao.save("default", board);
        Optional<Board> loaded = dao.findById(id);
        assertTrue(loaded.isPresent());
        assertEquals(board.toString(), loaded.get().toString());
        assertEquals(board.getRows(), loaded.get().getRows());
        assertEquals(board.getCols(), loaded.get().getCols());
    }

    /** Loading an unknown id gives an empty Optional. */
    @Test
    void findMissing() {
        assertFalse(dao.findById(999).isPresent());
    }

    /** Each save creates a new record; list shows them in order with vehicle counts. */
    @Test
    void listBoards() {
        assertTrue(dao.findAll().isEmpty());
        int first = dao.save("one", TestBoards.of("AA..", "..BB"));
        int second = dao.save("two", TestBoards.of("AA.C", "BB.C"));
        assertNotEquals(first, second);
        List<SavedBoard> all = dao.findAll();
        assertEquals(2, all.size());
        assertEquals("one", all.get(0).getName());
        assertEquals(2, all.get(0).getVehicleCount());
        assertEquals(3, all.get(1).getVehicleCount());
        assertEquals(2, all.get(1).getRows());
        assertEquals(4, all.get(1).getCols());
    }

    /** An empty board (no vehicles) can be saved and loaded too. */
    @Test
    void emptyBoard() {
        int id = dao.save("empty", new Board(3, 5));
        assertEquals(0, dao.findAll().get(0).getVehicleCount());
        assertEquals(".....\n.....\n.....\n", dao.findById(id).get().toString());
    }

    /** Deleting removes the board (and its vehicles via ON DELETE CASCADE). */
    @Test
    void delete() {
        int id = dao.save("x", TestBoards.of("AA..", "..BB"));
        assertTrue(dao.delete(id));
        assertFalse(dao.findById(id).isPresent());
        assertFalse(dao.delete(id));
        assertTrue(dao.findAll().isEmpty());
    }

    /** Opening the same database again keeps the saved boards (tables are not recreated). */
    @Test
    void dataSurvivesReopening() {
        String url = "jdbc:h2:mem:reopen" + counter + ";DB_CLOSE_DELAY=-1";
        new JdbcBoardDao(url).save("kept", TestBoards.of("AA..", "..BB"));
        assertEquals(1, new JdbcBoardDao(url).findAll().size());
    }
}
