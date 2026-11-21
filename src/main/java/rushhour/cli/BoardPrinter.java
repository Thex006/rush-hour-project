package rushhour.cli;

import rushhour.model.Board;
import rushhour.model.Cell;
import rushhour.model.Vehicle;

/**
 * Draws a board for the console with column letters, row numbers and the
 * two exits: {@code >} after hero A's row (right exit) and {@code <}
 * before hero B's row (left exit).
 * <pre>
 *       a b c d
 *     1 . . C .
 *     2 A A C . &gt;
 *   &lt; 3 . B B .
 * </pre>
 */
public class BoardPrinter {

    /**
     * Creates the object (it has no settings).
     */
    public BoardPrinter() {
    }

    /**
     * Returns the drawing of the board.
     *
     * @param board the board to draw
     * @return the text, several lines long
     */
    public String render(Board board) {
        Vehicle heroA = board.getVehicle(Vehicle.HERO_A);
        Vehicle heroB = board.getVehicle(Vehicle.HERO_B);
        StringBuilder sb = new StringBuilder("     ");
        for (int c = 0; c < board.getCols(); c++) {
            sb.append(Cell.columnLetter(c)).append(' ');
        }
        sb.append('\n');
        for (int r = 0; r < board.getRows(); r++) {
            sb.append(heroB != null && heroB.getRow() == r ? "< " : "  ");
            sb.append(String.format("%2d ", r + 1));
            for (int c = 0; c < board.getCols(); c++) {
                Vehicle v = board.getVehicleAt(r, c);
                sb.append(v == null ? '.' : v.getId()).append(' ');
            }
            if (heroA != null && heroA.getRow() == r) {
                sb.append('>');
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
