package rushhour.model;

import java.util.ArrayList;
import java.util.List;

/**
 * A vehicle on the board: a straight block of {@code length} cells with a
 * fixed orientation.
 * <p>
 * The position is the top-left cell of the vehicle ({@code row}, {@code col}).
 * A horizontal vehicle covers {@code (row, col) .. (row, col + length - 1)},
 * a vertical one covers {@code (row, col) .. (row + length - 1, col)}.
 * <p>
 * Vehicles are immutable: moving a vehicle creates a new {@code Vehicle}
 * object (see {@link #movedBy(int)}). That makes copying a board safe.
 */
public final class Vehicle {
    /** Id of the human player's hero car. */
    public static final char HERO_A = 'A';
    /** Id of the machine player's hero car. */
    public static final char HERO_B = 'B';

    /** Single-character name, upper case. */
    private final char id;
    /** Fixed axis of the vehicle. */
    private final Orientation orientation;
    /** Number of cells covered. */
    private final int length;
    /** Row of the top-left cell. */
    private final int row;
    /** Column of the top-left cell. */
    private final int col;

    /**
     * Creates a vehicle.
     *
     * @param id          a single letter or digit that names the vehicle
     * @param orientation horizontal or vertical (never changes)
     * @param length      number of cells, at least 2
     * @param row         0-based row of the top-left cell
     * @param col         0-based column of the top-left cell
     * @throws IllegalArgumentException if the id or length is invalid
     */
    public Vehicle(char id, Orientation orientation, int length, int row, int col) {
        if (!Character.isLetterOrDigit(id)) {
            throw new IllegalArgumentException("Vehicle id must be a letter or digit, got '" + id + "'");
        }
        if (orientation == null) {
            throw new IllegalArgumentException("Orientation must not be null");
        }
        if (length < 2) {
            throw new IllegalArgumentException("Vehicle length must be at least 2, got " + length);
        }
        this.id = Character.toUpperCase(id);
        this.orientation = orientation;
        this.length = length;
        this.row = row;
        this.col = col;
    }

    /**
     * Returns the vehicle id (always upper case).
     *
     * @return the id
     */
    public char getId() {
        return id;
    }

    /**
     * Returns the fixed orientation.
     *
     * @return the orientation
     */
    public Orientation getOrientation() {
        return orientation;
    }

    /**
     * Returns the number of cells the vehicle covers.
     *
     * @return the length
     */
    public int getLength() {
        return length;
    }

    /**
     * Returns the row of the top-left cell.
     *
     * @return 0-based row
     */
    public int getRow() {
        return row;
    }

    /**
     * Returns the column of the top-left cell.
     *
     * @return 0-based column
     */
    public int getCol() {
        return col;
    }

    /**
     * Tells whether this vehicle is one of the two hero cars (A or B).
     *
     * @return true for A and B
     */
    public boolean isHero() {
        return id == HERO_A || id == HERO_B;
    }

    /**
     * Lists every cell this vehicle covers, from top-left to bottom-right.
     *
     * @return the covered cells
     */
    public List<Cell> getCells() {
        List<Cell> cells = new ArrayList<>();
        for (int i = 0; i < length; i++) {
            if (orientation == Orientation.HORIZONTAL) {
                cells.add(new Cell(row, col + i));
            } else {
                cells.add(new Cell(row + i, col));
            }
        }
        return cells;
    }

    /**
     * Tells whether this vehicle covers the given cell.
     *
     * @param r 0-based row
     * @param c 0-based column
     * @return true if the cell is part of this vehicle
     */
    public boolean occupies(int r, int c) {
        if (orientation == Orientation.HORIZONTAL) {
            return r == row && c >= col && c < col + length;
        }
        return c == col && r >= row && r < row + length;
    }

    /**
     * Returns the cell the vehicle would have to enter on its
     * {@code step}-th step in the given direction.
     * <p>
     * Example: a horizontal car at a1-b1 moving right: step 1 enters c1,
     * step 2 enters d1. Moving left from c1-d1: step 1 enters b1.
     *
     * @param sign +1 (right/down) or -1 (left/up)
     * @param step how many steps from the current position (1 = the next cell)
     * @return the cell in front of the vehicle after {@code step - 1} steps
     */
    public Cell cellAhead(int sign, int step) {
        int offset = sign > 0 ? length - 1 + step : -step;
        if (orientation == Orientation.HORIZONTAL) {
            return new Cell(row, col + offset);
        }
        return new Cell(row + offset, col);
    }

    /**
     * Returns a copy of this vehicle moved along its axis.
     *
     * @param distance number of cells; positive = right/down, negative = left/up
     * @return a new vehicle at the new position (this one is unchanged)
     */
    public Vehicle movedBy(int distance) {
        if (orientation == Orientation.HORIZONTAL) {
            return new Vehicle(id, orientation, length, row, col + distance);
        }
        return new Vehicle(id, orientation, length, row + distance, col);
    }

    /**
     * Returns a short description such as "C vertical length 3 at e1".
     *
     * @return the description
     */
    @Override
    public String toString() {
        return id + " " + orientation.name().toLowerCase() + " length " + length + " at " + new Cell(row, col);
    }
}
