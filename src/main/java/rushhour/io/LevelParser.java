package rushhour.io;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import rushhour.model.Board;
import rushhour.model.Cell;
import rushhour.model.Orientation;
import rushhour.model.Vehicle;

/**
 * Reads and writes the plain text level format.
 * <p>
 * The format is a picture of the board: one line per row, all lines the
 * same length, {@code .} for an empty cell and a letter or digit for a
 * vehicle. Lines starting with {@code #} and empty lines are ignored.
 * <pre>
 * # A = human hero (exits right), B = machine hero (exits left)
 * ...C....
 * AA.C....
 * .....BB.
 * ........
 * </pre>
 * All cells with the same letter must form one straight, unbroken line of
 * at least 2 cells; that line becomes one vehicle.
 */
public class LevelParser {

    /**
     * Creates the object (it has no settings).
     */
    public LevelParser() {
    }

    /**
     * Builds a board from the lines of a level file.
     *
     * @param lines the lines of the file
     * @return the board described by the lines
     * @throws LevelFormatException if the text is not a valid level
     */
    public Board parse(List<String> lines) throws LevelFormatException {
        List<String> rows = new ArrayList<>();
        for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                rows.add(trimmed);
            }
        }
        if (rows.isEmpty()) {
            throw new LevelFormatException("The level contains no board rows");
        }
        int cols = rows.get(0).length();
        for (int r = 0; r < rows.size(); r++) {
            if (rows.get(r).length() != cols) {
                throw new LevelFormatException("Row " + (r + 1) + " has " + rows.get(r).length()
                        + " cells but row 1 has " + cols);
            }
        }
        if (cols > Board.MAX_COLS) {
            throw new LevelFormatException("At most " + Board.MAX_COLS + " columns are supported");
        }

        Map<Character, List<Cell>> cellsById = collectCells(rows);
        Board board = new Board(rows.size(), cols);
        for (Map.Entry<Character, List<Cell>> entry : cellsById.entrySet()) {
            Vehicle vehicle = toVehicle(entry.getKey(), entry.getValue());
            try {
                board.addVehicle(vehicle);
            } catch (IllegalArgumentException e) {
                throw new LevelFormatException(e.getMessage());
            }
        }
        return board;
    }

    /**
     * Groups the cells of the picture by vehicle id.
     *
     * @param rows the board rows (no comments)
     * @return for every id, its cells in reading order (left to right, top to bottom)
     * @throws LevelFormatException if a character is not '.', a letter or a digit
     */
    private Map<Character, List<Cell>> collectCells(List<String> rows) throws LevelFormatException {
        Map<Character, List<Cell>> cellsById = new LinkedHashMap<>();
        for (int r = 0; r < rows.size(); r++) {
            String row = rows.get(r);
            for (int c = 0; c < row.length(); c++) {
                char ch = row.charAt(c);
                if (ch == '.') {
                    continue;
                }
                if (!Character.isLetterOrDigit(ch)) {
                    throw new LevelFormatException("Unexpected character '" + ch + "' at " + new Cell(r, c));
                }
                cellsById.computeIfAbsent(Character.toUpperCase(ch), k -> new ArrayList<>()).add(new Cell(r, c));
            }
        }
        return cellsById;
    }

    /**
     * Turns the cells of one id into a vehicle, checking they form a straight unbroken line.
     *
     * @param id    the vehicle id
     * @param cells its cells in reading order
     * @return the vehicle
     * @throws LevelFormatException if the cells are not a valid vehicle
     */
    private Vehicle toVehicle(char id, List<Cell> cells) throws LevelFormatException {
        if (cells.size() < 2) {
            throw new LevelFormatException("Vehicle " + id + " has only 1 cell, it needs at least 2");
        }
        Cell first = cells.get(0);
        boolean sameRow = cells.stream().allMatch(cell -> cell.getRow() == first.getRow());
        boolean sameCol = cells.stream().allMatch(cell -> cell.getCol() == first.getCol());
        Orientation orientation;
        if (sameRow) {
            orientation = Orientation.HORIZONTAL;
        } else if (sameCol) {
            orientation = Orientation.VERTICAL;
        } else {
            throw new LevelFormatException("Vehicle " + id + " is not a straight line");
        }
        Vehicle vehicle = new Vehicle(id, orientation, cells.size(), first.getRow(), first.getCol());
        if (!vehicle.getCells().equals(cells)) {
            throw new LevelFormatException("Vehicle " + id + " has a gap in it");
        }
        return vehicle;
    }

    /**
     * Writes a board in the level format (the inverse of {@link #parse(List)}).
     *
     * @param board the board to write
     * @return the lines of the level file, including a comment header
     */
    public List<String> format(Board board) {
        List<String> lines = new ArrayList<>();
        lines.add("# Rush Hour level " + board.getRows() + "x" + board.getCols());
        lines.add("# A = human hero (exits right), B = machine hero (exits left)");
        for (String row : board.toString().split("\n")) {
            lines.add(row);
        }
        return lines;
    }
}
