package rushhour.ai;

import java.util.List;

import rushhour.engine.GameRules;
import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.PlayerSide;

/** A slightly smarter machine (optional, not the default): if hero B can drive out right now it does so, otherwise it falls back to a random move. */
public class GreedyMoveStrategy implements MoveStrategy {
    private final GameRules rules;
    private final MoveStrategy fallback;

    /** Creates the strategy. */
    public GreedyMoveStrategy(GameRules rules, MoveStrategy fallback) {
        this.rules = rules;
        this.fallback = fallback;
    }

    /** Returns a winning move if there is one, otherwise asks the fallback strategy. */
    @Override
    public Move chooseMove(Board board, List<Move> legalMoves) {
        for (Move move : legalMoves) {
            if (rules.isWinningMove(board, move, PlayerSide.MACHINE)) {
                return move;
            }
        }
        return fallback.chooseMove(board, legalMoves);
    }

    /** Returns "greedy". */
    @Override
    public String getName() {
        return "greedy";
    }
}
