package rushhour.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import rushhour.TestBoards;
import rushhour.db.JdbcBoardDao;
import rushhour.game.GameRules;
import rushhour.io.BoardFactory;
import rushhour.io.LevelParser;
import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.player.MoveStrategy;
import rushhour.player.RandomMoveStrategy;

/**
 * Tests for the command interface: commands are typed as text and the output is checked.
 */
class ConsoleAppTest {
    private static int counter = 0;
    private ByteArrayOutputStream buffer;
    private Session session;
    private ConsoleApp app;

    /** A console with an in-memory database and a seeded random machine. */
    @BeforeEach
    void setUp() {
        counter++;
        buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        BoardFactory factory = new BoardFactory(new LevelParser());
        session = new Session(out, new JdbcBoardDao("jdbc:h2:mem:cli" + counter + ";DB_CLOSE_DELAY=-1"),
                factory, new GameRules(), new RandomMoveStrategy(new Random(1)), factory.createDefault());
        app = new ConsoleApp(session);
    }

    /**
     * Runs one command and returns what it printed.
     *
     * @param line the command line
     * @return the printed text
     */
    private String run(String line) {
        buffer.reset();
        app.executeLine(line);
        return buffer.toString(StandardCharsets.UTF_8);
    }

    /** help lists every command. */
    @Test
    void helpListsCommands() {
        String output = run("help");
        for (Command command : app.getCommands()) {
            assertTrue(output.contains(command.getName()), command.getName());
        }
    }

    /** Unknown commands and wrong arguments print a message instead of crashing. */
    @Test
    void errorsArePrinted() {
        assertTrue(run("fly").contains("Unknown command"));
        assertTrue(run("new 6").contains("Usage"));
        assertTrue(run("new six 12").contains("must be a number"));
        assertTrue(run("move A right 1").contains("No game is running"));
        assertEquals("", run("   "));
    }

    /** The editor commands build a board. */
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

    /** The board is drawn with exit markers for both heroes. */
    @Test
    void showDrawsExits() {
        String output = run("show");
        assertTrue(output.contains("a b c d e f g h i j k l"));
        assertTrue(output.contains(">"));
        assertTrue(output.contains("<"));
    }

    /** Save, list and open go through the database. */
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

    /** Starting a game switches to game mode: editor commands are blocked, moves are listed. */
    @Test
    void playStartsGameMode() {
        session.setBoard(TestBoards.of(
                "...C....",
                "AA.C....",
                ".....BB.",
                "........"));
        assertTrue(run("play").contains("Game started"));
        assertNotNull(session.getGame());
        assertTrue(run("new 3 3").contains("Not possible during a game"));
        assertTrue(run("moves").contains("move C down 2"));
        assertTrue(run("move C down 2").contains("Machine plays"));
    }

    /** With a machine that always replies with a fixed move, the result is exact. */
    @Test
    void deterministicGame() {
        session.setBoard(TestBoards.of(
                "...C....",
                "AA.C....",
                ".....BB.",
                "........"));
        session.setMachineStrategy(new MoveStrategy() {
            @Override
            public Move chooseMove(Board board, List<Move> legalMoves) {
                return legalMoves.stream().filter(m -> m.getVehicleId() == 'B').findFirst().orElse(legalMoves.get(0));
            }

            @Override
            public String getName() {
                return "test";
            }
        });
        run("play");
        assertTrue(run("move C down 2").contains("Machine plays: B left 1"));
        String result = run("move A right 9");
        assertTrue(result.contains("You win!"));
        assertNull(session.getGame());
    }

    /** Illegal moves are explained and the game goes on. */
    @Test
    void illegalMoveIsExplained() {
        run("play");
        assertTrue(run("move A up 1").contains("cannot move up"));
        assertTrue(run("move C up 1").contains("leave the board"));
        assertTrue(run("move Z left 1").contains("no vehicle Z"));
        assertNotNull(session.getGame());
    }

    /** resign ends the game; exit stops the program. */
    @Test
    void resignAndExit() {
        run("play");
        assertTrue(run("resign").contains("resigned"));
        assertNull(session.getGame());
        run("exit");
        assertFalse(session.isRunning());
    }

    /** The ai command switches the machine strategy. */
    @Test
    void switchStrategy() {
        assertTrue(run("ai greedy").contains("greedy"));
        assertEquals("greedy", session.getMachineStrategy().getName());
        assertTrue(run("ai smart").contains("Usage"));
    }

    /** run() reads commands until exit. */
    @Test
    void runLoop() throws Exception {
        app.run(new BufferedReader(new StringReader("show\nexit\nshow\n")));
        String output = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Bye!"));
        assertFalse(session.isRunning());
    }
}
