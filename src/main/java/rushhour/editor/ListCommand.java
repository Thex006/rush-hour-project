package rushhour.editor;

import java.util.List;

import rushhour.database.SavedBoard;
import rushhour.ui.Command;
import rushhour.ui.Session;

/** Command "list": List the boards saved in the database. */
public class ListCommand implements Command {

    /** Returns "list". */
    @Override
    public String getName() {
        return "list";
    }

    /** Returns the usage text. */
    @Override
    public String getUsage() {
        return "list";
    }

    /** Returns the one-line description. */
    @Override
    public String getDescription() {
        return "List the boards saved in the database.";
    }

    /** Prints all saved boards. */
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
