package rushhour.model;

import java.util.ArrayList;
import java.util.List;

/** A vehicle on the board: a straight block of length cells with a fixed orientation. */
public class Vehicle {
    public static final char HERO_A = 'A';
    public static final char HERO_B = 'B';

    private final char id;
    private final Orientation orientation;
    private final int length;
    private final int row;
    private final int col;

    /** Creates a vehicle. */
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

    /** Returns the vehicle id (always upper case). */
    public char getId() {
        return id;
    }

    /** Returns the fixed orientation. */
    public Orientation getOrientation() {
        return orientation;
    }

    /** Returns the number of cells the vehicle covers. */
    public int getLength() {
        return length;
    }

    /** Returns the row of the top-left cell. */
    public int getRow() {
        return row;
    }

    /** Returns the column of the top-left cell. */
    public int getCol() {
        return col;
    }

    /** Tells whether this vehicle is one of the two hero cars (A or B). */
    public boolean isHero() {
        return id == HERO_A || id == HERO_B;
    }

    /** Lists every cell this vehicle covers, from top-left to bottom-right. */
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

    /** Tells whether this vehicle covers the given cell. */
    public boolean occupies(int r, int c) {
        if (orientation == Orientation.HORIZONTAL) {
            return r == row && c >= col && c < col + length;
        }
        return c == col && r >= row && r < row + length;
    }

    /** Returns the cell the vehicle would have to enter on its step-th step in the given direction. */
    public Cell cellAhead(int sign, int step) {
        int offset;
        if (sign > 0) {
            offset = length - 1 + step; // in front of the last cell
        } else {
            offset = -step; // in front of the first cell
        }
        if (orientation == Orientation.HORIZONTAL) {
            return new Cell(row, col + offset);
        }
        return new Cell(row + offset, col);
    }

    /** Returns a copy of this vehicle moved along its axis. */
    public Vehicle movedBy(int distance) {
        if (orientation == Orientation.HORIZONTAL) {
            return new Vehicle(id, orientation, length, row, col + distance);
        }
        return new Vehicle(id, orientation, length, row + distance, col);
    }

    /** Returns a short description such as "C vertical length 3 at e1". */
    @Override
    public String toString() {
        return id + " " + orientation.name().toLowerCase() + " length " + length + " at " + new Cell(row, col);
    }
}
