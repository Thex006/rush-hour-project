package rushhour.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.PlayerSide;

/** Writes what happens in a game to the log file (logs/rushhour.log). */
public class GameLogger {
    private static final Logger LOG = LoggerFactory.getLogger(GameLogger.class);

    /** Logs the start of a game. */
    public void gameStarted(Board board, String strategyName) {
        LOG.info("New game started on a {}x{} board with {} vehicles, strategy={}",
                board.getRows(), board.getCols(), board.getVehicles().size(), strategyName);
        LOG.debug("Start position:\n{}", board);
    }

    /** Logs a move that was played. */
    public void movePlayed(int number, PlayerSide player, Move move) {
        LOG.info("Move {} by {}: {}", number, player, move);
    }

    /** Logs a move that the rules did not allow. */
    public void illegalMove(PlayerSide player, Move move, String reason) {
        LOG.debug("{} tried illegal move {}: {}", player, move, reason);
    }

    /** Logs how many moves the machine can choose from. */
    public void machineChoices(int count) {
        LOG.debug("Machine chooses among {} possible next boards", count);
    }

    /** Logs the end of a game. */
    public void gameOver(PlayerSide winner, int moves) {
        LOG.info("Game over, winner: {} after {} moves", winner, moves);
    }

    /** Logs that the human gave up. */
    public void resigned(int moves) {
        LOG.info("Human resigned after {} moves, winner: MACHINE", moves);
    }
}
