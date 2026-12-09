package rushhour.ui;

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

import rushhour.ai.MoveStrategy;
import rushhour.ai.RandomMoveStrategy;
import rushhour.database.JdbcBoardDao;
import rushhour.engine.GameRules;
import rushhour.loader.BoardFactory;
import rushhour.loader.LevelParser;
import rushhour.loader.TestBoards;
import rushhour.model.Board;
import rushhour.model.Move;

/** Tests for the command interface: commands are typed as text and the output is checked. */
class ConsoleAppTest {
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
        session = new Session(out, new JdbcBoardDao("jdbc:h2:mem:cli" + counter + ";DB_CLOSE_DELAY=-1"),
                factory, new GameRules(), new RandomMoveStrategy(new Random(1)), factory.createDefault());
        app = new ConsoleApp(session);
    }

    private String run(String line) {
        buffer.reset();
        app.executeLine(line);
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void helpListsCommands() {
        String output = run("help");
        for (Command command : app.getCommands()) {
            assertTrue(output.contains(command.getName()), command.getName());
        }
    }

    @Test
    void errorsArePrinted() {
        assertTrue(run("fly").contains("Unknown command"));
        assertTrue(run("new 6").contains("Usage"));
        assertTrue(run("new six 12").contains("must be a number"));
        assertTrue(run("move A right 1").contains("No game is running"));
        assertEquals("", run("   "));
    }

    @Test
    void showDrawsExits() {
        String output = run("show");
        assertTrue(output.contains("a b c d e f g h i j k l"));
        assertTrue(output.contains(">"));
        assertTrue(output.contains("<"));
    }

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
                for (Move move : legalMoves) {
                    if (move.getVehicleId() == 'B') {
                        return move;
                    }
                }
                return legalMoves.get(0);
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

    @Test
    void illegalMoveIsExplained() {
        run("play");
        assertTrue(run("move A up 1").contains("cannot move up"));
        assertTrue(run("move C up 1").contains("leave the board"));
        assertTrue(run("move Z left 1").contains("no vehicle Z"));
        assertNotNull(session.getGame());
    }

    @Test
    void resignAndExit() {
        run("play");
        assertTrue(run("resign").contains("resigned"));
        assertNull(session.getGame());
        run("exit");
        assertFalse(session.isRunning());
    }

    @Test
    void switchStrategy() {
        assertTrue(run("ai greedy").contains("greedy"));
        assertEquals("greedy", session.getMachineStrategy().getName());
        assertTrue(run("ai smart").contains("Usage"));
    }

    @Test
    void runLoop() throws Exception {
        app.run(new BufferedReader(new StringReader("show\nexit\nshow\n")));
        String output = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Bye!"));
        assertFalse(session.isRunning());
    }
}
