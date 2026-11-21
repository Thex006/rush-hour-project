package rushhour.cli.commands;

import java.io.IOException;
import java.nio.file.Path;

import rushhour.cli.Command;
import rushhour.cli.Session;

/**
 * Command "export": Write the editor board to a level file.
 */
public class ExportCommand implements Command {

    /**
     * Creates the command.
     */
    public ExportCommand() {
    }

    /**
     * Returns "export".
     *
     * @return the command name
     */
    @Override
    public String getName() {
        return "export";
    }

    /**
     * Returns the usage text.
     *
     * @return the usage
     */
    @Override
    public String getUsage() {
        return "export <file>";
    }

    /**
     * Returns the one-line description.
     *
     * @return the description
     */
    @Override
    public String getDescription() {
        return "Write the editor board to a level file.";
    }

    /**
     * Writes the editor board to a text level file.
     *
     * @param args    the file path
     * @param session the program state
     */
    @Override
    public void execute(String[] args, Session session) {
        session.requireEditorMode();
        Args.requireCount(args, 1, getUsage());
        try {
            session.getBoardFactory().toFile(session.getBoard(), Path.of(args[0]));
            session.getOut().println("Board written to " + args[0] + ".");
        } catch (IOException e) {
            throw new IllegalArgumentException("Could not write " + args[0] + ": " + e.getMessage());
        }
    }
}
