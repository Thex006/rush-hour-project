package rushhour.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import rushhour.loader.BoardFactory;
import rushhour.loader.LevelParser;
import rushhour.loader.TestBoards;
import rushhour.model.Board;

/** Tests for JdbcBoardDao with an in-memory H2 database (fresh for every test). */
class JdbcBoardDaoTest {
    private static int counter = 0;
    private JdbcBoardDao dao;

    @BeforeEach
    void setUp() {
        counter++;
        dao = new JdbcBoardDao("jdbc:h2:mem:test" + counter + ";DB_CLOSE_DELAY=-1");
    }

    @Test
    void saveAndLoad() {
        Board board = new BoardFactory(new LevelParser()).createDefault();
        int id = dao.save("default", board);
        Board loaded = dao.findById(id);
        assertNotNull(loaded);
        assertEquals(board.toString(), loaded.toString());
        assertEquals(board.getRows(), loaded.getRows());
        assertEquals(board.getCols(), loaded.getCols());
    }

    @Test
    void findMissing() {
        assertNull(dao.findById(999));
    }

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

    @Test
    void emptyBoard() {
        int id = dao.save("empty", new Board(3, 5));
        assertEquals(0, dao.findAll().get(0).getVehicleCount());
        assertEquals(".....\n.....\n.....\n", dao.findById(id).toString());
    }

    @Test
    void delete() {
        int id = dao.save("x", TestBoards.of("AA..", "..BB"));
        assertTrue(dao.delete(id));
        assertNull(dao.findById(id));
        assertFalse(dao.delete(id));
        assertTrue(dao.findAll().isEmpty());
    }

    @Test
    void dataSurvivesReopening() {
        String url = "jdbc:h2:mem:reopen" + counter + ";DB_CLOSE_DELAY=-1";
        new JdbcBoardDao(url).save("kept", TestBoards.of("AA..", "..BB"));
        assertEquals(1, new JdbcBoardDao(url).findAll().size());
    }
}
