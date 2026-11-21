package rushhour.model;

/**
 * One move: slide one vehicle some number of cells in one direction.
 * <p>
 * A move is only a description; whether it is allowed is decided by
 * {@link rushhour.game.GameRules}. Immutable value object.
 */
public final class Move {
    /** The vehicle to slide. */
    private final char vehicleId;
    /** The direction of the slide. */
    private final Direction direction;
    /** Number of cells, at least 1. */
    private final int steps;

    /**
     * Creates a move.
     *
     * @param vehicleId the vehicle to slide
     * @param direction the direction to slide in
     * @param steps     number of cells, at least 1
     * @throws IllegalArgumentException if steps is less than 1
     */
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

    /**
     * Returns the id of the vehicle being moved.
     *
     * @return the vehicle id
     */
    public char getVehicleId() {
        return vehicleId;
    }

    /**
     * Returns the direction of the slide.
     *
     * @return the direction
     */
    public Direction getDirection() {
        return direction;
    }

    /**
     * Returns the number of cells to slide.
     *
     * @return the steps (always positive)
     */
    public int getSteps() {
        return steps;
    }

    /**
     * Returns the signed distance: positive for right/down, negative for left/up.
     *
     * @return steps multiplied by the direction sign
     */
    public int getDistance() {
        return steps * direction.getSign();
    }

    /**
     * Returns the move in command form, e.g. "C down 2".
     *
     * @return the description
     */
    @Override
    public String toString() {
        return vehicleId + " " + direction + " " + steps;
    }

    /**
     * Two moves are equal when vehicle, direction and steps are equal.
     *
     * @param o the other object
     * @return true if equal
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Move)) {
            return false;
        }
        Move other = (Move) o;
        return vehicleId == other.vehicleId && direction == other.direction && steps == other.steps;
    }

    /**
     * Returns a hash code consistent with {@link #equals(Object)}.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return java.util.Objects.hash(vehicleId, direction, steps);
    }
}
