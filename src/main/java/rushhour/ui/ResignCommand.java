package rushhour.ui;

/** Command "resign": Give up the current game and go back to the editor. */
public class ResignCommand implements Command {

    /** Returns "resign". */
    @Override
    public String getName() {
        return "resign";
    }

    /** Returns the usage text. */
    @Override
    public String getUsage() {
        return "resign";
    }

    /** Returns the one-line description. */
    @Override
    public String getDescription() {
        return "Give up the current game and go back to the editor.";
    }

    /** Ends the current game; the machine wins. */
    @Override
    public void execute(String[] args, Session session) {
        session.requireGame().resign();
        session.setGame(null);
        session.getOut().println("You resigned. Back in the editor.");
    }
}
