package rushhour.ai;

import java.util.List;
import java.util.Random;

import rushhour.model.Board;
import rushhour.model.Move;

/** The machine opponent required by the assignment: every board reachable in one turn is equally likely. */
public class RandomMoveStrategy implements MoveStrategy {
    private final Random random;

    /** Creates the strategy with a normal random generator. */
    public RandomMoveStrategy() {
        this(new Random());
    }

    /** Creates the strategy with a given random generator. */
    public RandomMoveStrategy(Random random) {
        this.random = random;
    }

    /** Picks one of the legal moves with equal probability. */
    @Override
    public Move chooseMove(Board board, List<Move> legalMoves) {
        if (legalMoves.isEmpty()) {
            throw new IllegalArgumentException("No legal moves to choose from");
        }
        return legalMoves.get(random.nextInt(legalMoves.size()));
    }

    /** Returns "random". */
    @Override
    public String getName() {
        return "random";
    }
}
