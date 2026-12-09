package rushhour.editor;

import rushhour.model.Cell;
import rushhour.model.Orientation;
import rushhour.model.Vehicle;
import rushhour.ui.Args;
import rushhour.ui.BoardPrinter;
import rushhour.ui.Command;
import rushhour.ui.Session;

/** Command "add": Add a vehicle; cell is its top-left square, e.g. add C v 3 e1. */
public class AddCommand implements Command {

    /** Returns "add". */
    @Override
    public String getName() {
        return "add";
    }

    /** Returns the usage text. */
    @Override
    public String getUsage() {
        return "add <id> <h|v> <length> <cell>";
    }

    /** Returns the one-line description. */
    @Override
    public String getDescription() {
        return "Add a vehicle; cell is its top-left square, e.g. add C v 3 e1.";
    }

    /** Adds a vehicle to the editor board. */
    @Override
    public void execute(String[] args, Session session) {
        session.requireEditorMode();
        Args.requireCount(args, 4, getUsage());
        char id = Args.parseVehicleId(args[0]);
        Orientation orientation = Orientation.parse(args[1]);
        int length = Args.parseInt(args[2], "length");
        Cell cell = Cell.parse(args[3]);
        session.getBoard().addVehicle(new Vehicle(id, orientation, length, cell.getRow(), cell.getCol()));
        session.getOut().print(new BoardPrinter().render(session.getBoard()));
    }
}
