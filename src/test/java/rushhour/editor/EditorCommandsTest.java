package rushhour.editor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import rushhour.ai.RandomMoveStrategy;
import rushhour.database.JdbcBoardDao;
import rushhour.engine.GameRules;
import rushhour.loader.BoardFactory;
import rushhour.loader.LevelParser;
import rushhour.ui.ConsoleApp;
import rushhour.ui.Session;

/** Tests for the board editor commands, typed as text like a user would. */
class EditorCommandsTest {
    private static int counter = 0;
    private ByteArrayOutputStream buffer;
    private Session session;
    private ConsoleApp app;

    @BeforeEach
    void setUp() {
        counter++;
        buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        BoardFactory factory = new BoardFactory(new LevelParser());
        session = new Session(out, new JdbcBoardDao("jdbc:h2:mem:editor" + counter + ";DB_CLOSE_DELAY=-1"),
                factory, new GameRules(), new RandomMoveStrategy(new Random(1)), factory.createDefault());
        app = new ConsoleApp(session);
    }

    private String run(String line) {
        buffer.reset();
        app.executeLine(line);
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void editBoard() {
        run("new 3 6");
        run("add A h 2 a1");
        run("add b H 2 c3");
        run("add C v 2 f1");
        assertEquals("AA...C\n.....C\n..BB..\n", session.getBoard().toString());
        assertTrue(run("add D h 3 e2").contains("Error"));
        run("remove C");
        assertFalse(session.getBoard().hasVehicle('C'));
    }

    @Test
    void saveListOpen() {
        run("new 2 4");
        run("add A h 2 a1");
        run("add B h 2 c2");
        assertTrue(run("save my board").contains("#1"));
        assertTrue(run("list").contains("my board"));
        run("load");
        assertEquals(6, session.getBoard().getRows());
        run("open 1");
        assertEquals("AA..\n..BB\n", session.getBoard().toString());
        assertTrue(run("open 42").contains("no saved board"));
    }
}
