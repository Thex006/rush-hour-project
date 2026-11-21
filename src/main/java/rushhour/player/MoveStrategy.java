package rushhour.player;

import java.util.List;

import rushhour.model.Board;
import rushhour.model.Move;

/**
 * <b>Strategy pattern:</b> the way the machine chooses a move.
 * <p>
 * {@link rushhour.game.Game} only knows this interface, so a different
 * machine behaviour can be plugged in without changing the game class.
 */
public interface MoveStrategy {

    /**
     * Chooses one move from the list of legal moves.
     *
     * @param board      the current board (for strategies that want to look at it)
     * @param legalMoves all legal moves, never empty
     * @return one element of {@code legalMoves}
     */
    Move chooseMove(Board board, List<Move> legalMoves);

    /**
     * Returns a short name for logs and messages.
     *
     * @return the strategy name
     */
    String getName();
}
