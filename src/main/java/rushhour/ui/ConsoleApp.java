package rushhour.ui;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import rushhour.database.DataAccessException;
import rushhour.editor.AddCommand;
import rushhour.editor.ExportCommand;
import rushhour.editor.ListCommand;
import rushhour.editor.LoadCommand;
import rushhour.editor.NewCommand;
import rushhour.editor.OpenCommand;
import rushhour.editor.RemoveCommand;
import rushhour.editor.SaveCommand;
import rushhour.engine.IllegalMoveException;

/** The text command interface: reads a line, finds the matching Command by its first word, and runs it. */
public class ConsoleApp {
    private static final Logger LOG = LoggerFactory.getLogger(ConsoleApp.class);

    private final Session session;
    private final Map<String, Command> commands = new LinkedHashMap<>();

    /** Creates the console and registers all commands. */
    public ConsoleApp(Session session) {
        this.session = session;
        register(new HelpCommand(commands.values()));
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

    /** Adds a command to the map, using its name as the key. */
    private void register(Command command) {
        commands.put(command.getName(), command);
    }

    /** Returns all registered commands. */
    public Collection<Command> getCommands() {
        return commands.values();
    }

    /** Reads and runs commands until "exit" or the end of the input. */
    public void run(BufferedReader in) throws IOException {
        session.getOut().println("Two-player Rush Hour. Type 'help' for the list of commands.");
        session.getOut().print(new BoardPrinter().render(session.getBoard()));
        while (session.isRunning()) {
            if (session.getGame() == null) {
                session.getOut().print("editor> ");
            } else {
                session.getOut().print("game> ");
            }
            session.getOut().flush();
            String line = in.readLine();
            if (line == null) {
                break; // end of input
            }
            executeLine(line);
        }
        LOG.info("Program finished");
    }

    /** Runs one line of input. */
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
