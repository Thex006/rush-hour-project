package rushhour.cli;

/**
 * <b>Command pattern:</b> one console command, such as "move" or "save".
 * <p>
 * Each command is its own small class. {@link ConsoleApp} keeps them in a
 * map by name and does not need a big if/else or switch: to add a new
 * command you write a new class and register it.
 */
public interface Command {

    /**
     * Returns the word the user types, e.g. "move".
     *
     * @return the command name
     */
    String getName();

    /**
     * Returns how to call the command, e.g. "move &lt;vehicle&gt; &lt;direction&gt; &lt;cells&gt;".
     *
     * @return the usage text
     */
    String getUsage();

    /**
     * Returns a one-line explanation for the help list.
     *
     * @return the description
     */
    String getDescription();

    /**
     * Runs the command.
     *
     * @param args    the words typed after the command name
     * @param session the shared program state (board, game, database, output)
     * @throws IllegalArgumentException if the arguments are wrong
     * @throws IllegalStateException    if the command is not allowed right now
     */
    void execute(String[] args, Session session);
}
