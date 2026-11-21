package rushhour.cli.commands;

import java.util.List;

import rushhour.db.SavedBoard;
import rushhour.cli.Command;
import rushhour.cli.Session;

/**
 * Command "list": List the boards saved in the database.
 */
public class ListCommand implements Command {

    /**
     * Creates the command.
     */
    public ListCommand() {
    }

    /**
     * Returns "list".
     *
     * @return the command name
     */
    @Override
    public String getName() {
        return "list";
    }

    /**
     * Returns the usage text.
     *
     * @return the usage
     */
    @Override
    public String getUsage() {
        return "list";
    }

    /**
     * Returns the one-line description.
     *
     * @return the description
     */
    @Override
    public String getDescription() {
        return "List the boards saved in the database.";
    }

    /**
     * Prints all saved boards.
     *
     * @param args    no arguments
     * @param session the program state
     */
    @Override
    public void execute(String[] args, Session session) {
        List<SavedBoard> boards = session.getDao().findAll();
        if (boards.isEmpty()) {
            session.getOut().println("No saved boards yet. Use: save <name>");
        }
        for (SavedBoard board : boards) {
            session.getOut().println(board);
        }
    }
}
