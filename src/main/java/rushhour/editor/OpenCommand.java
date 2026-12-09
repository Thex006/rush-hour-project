package rushhour.editor;

import rushhour.model.Board;
import rushhour.ui.Args;
import rushhour.ui.BoardPrinter;
import rushhour.ui.Command;
import rushhour.ui.Session;

/** Command "open": Load a saved board from the database into the editor. */
public class OpenCommand implements Command {

    /** Returns "open". */
    @Override
    public String getName() {
        return "open";
    }

    /** Returns the usage text. */
    @Override
    public String getUsage() {
        return "open <id>";
    }

    /** Returns the one-line description. */
    @Override
    public String getDescription() {
        return "Load a saved board from the database into the editor.";
    }

    /** Loads a saved board into the editor. */
    @Override
    public void execute(String[] args, Session session) {
        session.requireEditorMode();
        Args.requireCount(args, 1, getUsage());
        int id = Args.parseInt(args[0], "id");
        Board board = session.getDao().findById(id);
        if (board == null) {
            throw new IllegalArgumentException("There is no saved board #" + id);
        }
        session.setBoard(board);
        session.getOut().print(new BoardPrinter().render(board));
    }
}
