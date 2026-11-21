package rushhour.game;

import java.util.ArrayList;
import java.util.List;

import rushhour.model.Board;
import rushhour.model.Cell;
import rushhour.model.Direction;
import rushhour.model.Move;
import rushhour.model.PlayerSide;
import rushhour.model.Vehicle;

/**
 * The sliding rules of two-player Rush Hour.
 * <ul>
 *   <li>A player may move any vehicle (own hero, opponent's hero or an obstacle).</li>
 *   <li>A vehicle slides only along its own axis, by one or more cells.</li>
 *   <li>Every cell it passes through must be empty: no jumping, no overlapping.</li>
 *   <li>A vehicle may not leave the board, with one exception: a player may drive
 *       <b>their own</b> hero car out through <b>their own</b> exit. That is the winning move.</li>
 * </ul>
 * This class has no state, it only answers questions about a board.
 */
public class GameRules {

    /**
     * Creates the object (it has no settings).
     */
    public GameRules() {
    }

    /**
     * Checks a move and explains the problem if it is not allowed.
     *
     * @param board the current board
     * @param move  the move to check
     * @param side  the player who wants to make the move
     * @throws IllegalMoveException if the move is not allowed
     */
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

    /**
     * Tells whether a move is allowed.
     *
     * @param board the current board
     * @param move  the move to check
     * @param side  the player who wants to make the move
     * @return true if allowed
     */
    public boolean isLegal(Board board, Move move, PlayerSide side) {
        try {
            validate(board, move, side);
            return true;
        } catch (IllegalMoveException e) {
            return false;
        }
    }

    /**
     * Tells whether an allowed move drives the player's hero off the board (a win).
     *
     * @param board the current board
     * @param move  a move that has already been validated
     * @param side  the player making the move
     * @return true if this move wins the game
     */
    public boolean isWinningMove(Board board, Move move, PlayerSide side) {
        Vehicle vehicle = board.getVehicle(move.getVehicleId());
        if (vehicle == null || !isOwnExit(vehicle, move.getDirection(), side)) {
            return false;
        }
        Cell last = vehicle.cellAhead(move.getDirection().getSign(), move.getSteps());
        return !board.isInside(last.getRow(), last.getCol());
    }

    /**
     * Lists every allowed move for a player. Each move leads to a different
     * board, so this is also the list of all boards reachable in one turn.
     * <p>
     * For a hero that can reach its exit, only one exit move is listed
     * (the shortest one), because every longer exit gives the same result.
     *
     * @param board the current board
     * @param side  the player to move
     * @return all allowed moves (may be empty)
     */
    public List<Move> legalMoves(Board board, PlayerSide side) {
        List<Move> moves = new ArrayList<>();
        for (Vehicle vehicle : board.getVehicles()) {
            for (int sign : new int[] {-1, +1}) {
                Direction direction = Direction.of(vehicle.getOrientation(), sign);
                int step = 1;
                while (true) {
                    Cell next = vehicle.cellAhead(sign, step);
                    if (!board.isInside(next.getRow(), next.getCol())) {
                        if (isOwnExit(vehicle, direction, side)) {
                            moves.add(new Move(vehicle.getId(), direction, step));
                        }
                        break;
                    }
                    if (!board.isEmpty(next.getRow(), next.getCol())) {
                        break;
                    }
                    moves.add(new Move(vehicle.getId(), direction, step));
                    step++;
                }
            }
        }
        return moves;
    }

    /**
     * Tells whether the vehicle is this player's hero heading towards this player's exit.
     *
     * @param vehicle   the vehicle being moved
     * @param direction the direction of the move
     * @param side      the player making the move
     * @return true if the vehicle may leave the board in that direction
     */
    private boolean isOwnExit(Vehicle vehicle, Direction direction, PlayerSide side) {
        return vehicle.getId() == side.getHeroId() && direction == side.getExitDirection();
    }
}
