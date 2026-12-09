package rushhour.editor;

import rushhour.ui.Args;
import rushhour.ui.BoardPrinter;
import rushhour.ui.Command;
import rushhour.ui.Session;

/** Command "remove": Remove a vehicle from the board. */
public class RemoveCommand implements Command {

    /** Returns "remove". */
    @Override
    public String getName() {
        return "remove";
    }

    /** Returns the usage text. */
    @Override
    public String getUsage() {
        return "remove <id>";
    }

    /** Returns the one-line description. */
    @Override
    public String getDescription() {
        return "Remove a vehicle from the board.";
    }

    /** Removes a vehicle from the editor board. */
    @Override
    public void execute(String[] args, Session session) {
        session.requireEditorMode();
        Args.requireCount(args, 1, getUsage());
        session.getBoard().removeVehicle(Args.parseVehicleId(args[0]));
        session.getOut().print(new BoardPrinter().render(session.getBoard()));
    }
}
