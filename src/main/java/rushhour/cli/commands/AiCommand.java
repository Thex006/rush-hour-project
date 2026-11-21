package rushhour.cli.commands;

import rushhour.player.GreedyMoveStrategy;
import rushhour.player.MoveStrategy;
import rushhour.player.RandomMoveStrategy;
import rushhour.cli.Command;
import rushhour.cli.Session;

/**
 * Command "ai": Choose the machine strategy for the next game (default: random).
 */
public class AiCommand implements Command {

    /**
     * Creates the command.
     */
    public AiCommand() {
    }

    /**
     * Returns "ai".
     *
     * @return the command name
     */
    @Override
    public String getName() {
        return "ai";
    }

    /**
     * Returns the usage text.
     *
     * @return the usage
     */
    @Override
    public String getUsage() {
        return "ai <random|greedy>";
    }

    /**
     * Returns the one-line description.
     *
     * @return the description
     */
    @Override
    public String getDescription() {
        return "Choose the machine strategy for the next game (default: random).";
    }

    /**
     * Sets the machine strategy used by new games.
     *
     * @param args    "random" or "greedy"
     * @param session the program state
     */
    @Override
    public void execute(String[] args, Session session) {
        session.requireEditorMode();
        Args.requireCount(args, 1, getUsage());
        MoveStrategy random = new RandomMoveStrategy();
        switch (args[0].toLowerCase()) {
            case "random":
                session.setMachineStrategy(random);
                break;
            case "greedy":
                session.setMachineStrategy(new GreedyMoveStrategy(session.getRules(), random));
                break;
            default:
                throw new IllegalArgumentException("Usage: " + getUsage());
        }
        session.getOut().println("Machine strategy: " + session.getMachineStrategy().getName());
    }
}
