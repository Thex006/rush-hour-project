package rushhour.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import rushhour.cli.commands.AddCommand;
import rushhour.cli.commands.AiCommand;
import rushhour.cli.commands.ExitCommand;
import rushhour.cli.commands.ExportCommand;
import rushhour.cli.commands.HelpCommand;
import rushhour.cli.commands.ListCommand;
import rushhour.cli.commands.LoadCommand;
import rushhour.cli.commands.MoveCommand;
import rushhour.cli.commands.MovesCommand;
import rushhour.cli.commands.NewCommand;
import rushhour.cli.commands.OpenCommand;
import rushhour.cli.commands.PlayCommand;
import rushhour.cli.commands.RemoveCommand;
import rushhour.cli.commands.ResignCommand;
import rushhour.cli.commands.SaveCommand;
import rushhour.cli.commands.ShowCommand;
import rushhour.db.DataAccessException;
import rushhour.game.IllegalMoveException;

/**
 * The text command interface: reads a line, finds the matching
 * {@link Command} by its first word, and runs it.
 * <p>
 * Errors from commands (bad arguments, illegal moves, database problems)
 * are caught here and printed, so a mistake never ends the program.
 */
public class ConsoleApp {
    /** Logger for this class. */
    private static final Logger LOG = LoggerFactory.getLogger(ConsoleApp.class);

    /** The shared program state. */
    private final Session session;
    /** All commands, by the word the user types. */
    private final Map<String, Command> commands = new LinkedHashMap<>();

    /**
     * Creates the console and registers all commands.
     *
     * @param session the shared program state
     */
    public ConsoleApp(Session session) {
        this.session = session;
        register(new HelpCommand(Collections.unmodifiableCollection(commands.values())));
        register(new ShowCommand());
        register(new NewCommand());
        register(new AddCommand());
        register(new RemoveCommand());
        register(new LoadCommand());
        register(new ExportCommand());
        register(new SaveCommand());
        register(new ListCommand());
        register(new OpenCommand());
        register(new AiCommand());
        register(new PlayCommand());
        register(new MoveCommand());
        register(new MovesCommand());
        register(new ResignCommand());
        register(new ExitCommand());
    }

    /**
     * Adds a command to the map, using its name as the key.
     *
     * @param command the command to add
     */
    private void register(Command command) {
        commands.put(command.getName(), command);
    }

    /**
     * Returns all registered commands.
     *
     * @return the commands in registration order
     */
    public Collection<Command> getCommands() {
        return Collections.unmodifiableCollection(commands.values());
    }

    /**
     * Reads and runs commands until "exit" or the end of the input.
     *
     * @param in where the commands come from (usually the keyboard)
     * @throws IOException if reading fails
     */
    public void run(BufferedReader in) throws IOException {
        session.getOut().println("Two-player Rush Hour. Type 'help' for the list of commands.");
        session.getOut().print(new BoardPrinter().render(session.getBoard()));
        while (session.isRunning()) {
            session.getOut().print(session.getGame() == null ? "editor> " : "game> ");
            session.getOut().flush();
            String line = in.readLine();
            if (line == null) {
                break; // end of input
            }
            executeLine(line);
        }
        LOG.info("Program finished");
    }

    /**
     * Runs one line of input.
     *
     * @param line the text typed by the user
     */
    public void executeLine(String line) {
        String trimmed = line.trim();
        if (trimmed.isEmpty()) {
            return;
        }
        String[] words = trimmed.split("\\s+");
        Command command = commands.get(words[0].toLowerCase());
        if (command == null) {
            session.getOut().println("Unknown command '" + words[0] + "'. Type 'help'.");
            return;
        }
        String[] args = Arrays.copyOfRange(words, 1, words.length);
        try {
            command.execute(args, session);
        } catch (IllegalArgumentException | IllegalStateException | IllegalMoveException e) {
            session.getOut().println("Error: " + e.getMessage());
        } catch (DataAccessException e) {
            LOG.error("Database error", e);
            session.getOut().println("Database error: " + e.getMessage());
        }
    }
}
