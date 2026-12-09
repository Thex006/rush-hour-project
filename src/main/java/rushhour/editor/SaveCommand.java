package rushhour.editor;

import rushhour.ui.Command;
import rushhour.ui.Session;

/** Command "save": Save the editor board in the database. */
public class SaveCommand implements Command {

    /** Returns "save". */
    @Override
    public String getName() {
        return "save";
    }

    /** Returns the usage text. */
    @Override
    public String getUsage() {
        return "save <name>";
    }

    /** Returns the one-line description. */
    @Override
    public String getDescription() {
        return "Save the editor board in the database.";
    }

    /** Saves the editor board in the database under a name. */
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
