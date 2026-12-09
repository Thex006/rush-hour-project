package rushhour.model;

import java.util.Objects;

/** One move: slide one vehicle some number of cells in one direction. */
public class Move {
    private final char vehicleId;
    private final Direction direction;
    private final int steps;

    /** Creates a move. */
    public Move(char vehicleId, Direction direction, int steps) {
        if (steps < 1) {
            throw new IllegalArgumentException("A move must be at least 1 cell, got " + steps);
        }
        if (direction == null) {
            throw new IllegalArgumentException("Direction must not be null");
        }
        this.vehicleId = Character.toUpperCase(vehicleId);
        this.direction = direction;
        this.steps = steps;
    }

    /** Returns the id of the vehicle being moved. */
    public char getVehicleId() {
        return vehicleId;
    }

    /** Returns the direction of the slide. */
    public Direction getDirection() {
        return direction;
    }

    /** Returns the number of cells to slide. */
    public int getSteps() {
        return steps;
    }

    /** Returns the signed distance: positive for right/down, negative for left/up. */
    public int getDistance() {
        return steps * direction.getSign();
    }

    /** Returns the move in command form, e.g. "C down 2". */
    @Override
    public String toString() {
        return vehicleId + " " + direction + " " + steps;
    }

    /** Two moves are equal when vehicle, direction and steps are equal. */
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Move)) {
            return false;
        }
        Move other = (Move) o;
        return vehicleId == other.vehicleId && direction == other.direction && steps == other.steps;
    }

    /** Returns a hash code that matches equals. */
    @Override
    public int hashCode() {
        return Objects.hash(vehicleId, direction, steps);
    }
}
