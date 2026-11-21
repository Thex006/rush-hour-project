package rushhour.cli.commands;

import rushhour.cli.Command;
import rushhour.cli.Session;

/**
 * Command "resign": Give up the current game and go back to the editor.
 */
public class ResignCommand implements Command {

    /**
     * Creates the command.
     */
    public ResignCommand() {
    }

    /**
     * Returns "resign".
     *
     * @return the command name
     */
    @Override
    public String getName() {
        return "resign";
    }

    /**
     * Returns the usage text.
     *
     * @return the usage
     */
    @Override
    public String getUsage() {
        return "resign";
    }

    /**
     * Returns the one-line description.
     *
     * @return the description
     */
    @Override
    public String getDescription() {
        return "Give up the current game and go back to the editor.";
    }

    /**
     * Ends the current game; the machine wins.
     *
     * @param args    no arguments
     * @param session the program state
     */
    @Override
    public void execute(String[] args, Session session) {
        session.requireGame().resign();
        session.setGame(null);
        session.getOut().println("You resigned. Back in the editor.");
    }
}
