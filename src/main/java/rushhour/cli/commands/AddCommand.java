package rushhour.cli.commands;

import rushhour.cli.BoardPrinter;
import rushhour.model.Cell;
import rushhour.model.Orientation;
import rushhour.model.Vehicle;
import rushhour.cli.Command;
import rushhour.cli.Session;

/**
 * Command "add": Add a vehicle; cell is its top-left square, e.g. add C v 3 e1.
 */
public class AddCommand implements Command {

    /**
     * Creates the command.
     */
    public AddCommand() {
    }

    /**
     * Returns "add".
     *
     * @return the command name
     */
    @Override
    public String getName() {
        return "add";
    }

    /**
     * Returns the usage text.
     *
     * @return the usage
     */
    @Override
    public String getUsage() {
        return "add <id> <h|v> <length> <cell>";
    }

    /**
     * Returns the one-line description.
     *
     * @return the description
     */
    @Override
    public String getDescription() {
        return "Add a vehicle; cell is its top-left square, e.g. add C v 3 e1.";
    }

    /**
     * Adds a vehicle to the editor board.
     *
     * @param args    id, orientation, length and top-left cell
     * @param session the program state
     */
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
