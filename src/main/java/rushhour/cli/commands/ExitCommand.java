package rushhour.cli.commands;

import rushhour.cli.Command;
import rushhour.cli.Session;

/**
 * Command "exit": Quit the program.
 */
public class ExitCommand implements Command {

    /**
     * Creates the command.
     */
    public ExitCommand() {
    }

    /**
     * Returns "exit".
     *
     * @return the command name
     */
    @Override
    public String getName() {
        return "exit";
    }

    /**
     * Returns the usage text.
     *
     * @return the usage
     */
    @Override
    public String getUsage() {
        return "exit";
    }

    /**
     * Returns the one-line description.
     *
     * @return the description
     */
    @Override
    public String getDescription() {
        return "Quit the program.";
    }

    /**
     * Stops the program.
     *
     * @param args    no arguments
     * @param session the program state
     */
    @Override
    public void execute(String[] args, Session session) {
        session.getOut().println("Bye!");
        session.stop();
    }
}
