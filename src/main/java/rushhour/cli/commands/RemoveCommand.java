package rushhour.cli.commands;

import rushhour.cli.BoardPrinter;
import rushhour.cli.Command;
import rushhour.cli.Session;

/**
 * Command "remove": Remove a vehicle from the board.
 */
public class RemoveCommand implements Command {

    /**
     * Creates the command.
     */
    public RemoveCommand() {
    }

    /**
     * Returns "remove".
     *
     * @return the command name
     */
    @Override
    public String getName() {
        return "remove";
    }

    /**
     * Returns the usage text.
     *
     * @return the usage
     */
    @Override
    public String getUsage() {
        return "remove <id>";
    }

    /**
     * Returns the one-line description.
     *
     * @return the description
     */
    @Override
    public String getDescription() {
        return "Remove a vehicle from the board.";
    }

    /**
     * Removes a vehicle from the editor board.
     *
     * @param args    the vehicle id
     * @param session the program state
     */
    @Override
    public void execute(String[] args, Session session) {
        session.requireEditorMode();
        Args.requireCount(args, 1, getUsage());
        session.getBoard().removeVehicle(Args.parseVehicleId(args[0]));
        session.getOut().print(new BoardPrinter().render(session.getBoard()));
    }
}
