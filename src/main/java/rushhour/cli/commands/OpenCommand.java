package rushhour.cli.commands;

import rushhour.cli.BoardPrinter;
import rushhour.model.Board;
import rushhour.cli.Command;
import rushhour.cli.Session;

/**
 * Command "open": Load a saved board from the database into the editor.
 */
public class OpenCommand implements Command {

    /**
     * Creates the command.
     */
    public OpenCommand() {
    }

    /**
     * Returns "open".
     *
     * @return the command name
     */
    @Override
    public String getName() {
        return "open";
    }

    /**
     * Returns the usage text.
     *
     * @return the usage
     */
    @Override
    public String getUsage() {
        return "open <id>";
    }

    /**
     * Returns the one-line description.
     *
     * @return the description
     */
    @Override
    public String getDescription() {
        return "Load a saved board from the database into the editor.";
    }

    /**
     * Loads a saved board into the editor.
     *
     * @param args    the board id shown by "list"
     * @param session the program state
     */
    @Override
    public void execute(String[] args, Session session) {
        session.requireEditorMode();
        Args.requireCount(args, 1, getUsage());
        int id = Args.parseInt(args[0], "id");
        Board board = session.getDao().findById(id)
                .orElseThrow(() -> new IllegalArgumentException("There is no saved board #" + id));
        session.setBoard(board);
        session.getOut().print(new BoardPrinter().render(board));
    }
}
