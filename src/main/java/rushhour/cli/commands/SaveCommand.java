package rushhour.cli.commands;

import rushhour.cli.Command;
import rushhour.cli.Session;

/**
 * Command "save": Save the editor board in the database.
 */
public class SaveCommand implements Command {

    /**
     * Creates the command.
     */
    public SaveCommand() {
    }

    /**
     * Returns "save".
     *
     * @return the command name
     */
    @Override
    public String getName() {
        return "save";
    }

    /**
     * Returns the usage text.
     *
     * @return the usage
     */
    @Override
    public String getUsage() {
        return "save <name>";
    }

    /**
     * Returns the one-line description.
     *
     * @return the description
     */
    @Override
    public String getDescription() {
        return "Save the editor board in the database.";
    }

    /**
     * Saves the editor board in the database under a name.
     *
     * @param args    the name (may contain spaces)
     * @param session the program state
     */
    @Override
    public void execute(String[] args, Session session) {
        session.requireEditorMode();
        if (args.length == 0) {
            throw new IllegalArgumentException("Usage: " + getUsage());
        }
        String name = String.join(" ", args);
        int id = session.getDao().save(name, session.getBoard());
        session.getOut().println("Saved as board #" + id + " (\"" + name + "\").");
    }
}
