package rushhour.player;

import java.util.List;

import rushhour.game.GameRules;
import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.PlayerSide;

/**
 * A slightly smarter machine (optional, not the default): if hero B can
 * drive out right now it does so, otherwise it falls back to a random move.
 * <p>
 * It exists to show that the Strategy pattern lets us swap the machine's
 * behaviour without touching {@link rushhour.game.Game}.
 */
public class GreedyMoveStrategy implements MoveStrategy {
    /** Rules used to recognise a winning move. */
    private final GameRules rules;
    /** Strategy used when there is no winning move. */
    private final MoveStrategy fallback;

    /**
     * Creates the strategy.
     *
     * @param rules    the rules, used to recognise a winning move
     * @param fallback the strategy used when there is no winning move
     */
    public GreedyMoveStrategy(GameRules rules, MoveStrategy fallback) {
        this.rules = rules;
        this.fallback = fallback;
    }

    /**
     * Returns a winning move if there is one, otherwise asks the fallback strategy.
     *
     * @param board      the current board
     * @param legalMoves all legal moves for the machine, never empty
     * @return the chosen move
     */
    @Override
    public Move chooseMove(Board board, List<Move> legalMoves) {
        for (Move move : legalMoves) {
            if (rules.isWinningMove(board, move, PlayerSide.MACHINE)) {
                return move;
            }
        }
        return fallback.chooseMove(board, legalMoves);
    }

    /**
     * Returns "greedy".
     *
     * @return the strategy name
     */
    @Override
    public String getName() {
        return "greedy";
    }
}
