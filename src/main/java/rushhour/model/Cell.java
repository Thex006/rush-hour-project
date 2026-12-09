package rushhour.model;

import java.util.Objects;

/** One square of the board, given by a 0-based row and column index. */
public class Cell {
    private final int row;
    private final int col;

    /** Creates a cell. */
    public Cell(int row, int col) {
        this.row = row;
        this.col = col;
    }

    /** Returns the 0-based row index. */
    public int getRow() {
        return row;
    }

    /** Returns the 0-based column index. */
    public int getCol() {
        return col;
    }

    /** Parses a cell written as a column letter followed by a row number, e.g. "c4". */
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

    /** Returns the column letter for a 0-based column index (0 gives 'a'). */
    public static char columnLetter(int col) {
        return (char) ('a' + col);
    }

    /** Returns the user-facing name of this cell, e.g. "c4". */
    @Override
    public String toString() {
        return columnLetter(col) + String.valueOf(row + 1);
    }

    /** Two cells are equal when they have the same row and column. */
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Cell)) {
            return false;
        }
        Cell other = (Cell) o;
        return row == other.row && col == other.col;
    }

    /** Returns a hash code that matches equals. */
    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }
}
