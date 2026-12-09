package rushhour.ui;

import rushhour.model.Board;
import rushhour.model.Cell;
import rushhour.model.Vehicle;

/** Draws a board for the console, with the exits of both heroes. */
public class BoardPrinter {

    /** Returns the drawing of the board. */
    public String render(Board board) {
        Vehicle heroA = board.getVehicle(Vehicle.HERO_A);
        Vehicle heroB = board.getVehicle(Vehicle.HERO_B);
        StringBuilder sb = new StringBuilder("     ");
        for (int c = 0; c < board.getCols(); c++) {
            sb.append(Cell.columnLetter(c)).append(' ');
        }
        sb.append('\n');
        for (int r = 0; r < board.getRows(); r++) {
            if (heroB != null && heroB.getRow() == r) {
                sb.append("< ");
            } else {
                sb.append("  ");
            }
            sb.append(String.format("%2d ", r + 1));
            for (int c = 0; c < board.getCols(); c++) {
                Vehicle v = board.getVehicleAt(r, c);
                if (v == null) {
                    sb.append(". ");
                } else {
                    sb.append(v.getId()).append(' ');
                }
            }
            if (heroA != null && heroA.getRow() == r) {
                sb.append('>');
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
