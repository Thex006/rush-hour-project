package rushhour.cli.commands;

import rushhour.cli.BoardPrinter;
import rushhour.model.Board;
import rushhour.cli.Command;
import rushhour.cli.Session;

/**
 * Command "show": Show the board (the game board during a game).
 */
public class ShowCommand implements Command {

    /**
     * Creates the command.
     */
    public ShowCommand() {
    }

    /**
     * Returns "show".
     *
     * @return the command name
     */
    @Override
    public String getName() {
        return "show";
    }

    /**
     * Returns the usage text.
     *
     * @return the usage
     */
    @Override
    public String getUsage() {
        return "show";
    }

    /**
     * Returns the one-line description.
     *
     * @return the description
     */
    @Override
    public String getDescription() {
        return "Show the board (the game board during a game).";
    }

    /**
     * Prints the current board.
     *
     * @param args    no arguments
     * @param session the program state
     */
    @Override
    public void execute(String[] args, Session session) {
        Board board = session.getGame() != null ? session.getGame().getBoard() : session.getBoard();
        session.getOut().print(new BoardPrinter().render(board));
    }
}
