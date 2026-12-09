package rushhour.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

import rushhour.ai.MoveStrategy;
import rushhour.ai.RandomMoveStrategy;
import rushhour.loader.TestBoards;
import rushhour.model.Board;
import rushhour.model.Direction;
import rushhour.model.Move;
import rushhour.model.PlayerSide;
import rushhour.model.Vehicle;

/** Tests for Game: turn order, applying moves, winning, and edge cases. */
class GameTest {
    private final GameRules rules = new GameRules();

    private static MoveStrategy fixed(Move preferred) {
        return new MoveStrategy() {
            @Override
            public Move chooseMove(Board board, List<Move> legalMoves) {
                if (legalMoves.contains(preferred)) {
                    return preferred;
                }
                return legalMoves.get(0);
            }

            @Override
            public String getName() {
                return "fixed";
            }
        };
    }

    private Board openBoard() {
        return TestBoards.of(
                "......",
                ".AA...",
                "...BB.",
                "......");
    }

    @Test
    void humanMovesFirst() {
        Game game = new Game(openBoard(), rules, new RandomMoveStrategy(new Random(1)));
        assertEquals(PlayerSide.HUMAN, game.getCurrentPlayer());
        assertThrows(IllegalStateException.class, game::playMachineMove);
    }

    @Test
    void turnsAlternate() {
        Game game = new Game(openBoard(), rules, fixed(new Move('B', Direction.RIGHT, 1)));
        game.playHumanMove(new Move('A', Direction.LEFT, 1));
        assertEquals(PlayerSide.MACHINE, game.getCurrentPlayer());
        assertThrows(IllegalStateException.class, () -> game.playHumanMove(new Move('A', Direction.RIGHT, 1)));
        Move reply = game.playMachineMove();
        assertEquals(new Move('B', Direction.RIGHT, 1), reply);
        assertEquals(PlayerSide.HUMAN, game.getCurrentPlayer());
        assertEquals(List.of("HUMAN: A left 1", "MACHINE: B right 1"), game.getHistory());
    }

    @Test
    void moveChangesBoard() {
        Game game = new Game(openBoard(), rules, new RandomMoveStrategy());
        game.playHumanMove(new Move('B', Direction.LEFT, 3));
        assertEquals(0, game.getBoard().getVehicle('B').getCol());
    }

    @Test
    void illegalMoveChangesNothing() {
        Game game = new Game(openBoard(), rules, new RandomMoveStrategy());
        String before = game.getBoard().toString();
        assertThrows(IllegalMoveException.class, () -> game.playHumanMove(new Move('A', Direction.UP, 1)));
        assertThrows(IllegalMoveException.class, () -> game.playHumanMove(new Move('A', Direction.LEFT, 2)));
        assertEquals(before, game.getBoard().toString());
        assertEquals(PlayerSide.HUMAN, game.getCurrentPlayer());
        assertTrue(game.getHistory().isEmpty());
    }

    @Test
    void humanWins() {
        Game game = new Game(openBoard(), rules, new RandomMoveStrategy());
        game.playHumanMove(new Move('A', Direction.RIGHT, 9));
        assertTrue(game.isOver());
        assertEquals(PlayerSide.HUMAN, game.getWinner());
        assertFalse(game.getBoard().hasVehicle('A'));
        assertTrue(game.legalMovesForCurrentPlayer().isEmpty());
    }

    @Test
    void machineWins() {
        Game game = new Game(openBoard(), rules, fixed(new Move('B', Direction.LEFT, 4)));
        game.playHumanMove(new Move('A', Direction.LEFT, 1));
        game.playMachineMove();
        assertTrue(game.isOver());
        assertEquals(PlayerSide.MACHINE, game.getWinner());
    }

    @Test
    void noMovesAfterGameOver() {
        Game game = new Game(openBoard(), rules, new RandomMoveStrategy());
        game.playHumanMove(new Move('A', Direction.RIGHT, 5));
        assertThrows(IllegalStateException.class, () -> game.playHumanMove(new Move('B', Direction.LEFT, 1)));
        assertThrows(IllegalStateException.class, game::resign);
    }

    @Test
    void editorBoardIsNotChanged() {
        Board editor = openBoard();
        String before = editor.toString();
        Game game = new Game(editor, rules, new RandomMoveStrategy());
        game.playHumanMove(new Move('A', Direction.RIGHT, 2));
        assertEquals(before, editor.toString());
    }

    @Test
    void needsBothHeroes() {
        Board noB = TestBoards.of("AA....");
        assertThrows(IllegalStateException.class, () -> new Game(noB, rules, new RandomMoveStrategy()));
    }

    @Test
    void machineAlwaysHasAMoveAfterHumanMove() {
        Board board = TestBoards.of(
                "DAA.",
                "D.BB");
        Game game = new Game(board, rules, fixed(new Move('B', Direction.RIGHT, 1)));
        game.playHumanMove(new Move('B', Direction.LEFT, 1)); // the human pushes B left: "DBB."
        List<Move> machineMoves = game.legalMovesForCurrentPlayer();
        // B can go back, A can slide right; B cannot exit because D blocks it
        assertEquals(2, machineMoves.size());
        assertTrue(machineMoves.contains(new Move('B', Direction.RIGHT, 1)));
        assertEquals(new Move('B', Direction.RIGHT, 1), game.playMachineMove());
    }

    @Test
    void resign() {
        Game game = new Game(openBoard(), rules, new RandomMoveStrategy());
        game.resign();
        assertTrue(game.isOver());
        assertEquals(PlayerSide.MACHINE, game.getWinner());
    }

    @Test
    void randomGamesStayConsistent() {
        for (int seed = 0; seed < 50; seed++) {
            Random random = new Random(seed);
            Game game = new Game(openBoard(), rules, new RandomMoveStrategy(random));
            RandomMoveStrategy human = new RandomMoveStrategy(random);
            int turns = 0;
            while (!game.isOver() && turns < 400) {
                List<Move> moves = game.legalMovesForCurrentPlayer();
                game.playHumanMove(human.chooseMove(game.getBoard(), moves));
                if (!game.isOver()) {
                    game.playMachineMove();
                }
                turns++;
            }
            // vehicles never overlap: the number of covered cells equals the sum of lengths
            Board b = game.getBoard();
            int covered = 0;
            for (int r = 0; r < b.getRows(); r++) {
                for (int c = 0; c < b.getCols(); c++) {
                    if (b.getVehicleAt(r, c) != null) {
                        covered++;
                    }
                }
            }
            int lengths = 0;
            for (Vehicle v : b.getVehicles()) {
                lengths += v.getLength();
            }
            assertEquals(lengths, covered);
        }
    }
}
