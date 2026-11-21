package rushhour.cli.commands;

import java.util.Collection;

import rushhour.cli.Command;
import rushhour.cli.Session;

/**
 * Command "help": lists all commands with their usage.
 */
public class HelpCommand implements Command {
    /** All registered commands. */
    private final Collection<Command> commands;

    /**
     * Creates the command.
     *
     * @param commands a live view of all registered commands
     */
    public HelpCommand(Collection<Command> commands) {
        this.commands = commands;
    }

    /**
     * Returns "help".
     *
     * @return the command name
     */
    @Override
    public String getName() {
        return "help";
    }

    /**
     * Returns the usage text.
     *
     * @return the usage
     */
    @Override
    public String getUsage() {
        return "help";
    }

    /**
     * Returns the one-line description.
     *
     * @return the description
     */
    @Override
    public String getDescription() {
        return "Show this list.";
    }

    /**
     * Prints every command with its usage and description.
     *
     * @param args    no arguments
     * @param session the program state
     */
    @Override
    public void execute(String[] args, Session session) {
        session.getOut().println("Commands:");
        for (Command command : commands) {
            session.getOut().printf("  %-46s %s%n", command.getUsage(), command.getDescription());
        }
    }
}
