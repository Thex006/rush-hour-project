package rushhour.editor;

import rushhour.model.Board;
import rushhour.ui.Args;
import rushhour.ui.BoardPrinter;
import rushhour.ui.Command;
import rushhour.ui.Session;

/** Command "new": Start editing a new empty board. */
public class NewCommand implements Command {

    /** Returns "new". */
    @Override
    public String getName() {
        return "new";
    }

    /** Returns the usage text. */
    @Override
    public String getUsage() {
        return "new <rows> <cols>";
    }

    /** Returns the one-line description. */
    @Override
    public String getDescription() {
        return "Start editing a new empty board.";
    }

    /** Replaces the editor board with an empty one. */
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
