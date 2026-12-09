package rushhour.model;

/** The four directions a vehicle can slide in. */
public enum Direction {
    LEFT(Orientation.HORIZONTAL, -1),
    RIGHT(Orientation.HORIZONTAL, +1),
    UP(Orientation.VERTICAL, -1),
    DOWN(Orientation.VERTICAL, +1);

    private final Orientation orientation;
    private final int sign;

    /** Creates a direction constant. */
    Direction(Orientation orientation, int sign) {
        this.orientation = orientation;
        this.sign = sign;
    }

    /** Returns the orientation a vehicle must have to move in this direction. */
    public Orientation getOrientation() {
        return orientation;
    }

    /** Returns +1 or -1 (the change of row or column index per step). */
    public int getSign() {
        return sign;
    }

    /** Parses a direction name such as "left" or "l" (case does not matter). */
    public static Direction parse(String text) {
        String t = text.trim().toLowerCase();
        if (t.equals("l") || t.equals("left")) {
            return LEFT;
        }
        if (t.equals("r") || t.equals("right")) {
            return RIGHT;
        }
        if (t.equals("u") || t.equals("up")) {
            return UP;
        }
        if (t.equals("d") || t.equals("down")) {
            return DOWN;
        }
        throw new IllegalArgumentException("Unknown direction '" + text + "', use left/right/up/down");
    }

    /** Returns the lower-case name, e.g. "left". */
    @Override
    public String toString() {
        return name().toLowerCase();
    }
}
