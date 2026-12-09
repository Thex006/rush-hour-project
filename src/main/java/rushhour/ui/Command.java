package rushhour.ui;

/** Command pattern: one console command, such as "move" or "save". */
public interface Command {

    /** Returns the word the user types, e.g. "move". */
    String getName();

    /** Returns how to call the command, e.g. "move &lt;vehicle&gt; &lt;direction&gt; &lt;cells&gt;". */
    String getUsage();

    /** Returns a one-line explanation for the help list. */
    String getDescription();

    /** Runs the command. */
    void execute(String[] args, Session session);
}
