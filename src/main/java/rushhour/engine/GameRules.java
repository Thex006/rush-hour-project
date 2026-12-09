package rushhour.engine;

import java.util.ArrayList;
import java.util.List;

import rushhour.model.Board;
import rushhour.model.Cell;
import rushhour.model.Direction;
import rushhour.model.Move;
import rushhour.model.PlayerSide;
import rushhour.model.Vehicle;

/** The sliding rules of two-player Rush Hour. */
public class GameRules {

    /** Checks a move and explains the problem if it is not allowed. */
    public void validate(Board board, Move move, PlayerSide side) {
        Vehicle vehicle = board.getVehicle(move.getVehicleId());
        if (vehicle == null) {
            throw new IllegalMoveException("There is no vehicle " + move.getVehicleId());
        }
        Direction direction = move.getDirection();
        if (direction.getOrientation() != vehicle.getOrientation()) {
            throw new IllegalMoveException("Vehicle " + vehicle.getId() + " is "
                    + vehicle.getOrientation().name().toLowerCase() + " and cannot move " + direction);
        }
        for (int step = 1; step <= move.getSteps(); step++) {
            Cell next = vehicle.cellAhead(direction.getSign(), step);
            if (!board.isInside(next.getRow(), next.getCol())) {
                if (isOwnExit(vehicle, direction, side)) {
                    return; // path to the edge is clear: the hero drives out
                }
                throw new IllegalMoveException("Vehicle " + vehicle.getId() + " would leave the board");
            }
            Vehicle blocker = board.getVehicleAt(next.getRow(), next.getCol());
            if (blocker != null) {
                throw new IllegalMoveException("Vehicle " + vehicle.getId() + " is blocked by "
                        + blocker.getId() + " at " + next);
            }
        }
    }

    /** Tells whether a move is allowed. */
    public boolean isLegal(Board board, Move move, PlayerSide side) {
        try {
            validate(board, move, side);
            return true;
        } catch (IllegalMoveException e) {
            return false;
        }
    }

    /** Tells whether an allowed move drives the player's hero off the board (a win). */
    public boolean isWinningMove(Board board, Move move, PlayerSide side) {
        Vehicle vehicle = board.getVehicle(move.getVehicleId());
        if (vehicle == null || !isOwnExit(vehicle, move.getDirection(), side)) {
            return false;
        }
        Cell last = vehicle.cellAhead(move.getDirection().getSign(), move.getSteps());
        return !board.isInside(last.getRow(), last.getCol());
    }

    /** Lists every allowed move for a player. */
    public List<Move> legalMoves(Board board, PlayerSide side) {
        List<Move> moves = new ArrayList<>();
        for (Vehicle vehicle : board.getVehicles()) {
            for (Direction direction : Direction.values()) {
                // try 1 cell, 2 cells, 3 cells... until the vehicle cannot go further
                int steps = 1;
                Move move = new Move(vehicle.getId(), direction, steps);
                while (isLegal(board, move, side)) {
                    moves.add(move);
                    if (isWinningMove(board, move, side)) {
                        break; // already outside, longer moves give the same result
                    }
                    steps++;
                    move = new Move(vehicle.getId(), direction, steps);
                }
            }
        }
        return moves;
    }

    /** Tells whether the vehicle is this player's hero heading towards this player's exit. */
    private boolean isOwnExit(Vehicle vehicle, Direction direction, PlayerSide side) {
        return vehicle.getId() == side.getHeroId() && direction == side.getExitDirection();
    }
}
