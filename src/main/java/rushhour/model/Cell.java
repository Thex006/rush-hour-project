package rushhour.model;

import java.util.Objects;

/**
 * One square of the board, given by a 0-based row and column index.
 * <p>
 * For the user, columns are shown as letters (a, b, c, ...) and rows as
 * numbers starting at 1, so {@code new Cell(0, 0)} is shown as "a1".
 * The game logic only uses the numeric indexes.
 * This is an immutable value object.
 */
public final class Cell {
    /** 0-based row index. */
    private final int row;
    /** 0-based column index. */
    private final int col;

    /**
     * Creates a cell.
     *
     * @param row 0-based row index
     * @param col 0-based column index
     */
    public Cell(int row, int col) {
        this.row = row;
        this.col = col;
    }

    /**
     * Returns the 0-based row index.
     *
     * @return the row
     */
    public int getRow() {
        return row;
    }

    /**
     * Returns the 0-based column index.
     *
     * @return the column
     */
    public int getCol() {
        return col;
    }

    /**
     * Parses a cell written as a column letter followed by a row number, e.g. "c4".
     *
     * @param text the text to parse
     * @return the cell (with 0-based indexes)
     * @throws IllegalArgumentException if the text is not in that format
     */
    public static Cell parse(String text) {
        String t = text.trim().toLowerCase();
        if (t.length() < 2) {
            throw new IllegalArgumentException("Bad cell '" + text + "', expected something like c4");
        }
        char letter = t.charAt(0);
        if (letter < 'a' || letter > 'z') {
            throw new IllegalArgumentException("Bad cell '" + text + "', column must be a letter");
        }
        int number;
        try {
            number = Integer.parseInt(t.substring(1));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Bad cell '" + text + "', row must be a number");
        }
        if (number < 1) {
            throw new IllegalArgumentException("Bad cell '" + text + "', rows start at 1");
        }
        return new Cell(number - 1, letter - 'a');
    }

    /**
     * Returns the column letter for a 0-based column index (0 gives 'a').
     *
     * @param col the column index
     * @return the column letter
     */
    public static char columnLetter(int col) {
        return (char) ('a' + col);
    }

    /**
     * Returns the user-facing name of this cell, e.g. "c4".
     *
     * @return the cell name
     */
    @Override
    public String toString() {
        return columnLetter(col) + String.valueOf(row + 1);
    }

    /**
     * Two cells are equal when they have the same row and column.
     *
     * @param o the other object
     * @return true if equal
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Cell)) {
            return false;
        }
        Cell other = (Cell) o;
        return row == other.row && col == other.col;
    }

    /**
     * Returns a hash code consistent with {@link #equals(Object)}.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }
}
