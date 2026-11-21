package rushhour.cli.commands;

import rushhour.cli.BoardPrinter;
import rushhour.model.Board;
import rushhour.cli.Command;
import rushhour.cli.Session;

/**
 * Command "new": Start editing a new empty board.
 */
public class NewCommand implements Command {

    /**
     * Creates the command.
     */
    public NewCommand() {
    }

    /**
     * Returns "new".
     *
     * @return the command name
     */
    @Override
    public String getName() {
        return "new";
    }

    /**
     * Returns the usage text.
     *
     * @return the usage
     */
    @Override
    public String getUsage() {
        return "new <rows> <cols>";
    }

    /**
     * Returns the one-line description.
     *
     * @return the description
     */
    @Override
    public String getDescription() {
        return "Start editing a new empty board.";
    }

    /**
     * Replaces the editor board with an empty one.
     *
     * @param args    rows and columns
     * @param session the program state
     */
    @Override
    public void execute(String[] args, Session session) {
        session.requireEditorMode();
        Args.requireCount(args, 2, getUsage());
        int rows = Args.parseInt(args[0], "rows");
        int cols = Args.parseInt(args[1], "cols");
        session.setBoard(new Board(rows, cols));
        session.getOut().print(new BoardPrinter().render(session.getBoard()));
    }
}
