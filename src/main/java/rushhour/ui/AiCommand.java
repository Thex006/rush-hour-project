package rushhour.ui;

import rushhour.ai.GreedyMoveStrategy;
import rushhour.ai.RandomMoveStrategy;

/** Command "ai": Choose the machine strategy for the next game (default: random). */
public class AiCommand implements Command {

    /** Returns "ai". */
    @Override
    public String getName() {
        return "ai";
    }

    /** Returns the usage text. */
    @Override
    public String getUsage() {
        return "ai <random|greedy>";
    }

    /** Returns the one-line description. */
    @Override
    public String getDescription() {
        return "Choose the machine strategy for the next game (default: random).";
    }

    /** Sets the machine strategy used by new games. */
    @Override
    public void execute(String[] args, Session session) {
        session.requireEditorMode();
        Args.requireCount(args, 1, getUsage());
        String name = args[0].toLowerCase();
        if (name.equals("random")) {
            session.setMachineStrategy(new RandomMoveStrategy());
        } else if (name.equals("greedy")) {
            session.setMachineStrategy(new GreedyMoveStrategy(session.getRules(), new RandomMoveStrategy()));
        } else {
            throw new IllegalArgumentException("Usage: " + getUsage());
        }
        session.getOut().println("Machine strategy: " + session.getMachineStrategy().getName());
    }
}
