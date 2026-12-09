package rushhour.ui;

import rushhour.engine.Game;
import rushhour.model.Direction;
import rushhour.model.Move;
import rushhour.model.PlayerSide;

/** Command "move": Your move in a game, e.g. move A right 2. */
public class MoveCommand implements Command {

    /** Returns "move". */
    @Override
    public String getName() {
        return "move";
    }

    /** Returns the usage text. */
    @Override
    public String getUsage() {
        return "move <vehicle> <left|right|up|down> <cells>";
    }

    /** Returns the one-line description. */
    @Override
    public String getDescription() {
        return "Your move in a game, e.g. move A right 2. The machine answers at once.";
    }

    /** Plays the human move, then lets the machine answer. */
    @Override
    public void execute(String[] args, Session session) {
        Game game = session.requireGame();
        Args.requireCount(args, 3, getUsage());
        char id = Args.parseVehicleId(args[0]);
        Direction direction = Direction.parse(args[1]);
        int cells = Args.parseInt(args[2], "cells");
        Move move = new Move(id, direction, cells);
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

    /** If the game is won, prints the result and goes back to editor mode. */
    private boolean finishIfOver(Game game, Session session) {
        if (!game.isOver()) {
            return false;
        }
        if (game.getWinner() == PlayerSide.HUMAN) {
            session.getOut().println("You win! Hero A drove out of the board.");
        } else {
            session.getOut().println("The machine wins! Hero B drove out of the board.");
        }
        session.getOut().println("Game over after " + game.getHistory().size() + " moves. Back in the editor.");
        session.setGame(null);
        return true;
    }
}
