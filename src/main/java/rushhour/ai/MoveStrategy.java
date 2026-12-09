package rushhour.ai;

import java.util.List;

import rushhour.model.Board;
import rushhour.model.Move;

/** Strategy pattern: the way the machine chooses a move. */
public interface MoveStrategy {

    /** Chooses one move from the list of legal moves. */
    Move chooseMove(Board board, List<Move> legalMoves);

    /** Returns a short name for logs and messages. */
    String getName();
}
