package rushhour.ui;

import java.io.PrintStream;

import rushhour.ai.MoveStrategy;
import rushhour.database.BoardDao;
import rushhour.engine.Game;
import rushhour.engine.GameRules;
import rushhour.loader.BoardFactory;
import rushhour.model.Board;

/** The state shared by all commands while the program runs: the board being edited, the running game (if any), and the services commands need. */
public class Session {
    private final PrintStream out;
    private final BoardDao dao;
    private final BoardFactory boardFactory;
    private final GameRules rules;
    private Board board;
    private Game game;
    private MoveStrategy machineStrategy;
    private boolean running = true;

    /** Creates the session. */
    public Session(PrintStream out, BoardDao dao, BoardFactory boardFactory, GameRules rules,
                   MoveStrategy machineStrategy, Board board) {
        this.out = out;
        this.dao = dao;
        this.boardFactory = boardFactory;
        this.rules = rules;
        this.machineStrategy = machineStrategy;
        this.board = board;
    }

    /** Throws if a game is running. */
    public void requireEditorMode() {
        if (game != null) {
            throw new IllegalStateException("Not possible during a game (type 'resign' to stop the game)");
        }
    }

    /** Returns the running game or throws if there is none. */
    public Game requireGame() {
        if (game == null) {
            throw new IllegalStateException("No game is running (type 'play' to start one)");
        }
        return game;
    }

    /** Returns the output stream. */
    public PrintStream getOut() {
        return out;
    }

    /** Returns the board storage. */
    public BoardDao getDao() {
        return dao;
    }

    /** Returns the board factory. */
    public BoardFactory getBoardFactory() {
        return boardFactory;
    }

    /** Returns the game rules. */
    public GameRules getRules() {
        return rules;
    }

    /** Returns the board being edited. */
    public Board getBoard() {
        return board;
    }

    /** Replaces the board being edited. */
    public void setBoard(Board board) {
        this.board = board;
    }

    /** Returns the running game. */
    public Game getGame() {
        return game;
    }

    /** Starts or ends a game. */
    public void setGame(Game game) {
        this.game = game;
    }

    /** Returns the strategy used by the machine in new games. */
    public MoveStrategy getMachineStrategy() {
        return machineStrategy;
    }

    /** Changes the strategy used by the machine in new games. */
    public void setMachineStrategy(MoveStrategy machineStrategy) {
        this.machineStrategy = machineStrategy;
    }

    /** Tells whether the program should keep reading commands. */
    public boolean isRunning() {
        return running;
    }

    /** Asks the program to stop after the current command. */
    public void stop() {
        running = false;
    }
}
