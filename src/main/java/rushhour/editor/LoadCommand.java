package rushhour.editor;

import java.io.IOException;
import java.nio.file.Path;

import rushhour.loader.LevelFormatException;
import rushhour.ui.BoardPrinter;
import rushhour.ui.Command;
import rushhour.ui.Session;

/** Command "load": Load a level file; without a file, load the default level. */
public class LoadCommand implements Command {

    /** Returns "load". */
    @Override
    public String getName() {
        return "load";
    }

    /** Returns the usage text. */
    @Override
    public String getUsage() {
        return "load [file]";
    }

    /** Returns the one-line description. */
    @Override
    public String getDescription() {
        return "Load a level file; without a file, load the default level.";
    }

    /** Loads a level file into the editor, or the default level. */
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
