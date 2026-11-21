package rushhour.player;

import java.util.List;
import java.util.Random;

import rushhour.model.Board;
import rushhour.model.Move;

/**
 * The machine opponent required by the assignment: every board reachable in
 * one turn is equally likely.
 * <p>
 * {@link rushhour.game.GameRules#legalMoves} returns exactly one move per
 * reachable board, so picking a move uniformly at random is the same as
 * picking a reachable board uniformly at random.
 */
public class RandomMoveStrategy implements MoveStrategy {
    /** The random number generator. */
    private final Random random;

    /**
     * Creates the strategy with a normal random generator.
     */
    public RandomMoveStrategy() {
        this(new Random());
    }

    /**
     * Creates the strategy with a given random generator. Tests pass a
     * generator with a fixed seed so the results are repeatable.
     *
     * @param random the random number generator to use
     */
    public RandomMoveStrategy(Random random) {
        this.random = random;
    }

    /**
     * Picks one of the legal moves with equal probability.
     *
     * @param board      the current board (not used)
     * @param legalMoves all legal moves, never empty
     * @return a random legal move
     * @throws IllegalArgumentException if the list is empty
     */
    @Override
    public Move chooseMove(Board board, List<Move> legalMoves) {
        if (legalMoves.isEmpty()) {
            throw new IllegalArgumentException("No legal moves to choose from");
        }
        return legalMoves.get(random.nextInt(legalMoves.size()));
    }

    /**
     * Returns "random".
     *
     * @return the strategy name
     */
    @Override
    public String getName() {
        return "random";
    }
}
