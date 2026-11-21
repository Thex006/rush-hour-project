package rushhour.cli.commands;

import rushhour.cli.BoardPrinter;
import rushhour.game.Game;
import rushhour.model.Direction;
import rushhour.model.Move;
import rushhour.model.PlayerSide;
import rushhour.cli.Command;
import rushhour.cli.Session;

/**
 * Command "move": Your move in a game, e.g. move A right 2. The machine answers at once.
 */
public class MoveCommand implements Command {

    /**
     * Creates the command.
     */
    public MoveCommand() {
    }

    /**
     * Returns "move".
     *
     * @return the command name
     */
    @Override
    public String getName() {
        return "move";
    }

    /**
     * Returns the usage text.
     *
     * @return the usage
     */
    @Override
    public String getUsage() {
        return "move <vehicle> <left|right|up|down> <cells>";
    }

    /**
     * Returns the one-line description.
     *
     * @return the description
     */
    @Override
    public String getDescription() {
        return "Your move in a game, e.g. move A right 2. The machine answers at once.";
    }

    /**
     * Plays the human move, then lets the machine answer.
     *
     * @param args    vehicle id, direction and number of cells
     * @param session the program state
     */
    @Override
    public void execute(String[] args, Session session) {
        Game game = session.requireGame();
        Args.requireCount(args, 3, getUsage());
        Move move = new Move(Args.parseVehicleId(args[0]), Direction.parse(args[1]), Args.parseInt(args[2], "cells"));
        BoardPrinter printer = new BoardPrinter();

        game.playHumanMove(move);
        session.getOut().print(printer.render(game.getBoard()));
        if (finishIfOver(game, session)) {
            return;
        }

        Move reply = game.playMachineMove();
        session.getOut().println("Machine plays: " + reply);
        session.getOut().print(printer.render(game.getBoard()));
        finishIfOver(game, session);
    }

    /**
     * If the game is won, prints the result and goes back to editor mode.
     *
     * @param game    the running game
     * @param session the program state
     * @return true if the game is over
     */
    private boolean finishIfOver(Game game, Session session) {
        if (!game.isOver()) {
            return false;
        }
        session.getOut().println(game.getWinner() == PlayerSide.HUMAN
                ? "You win! Hero A drove out of the board."
                : "The machine wins! Hero B drove out of the board.");
        session.getOut().println("Game over after " + game.getHistory().size() + " moves. Back in the editor.");
        session.setGame(null);
        return true;
    }
}
