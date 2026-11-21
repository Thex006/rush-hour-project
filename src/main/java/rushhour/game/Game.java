package rushhour.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.PlayerSide;
import rushhour.player.MoveStrategy;

/**
 * One game between the human (hero A) and the machine (hero B).
 * <p>
 * The game keeps its own copy of the board, knows whose turn it is,
 * applies moves using {@link GameRules}, and detects the winner.
 * The human always moves first. Every move is written to the log.
 */
public class Game {
    /** Logger for this class (writes the game log). */
    private static final Logger LOG = LoggerFactory.getLogger(Game.class);

    /** The live game board (a copy of the start board). */
    private final Board board;
    /** The rules used to check moves. */
    private final GameRules rules;
    /** How the machine chooses its moves. */
    private final MoveStrategy machineStrategy;
    /** The moves played so far, as text. */
    private final List<String> history = new ArrayList<>();
    /** Whose turn it is. */
    private PlayerSide currentPlayer = PlayerSide.HUMAN;
    /** The winner, or null while the game is running. */
    private PlayerSide winner;

    /**
     * Starts a new game. The given board is copied, so the editor's board is not changed.
     *
     * @param startBoard      the starting position (must contain hero cars A and B)
     * @param rules           the game rules
     * @param machineStrategy how the machine chooses its moves
     * @throws IllegalStateException if the board is not ready for play
     */
    public Game(Board startBoard, GameRules rules, MoveStrategy machineStrategy) {
        List<String> problems = startBoard.problemsForPlay();
        if (!problems.isEmpty()) {
            throw new IllegalStateException("Board is not ready: " + String.join(", ", problems));
        }
        this.board = startBoard.copy();
        this.rules = rules;
        this.machineStrategy = machineStrategy;
        LOG.info("New game started on a {}x{} board with {} vehicles, strategy={}",
                board.getRows(), board.getCols(), board.getVehicles().size(), machineStrategy.getName());
        LOG.debug("Start position:\n{}", board);
    }

    /**
     * Plays a move for the human player.
     *
     * @param move the move typed by the user
     * @throws IllegalStateException if the game is over or it is not the human's turn
     * @throws IllegalMoveException  if the rules do not allow the move
     */
    public void playHumanMove(Move move) {
        if (currentPlayer != PlayerSide.HUMAN) {
            throw new IllegalStateException("It is not the human's turn");
        }
        applyMove(move);
    }

    /**
     * Lets the machine choose and play its move.
     * <p>
     * The machine always has at least one legal move: the human's last move
     * can always be slid back, because the cells it left are empty again.
     *
     * @return the move the machine played
     * @throws IllegalStateException if the game is over or it is not the machine's turn
     */
    public Move playMachineMove() {
        if (currentPlayer != PlayerSide.MACHINE) {
            throw new IllegalStateException("It is not the machine's turn");
        }
        requireNotOver();
        List<Move> moves = rules.legalMoves(board, PlayerSide.MACHINE);
        LOG.debug("Machine chooses among {} possible next boards", moves.size());
        Move move = machineStrategy.chooseMove(board, moves);
        applyMove(move);
        return move;
    }

    /**
     * Checks and applies a move for the current player, then passes the turn
     * or records the winner.
     *
     * @param move the move to apply
     */
    private void applyMove(Move move) {
        requireNotOver();
        try {
            rules.validate(board, move, currentPlayer);
        } catch (IllegalMoveException e) {
            LOG.debug("{} tried illegal move {}: {}", currentPlayer, move, e.getMessage());
            throw e;
        }
        history.add(currentPlayer + ": " + move);
        if (rules.isWinningMove(board, move, currentPlayer)) {
            board.removeVehicle(move.getVehicleId());
            winner = currentPlayer;
            LOG.info("Move {} by {}: {} -> hero leaves the board", history.size(), currentPlayer, move);
            LOG.info("Game over, winner: {} after {} moves", winner, history.size());
            return;
        }
        board.moveVehicle(move.getVehicleId(), move.getDistance());
        LOG.info("Move {} by {}: {}", history.size(), currentPlayer, move);
        currentPlayer = currentPlayer.opponent();
    }

    /**
     * Throws if the game has already been won.
     */
    private void requireNotOver() {
        if (isOver()) {
            throw new IllegalStateException("The game is over");
        }
    }

    /**
     * Lists the moves the current player is allowed to make.
     *
     * @return the legal moves (empty when the game is over)
     */
    public List<Move> legalMovesForCurrentPlayer() {
        if (isOver()) {
            return Collections.emptyList();
        }
        return rules.legalMoves(board, currentPlayer);
    }

    /**
     * Tells whether somebody has won.
     *
     * @return true if the game is finished
     */
    public boolean isOver() {
        return winner != null;
    }

    /**
     * Returns the winner.
     *
     * @return the winning side, or {@code null} while the game is running
     */
    public PlayerSide getWinner() {
        return winner;
    }

    /**
     * Returns whose turn it is.
     *
     * @return the player to move
     */
    public PlayerSide getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Returns the game's board (the live position, not the editor's board).
     *
     * @return the current board
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Returns the moves played so far, as text such as "HUMAN: C down 2".
     *
     * @return a read-only list of played moves
     */
    public List<String> getHistory() {
        return Collections.unmodifiableList(history);
    }

    /**
     * Ends the game early because the human gave up. The machine is the winner.
     */
    public void resign() {
        requireNotOver();
        winner = PlayerSide.MACHINE;
        history.add("HUMAN resigns");
        LOG.info("Human resigned after {} moves, winner: MACHINE", history.size() - 1);
    }
}
