package rushhour.ui;

/** Command "exit": Quit the program. */
public class ExitCommand implements Command {

    /** Returns "exit". */
    @Override
    public String getName() {
        return "exit";
    }

    /** Returns the usage text. */
    @Override
    public String getUsage() {
        return "exit";
    }

    /** Returns the one-line description. */
    @Override
    public String getDescription() {
        return "Quit the program.";
    }

    /** Stops the program. */
    @Override
    public void execute(String[] args, Session session) {
        session.getOut().println("Bye!");
        session.stop();
    }
}
