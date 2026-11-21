package rushhour.cli.commands;

import java.util.List;

import rushhour.model.Move;
import rushhour.cli.Command;
import rushhour.cli.Session;

/**
 * Command "moves": List all your legal moves in the current game.
 */
public class MovesCommand implements Command {

    /**
     * Creates the command.
     */
    public MovesCommand() {
    }

    /**
     * Returns "moves".
     *
     * @return the command name
     */
    @Override
    public String getName() {
        return "moves";
    }

    /**
     * Returns the usage text.
     *
     * @return the usage
     */
    @Override
    public String getUsage() {
        return "moves";
    }

    /**
     * Returns the one-line description.
     *
     * @return the description
     */
    @Override
    public String getDescription() {
        return "List all your legal moves in the current game.";
    }

    /**
     * Prints every legal move of the player to move.
     *
     * @param args    no arguments
     * @param session the program state
     */
    @Override
    public void execute(String[] args, Session session) {
        List<Move> moves = session.requireGame().legalMovesForCurrentPlayer();
        session.getOut().println(moves.size() + " legal moves:");
        for (Move move : moves) {
            session.getOut().println("  move " + move);
        }
    }
}
