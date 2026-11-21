package rushhour.cli;

import java.io.PrintStream;

import rushhour.db.BoardDao;
import rushhour.game.Game;
import rushhour.game.GameRules;
import rushhour.io.BoardFactory;
import rushhour.model.Board;
import rushhour.player.MoveStrategy;

/**
 * The state shared by all commands while the program runs: the board being
 * edited, the running game (if any), and the services commands need.
 * <p>
 * The program is in one of two modes: <i>editor</i> mode ({@code game == null})
 * or <i>game</i> mode ({@code game != null}).
 */
public class Session {
    /** Where messages are printed. */
    private final PrintStream out;
    /** Storage for saved boards. */
    private final BoardDao dao;
    /** Creates default boards and reads level files. */
    private final BoardFactory boardFactory;
    /** The game rules. */
    private final GameRules rules;
    /** The board being edited. */
    private Board board;
    /** The running game, or null in editor mode. */
    private Game game;
    /** The machine strategy used for new games. */
    private MoveStrategy machineStrategy;
    /** False once the user typed exit. */
    private boolean running = true;

    /**
     * Creates the session.
     *
     * @param out             where to print messages
     * @param dao             the board storage
     * @param boardFactory    creates default boards and reads level files
     * @param rules           the game rules
     * @param machineStrategy the machine's strategy for new games
     * @param board           the first board shown in the editor
     */
    public Session(PrintStream out, BoardDao dao, BoardFactory boardFactory, GameRules rules,
                   MoveStrategy machineStrategy, Board board) {
        this.out = out;
        this.dao = dao;
        this.boardFactory = boardFactory;
        this.rules = rules;
        this.machineStrategy = machineStrategy;
        this.board = board;
    }

    /**
     * Throws if a game is running. Used by editor commands.
     *
     * @throws IllegalStateException during a game
     */
    public void requireEditorMode() {
        if (game != null) {
            throw new IllegalStateException("Not possible during a game (type 'resign' to stop the game)");
        }
    }

    /**
     * Returns the running game or throws if there is none. Used by game commands.
     *
     * @return the running game
     * @throws IllegalStateException if no game is running
     */
    public Game requireGame() {
        if (game == null) {
            throw new IllegalStateException("No game is running (type 'play' to start one)");
        }
        return game;
    }

    /**
     * Returns the output stream.
     *
     * @return the output
     */
    public PrintStream getOut() {
        return out;
    }

    /**
     * Returns the board storage.
     *
     * @return the DAO
     */
    public BoardDao getDao() {
        return dao;
    }

    /**
     * Returns the board factory.
     *
     * @return the factory
     */
    public BoardFactory getBoardFactory() {
        return boardFactory;
    }

    /**
     * Returns the game rules.
     *
     * @return the rules
     */
    public GameRules getRules() {
        return rules;
    }

    /**
     * Returns the board being edited.
     *
     * @return the editor board
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Replaces the board being edited.
     *
     * @param board the new editor board
     */
    public void setBoard(Board board) {
        this.board = board;
    }

    /**
     * Returns the running game.
     *
     * @return the game, or {@code null} in editor mode
     */
    public Game getGame() {
        return game;
    }

    /**
     * Starts or ends a game.
     *
     * @param game the new game, or {@code null} to go back to editor mode
     */
    public void setGame(Game game) {
        this.game = game;
    }

    /**
     * Returns the strategy used by the machine in new games.
     *
     * @return the strategy
     */
    public MoveStrategy getMachineStrategy() {
        return machineStrategy;
    }

    /**
     * Changes the strategy used by the machine in new games.
     *
     * @param machineStrategy the new strategy
     */
    public void setMachineStrategy(MoveStrategy machineStrategy) {
        this.machineStrategy = machineStrategy;
    }

    /**
     * Tells whether the program should keep reading commands.
     *
     * @return false after "exit"
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * Asks the program to stop after the current command.
     */
    public void stop() {
        running = false;
    }
}
