package rushhour.ui;

import rushhour.model.Board;

/** Command "show": Show the board (the game board during a game). */
public class ShowCommand implements Command {

    /** Returns "show". */
    @Override
    public String getName() {
        return "show";
    }

    /** Returns the usage text. */
    @Override
    public String getUsage() {
        return "show";
    }

    /** Returns the one-line description. */
    @Override
    public String getDescription() {
        return "Show the board (the game board during a game).";
    }

    /** Prints the current board. */
    @Override
    public void execute(String[] args, Session session) {
        Board board = session.getBoard();
        if (session.getGame() != null) {
            board = session.getGame().getBoard();
        }
        session.getOut().print(new BoardPrinter().render(board));
    }
}
