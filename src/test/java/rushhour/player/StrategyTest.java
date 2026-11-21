package rushhour.player;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.junit.jupiter.api.Test;

import rushhour.TestBoards;
import rushhour.game.GameRules;
import rushhour.model.Board;
import rushhour.model.Direction;
import rushhour.model.Move;
import rushhour.model.PlayerSide;

/**
 * Tests for the machine strategies {@link RandomMoveStrategy} and {@link GreedyMoveStrategy}.
 */
class StrategyTest {
    private final GameRules rules = new GameRules();
    private final Board board = TestBoards.of(
            "C.....",
            "C..AA.",
            "...BB.");

    /** The random strategy always returns one of the legal moves. */
    @Test
    void randomReturnsALegalMove() {
        RandomMoveStrategy strategy = new RandomMoveStrategy(new Random(42));
        List<Move> moves = rules.legalMoves(board, PlayerSide.MACHINE);
        for (int i = 0; i < 200; i++) {
            assertTrue(moves.contains(strategy.chooseMove(board, moves)));
        }
    }

    /** Each possible move is chosen roughly equally often (uniform distribution). */
    @Test
    void randomIsUniform() {
        RandomMoveStrategy strategy = new RandomMoveStrategy(new Random(7));
        List<Move> moves = rules.legalMoves(board, PlayerSide.MACHINE);
        int rounds = 60_000;
        Map<Move, Integer> counts = new HashMap<>();
        for (int i = 0; i < rounds; i++) {
            counts.merge(strategy.chooseMove(board, moves), 1, Integer::sum);
        }
        assertEquals(moves.size(), counts.size(), "every move must be chosen at least once");
        double expected = (double) rounds / moves.size();
        for (int count : counts.values()) {
            assertTrue(Math.abs(count - expected) < expected * 0.1, "count " + count + " too far from " + expected);
        }
    }

    /** The same seed gives the same choices (repeatable tests). */
    @Test
    void sameSeedSameChoices() {
        List<Move> moves = rules.legalMoves(board, PlayerSide.MACHINE);
        RandomMoveStrategy a = new RandomMoveStrategy(new Random(3));
        RandomMoveStrategy b = new RandomMoveStrategy(new Random(3));
        for (int i = 0; i < 20; i++) {
            assertEquals(a.chooseMove(board, moves), b.chooseMove(board, moves));
        }
    }

    /** Choosing from an empty list is an error. */
    @Test
    void randomRejectsEmptyList() {
        assertThrows(IllegalArgumentException.class,
                () -> new RandomMoveStrategy().chooseMove(board, new ArrayList<>()));
    }

    /** The greedy strategy takes the winning move when there is one. */
    @Test
    void greedyTakesWinningMove() {
        GreedyMoveStrategy greedy = new GreedyMoveStrategy(rules, new RandomMoveStrategy(new Random(1)));
        List<Move> moves = rules.legalMoves(board, PlayerSide.MACHINE);
        assertEquals(new Move('B', Direction.LEFT, 4), greedy.chooseMove(board, moves));
        assertEquals("greedy", greedy.getName());
    }

    /** Without a winning move, the greedy strategy uses its fallback. */
    @Test
    void greedyFallsBack() {
        Board blocked = TestBoards.of(
                "C.....",
                "C..AA.",
                "C..BB.");
        List<Move> moves = rules.legalMoves(blocked, PlayerSide.MACHINE);
        MoveStrategy first = new MoveStrategy() {
            @Override
            public Move chooseMove(Board b, List<Move> legal) {
                return legal.get(0);
            }

            @Override
            public String getName() {
                return "first";
            }
        };
        GreedyMoveStrategy greedy = new GreedyMoveStrategy(rules, first);
        assertEquals(moves.get(0), greedy.chooseMove(blocked, moves));
    }
}
