package rushhour.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import rushhour.ai.MoveStrategy;
import rushhour.logging.GameLogger;
import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.PlayerSide;

/** One game between the human (hero A) and the machine (hero B). */
public class Game {
    private final GameLogger logger = new GameLogger();
    private final Board board;
    private final GameRules rules;
    private final MoveStrategy machineStrategy;
    private final List<String> history = new ArrayList<>();
    private PlayerSide currentPlayer = PlayerSide.HUMAN;
    private PlayerSide winner;

    /** Starts a new game. */
    public Game(Board startBoard, GameRules rules, MoveStrategy machineStrategy) {
        if (!startBoard.isReadyForPlay()) {
            throw new IllegalStateException("Board is not ready: it needs both hero cars, A and B");
        }
        this.board = startBoard.copy();
        this.rules = rules;
        this.machineStrategy = machineStrategy;
        logger.gameStarted(board, machineStrategy.getName());
    }

    /** Plays a move for the human player. */
    public void playHumanMove(Move move) {
        if (currentPlayer != PlayerSide.HUMAN) {
            throw new IllegalStateException("It is not the human's turn");
        }
        applyMove(move);
    }

    /** Lets the machine choose and play its move. */
    public Move playMachineMove() {
        if (currentPlayer != PlayerSide.MACHINE) {
            throw new IllegalStateException("It is not the machine's turn");
        }
        requireNotOver();
        List<Move> moves = rules.legalMoves(board, PlayerSide.MACHINE);
        logger.machineChoices(moves.size());
        Move move = machineStrategy.chooseMove(board, moves);
        applyMove(move);
        return move;
    }

    /** Checks and applies a move for the current player, then passes the turn or records the winner. */
    private void applyMove(Move move) {
        requireNotOver();
        try {
            rules.validate(board, move, currentPlayer);
        } catch (IllegalMoveException e) {
            logger.illegalMove(currentPlayer, move, e.getMessage());
            throw e;
        }
        history.add(currentPlayer + ": " + move);
        logger.movePlayed(history.size(), currentPlayer, move);
        if (rules.isWinningMove(board, move, currentPlayer)) {
            board.removeVehicle(move.getVehicleId());
            winner = currentPlayer;
            logger.gameOver(winner, history.size());
            return;
        }
        board.moveVehicle(move.getVehicleId(), move.getDistance());
        currentPlayer = currentPlayer.opponent();
    }

    /** Throws if the game has already been won. */
    private void requireNotOver() {
        if (isOver()) {
            throw new IllegalStateException("The game is over");
        }
    }

    /** Lists the moves the current player is allowed to make. */
    public List<Move> legalMovesForCurrentPlayer() {
        if (isOver()) {
            return new ArrayList<>();
        }
        return rules.legalMoves(board, currentPlayer);
    }

    /** Tells whether somebody has won. */
    public boolean isOver() {
        return winner != null;
    }

    /** Returns the winner. */
    public PlayerSide getWinner() {
        return winner;
    }

    /** Returns whose turn it is. */
    public PlayerSide getCurrentPlayer() {
        return currentPlayer;
    }

    /** Returns the game's board (the live position, not the editor's board). */
    public Board getBoard() {
        return board;
    }

    /** Returns the moves played so far, as text such as "HUMAN: C down 2". */
    public List<String> getHistory() {
        return Collections.unmodifiableList(history);
    }

    /** Ends the game early because the human gave up. */
    public void resign() {
        requireNotOver();
        winner = PlayerSide.MACHINE;
        history.add("HUMAN resigns");
        logger.resigned(history.size() - 1);
    }
}
