package rushhour.cli.commands;

import java.io.IOException;
import java.nio.file.Path;

import rushhour.cli.BoardPrinter;
import rushhour.io.LevelFormatException;
import rushhour.cli.Command;
import rushhour.cli.Session;

/**
 * Command "load": Load a level file; without a file, load the default level.
 */
public class LoadCommand implements Command {

    /**
     * Creates the command.
     */
    public LoadCommand() {
    }

    /**
     * Returns "load".
     *
     * @return the command name
     */
    @Override
    public String getName() {
        return "load";
    }

    /**
     * Returns the usage text.
     *
     * @return the usage
     */
    @Override
    public String getUsage() {
        return "load [file]";
    }

    /**
     * Returns the one-line description.
     *
     * @return the description
     */
    @Override
    public String getDescription() {
        return "Load a level file; without a file, load the default level.";
    }

    /**
     * Loads a level file into the editor, or the default level.
     * If the file is missing or invalid, the default level is used (and a warning is printed).
     *
     * @param args    optional file path
     * @param session the program state
     */
    @Override
    public void execute(String[] args, Session session) {
        session.requireEditorMode();
        if (args.length > 1) {
            throw new IllegalArgumentException("Usage: " + getUsage());
        }
        if (args.length == 0) {
            session.setBoard(session.getBoardFactory().createDefault());
            session.getOut().println("Default level loaded.");
        } else {
            try {
                session.setBoard(session.getBoardFactory().fromFile(Path.of(args[0])));
                session.getOut().println("Level loaded from " + args[0] + ".");
            } catch (IOException | LevelFormatException e) {
                session.setBoard(session.getBoardFactory().createDefault());
                session.getOut().println("Could not load " + args[0] + " (" + e.getMessage() + "), default level loaded.");
            }
        }
        session.getOut().print(new BoardPrinter().render(session.getBoard()));
    }
}
