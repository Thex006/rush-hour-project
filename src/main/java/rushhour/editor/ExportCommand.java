package rushhour.editor;

import java.io.IOException;
import java.nio.file.Path;

import rushhour.ui.Args;
import rushhour.ui.Command;
import rushhour.ui.Session;

/** Command "export": Write the editor board to a level file. */
public class ExportCommand implements Command {

    /** Returns "export". */
    @Override
    public String getName() {
        return "export";
    }

    /** Returns the usage text. */
    @Override
    public String getUsage() {
        return "export <file>";
    }

    /** Returns the one-line description. */
    @Override
    public String getDescription() {
        return "Write the editor board to a level file.";
    }

    /** Writes the editor board to a text level file. */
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
