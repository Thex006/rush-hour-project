package rushhour.model;

/**
 * The four directions a vehicle can slide in.
 * Each direction belongs to one orientation and has a sign:
 * +1 means towards higher row/column numbers, -1 towards lower ones.
 */
public enum Direction {
    /** Towards column a (only for horizontal vehicles). */
    LEFT(Orientation.HORIZONTAL, -1),
    /** Towards the last column (only for horizontal vehicles). */
    RIGHT(Orientation.HORIZONTAL, +1),
    /** Towards row 1 (only for vertical vehicles). */
    UP(Orientation.VERTICAL, -1),
    /** Towards the last row (only for vertical vehicles). */
    DOWN(Orientation.VERTICAL, +1);

    /** The vehicle orientation this direction belongs to. */
    private final Orientation orientation;
    /** +1 or -1. */
    private final int sign;

    /**
     * Creates a direction constant.
     *
     * @param orientation the vehicle orientation this direction is valid for
     * @param sign +1 or -1
     */
    Direction(Orientation orientation, int sign) {
        this.orientation = orientation;
        this.sign = sign;
    }

    /**
     * Returns the orientation a vehicle must have to move in this direction.
     *
     * @return the orientation
     */
    public Orientation getOrientation() {
        return orientation;
    }

    /**
     * Returns +1 or -1 (the change of row or column index per step).
     *
     * @return the sign of this direction
     */
    public int getSign() {
        return sign;
    }

    /**
     * Finds the direction with the given orientation and sign.
     *
     * @param orientation the vehicle orientation
     * @param sign +1 or -1
     * @return the matching direction
     */
    public static Direction of(Orientation orientation, int sign) {
        if (orientation == Orientation.HORIZONTAL) {
            return sign > 0 ? RIGHT : LEFT;
        }
        return sign > 0 ? DOWN : UP;
    }

    /**
     * Parses a direction name such as "left" or "l" (case does not matter).
     *
     * @param text the text typed by the user
     * @return the matching direction
     * @throws IllegalArgumentException if the text is not a direction
     */
    public static Direction parse(String text) {
        switch (text.trim().toLowerCase()) {
            case "l": case "left":  return LEFT;
            case "r": case "right": return RIGHT;
            case "u": case "up":    return UP;
            case "d": case "down":  return DOWN;
            default:
                throw new IllegalArgumentException("Unknown direction '" + text + "', use left/right/up/down");
        }
    }

    /**
     * Returns the lower-case name, e.g. "left".
     *
     * @return the direction name for display
     */
    @Override
    public String toString() {
        return name().toLowerCase();
    }
}
