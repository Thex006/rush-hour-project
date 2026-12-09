package rushhour.ui;

import java.util.Collection;

/** Command "help": lists all commands with their usage. */
public class HelpCommand implements Command {
    private final Collection<Command> commands;

    /** Creates the command. */
    public HelpCommand(Collection<Command> commands) {
        this.commands = commands;
    }

    /** Returns "help". */
    @Override
    public String getName() {
        return "help";
    }

    /** Returns the usage text. */
    @Override
    public String getUsage() {
        return "help";
    }

    /** Returns the one-line description. */
    @Override
    public String getDescription() {
        return "Show this list.";
    }

    /** Prints every command with its usage and description. */
    @Override
    public void execute(String[] args, Session session) {
        session.getOut().println("Commands:");
        for (Command command : commands) {
            session.getOut().printf("  %-46s %s%n", command.getUsage(), command.getDescription());
        }
    }
}
