package rushhour.ui;

import rushhour.engine.Game;

/** Command "play": Start a game on the editor board. */
public class PlayCommand implements Command {

    /** Returns "play". */
    @Override
    public String getName() {
        return "play";
    }

    /** Returns the usage text. */
    @Override
    public String getUsage() {
        return "play";
    }

    /** Returns the one-line description. */
    @Override
    public String getDescription() {
        return "Start a game on the editor board. You are A (exit right), the machine is B (exit left).";
    }

    /** Starts a game on a copy of the editor board. */
    @Override
    public void execute(String[] args, Session session) {
        session.requireEditorMode();
        Game game = new Game(session.getBoard(), session.getRules(), session.getMachineStrategy());
        session.setGame(game);
        session.getOut().println("Game started. You are A and must exit right (>). The machine is B and must exit left (<).");
        session.getOut().println("You move first. Example: move C down 2   (type 'moves' to see all legal moves)");
        session.getOut().print(new BoardPrinter().render(game.getBoard()));
    }
}
