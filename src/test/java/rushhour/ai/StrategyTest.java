package rushhour.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.junit.jupiter.api.Test;

import rushhour.engine.GameRules;
import rushhour.loader.TestBoards;
import rushhour.model.Board;
import rushhour.model.Direction;
import rushhour.model.Move;
import rushhour.model.PlayerSide;

/** Tests for the machine strategies RandomMoveStrategy and GreedyMoveStrategy. */
class StrategyTest {
    private final GameRules rules = new GameRules();
    private final Board board = TestBoards.of(
            "C.....",
            "C..AA.",
            "...BB.");

    @Test
    void randomReturnsALegalMove() {
        RandomMoveStrategy strategy = new RandomMoveStrategy(new Random(42));
        List<Move> moves = rules.legalMoves(board, PlayerSide.MACHINE);
        for (int i = 0; i < 200; i++) {
            assertTrue(moves.contains(strategy.chooseMove(board, moves)));
        }
    }

    @Test
    void randomIsUniform() {
        RandomMoveStrategy strategy = new RandomMoveStrategy(new Random(7));
        List<Move> moves = rules.legalMoves(board, PlayerSide.MACHINE);
        int rounds = 60_000;
        Map<Move, Integer> counts = new HashMap<>();
        for (int i = 0; i < rounds; i++) {
            Move move = strategy.chooseMove(board, moves);
            counts.put(move, counts.getOrDefault(move, 0) + 1);
        }
        assertEquals(moves.size(), counts.size(), "every move must be chosen at least once");
        double expected = (double) rounds / moves.size();
        for (int count : counts.values()) {
            assertTrue(Math.abs(count - expected) < expected * 0.1, "count " + count + " too far from " + expected);
        }
    }

    @Test
    void sameSeedSameChoices() {
        List<Move> moves = rules.legalMoves(board, PlayerSide.MACHINE);
        RandomMoveStrategy a = new RandomMoveStrategy(new Random(3));
        RandomMoveStrategy b = new RandomMoveStrategy(new Random(3));
        for (int i = 0; i < 20; i++) {
            assertEquals(a.chooseMove(board, moves), b.chooseMove(board, moves));
        }
    }

    @Test
    void randomRejectsEmptyList() {
        assertThrows(IllegalArgumentException.class,
                () -> new RandomMoveStrategy().chooseMove(board, new ArrayList<>()));
    }

    @Test
    void greedyTakesWinningMove() {
        GreedyMoveStrategy greedy = new GreedyMoveStrategy(rules, new RandomMoveStrategy(new Random(1)));
        List<Move> moves = rules.legalMoves(board, PlayerSide.MACHINE);
        assertEquals(new Move('B', Direction.LEFT, 4), greedy.chooseMove(board, moves));
        assertEquals("greedy", greedy.getName());
    }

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
