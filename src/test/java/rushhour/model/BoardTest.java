package rushhour.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link Board}: size, adding/removing/moving vehicles and consistency checks.
 */
class BoardTest {
    private Board board;

    /** A fresh empty 6x12 board before each test. */
    @BeforeEach
    void setUp() {
        board = new Board(6, 12);
    }

    /** Invalid sizes are rejected. */
    @Test
    void rejectsInvalidSize() {
        assertThrows(IllegalArgumentException.class, () -> new Board(0, 5));
        assertThrows(IllegalArgumentException.class, () -> new Board(5, 0));
        assertThrows(IllegalArgumentException.class, () -> new Board(5, 27));
    }

    /** A non-square board keeps rows and columns apart. */
    @Test
    void rowsAndColumnsAreSeparate() {
        assertEquals(6, board.getRows());
        assertEquals(12, board.getCols());
        assertTrue(board.isInside(5, 11));
        assertFalse(board.isInside(11, 5));
        assertFalse(board.isInside(-1, 0));
    }

    /** An added vehicle can be found by id and by cell. */
    @Test
    void addAndFindVehicle() {
        Vehicle c = new Vehicle('C', Orientation.VERTICAL, 3, 0, 4);
        board.addVehicle(c);
        assertEquals(c, board.getVehicle('C'));
        assertEquals(c, board.getVehicle('c'));
        assertEquals(c, board.getVehicleAt(2, 4));
        assertNull(board.getVehicleAt(3, 4));
        assertFalse(board.isEmpty(1, 4));
        assertTrue(board.isEmpty(3, 4));
    }

    /** isEmpty is false outside the board. */
    @Test
    void outsideIsNotEmpty() {
        assertFalse(board.isEmpty(6, 0));
        assertFalse(board.isEmpty(0, -1));
    }

    /** Vehicles that stick out of the board are rejected. */
    @Test
    void rejectsVehicleOutsideBoard() {
        assertThrows(IllegalArgumentException.class,
                () -> board.addVehicle(new Vehicle('C', Orientation.HORIZONTAL, 3, 0, 10)));
        assertThrows(IllegalArgumentException.class,
                () -> board.addVehicle(new Vehicle('C', Orientation.VERTICAL, 2, 5, 0)));
        assertThrows(IllegalArgumentException.class,
                () -> board.addVehicle(new Vehicle('C', Orientation.VERTICAL, 2, -1, 0)));
    }

    /** Overlapping vehicles are rejected and the board is unchanged. */
    @Test
    void rejectsOverlap() {
        board.addVehicle(new Vehicle('C', Orientation.VERTICAL, 3, 0, 4));
        assertThrows(IllegalArgumentException.class,
                () -> board.addVehicle(new Vehicle('D', Orientation.HORIZONTAL, 3, 2, 3)));
        assertFalse(board.hasVehicle('D'));
    }

    /** Two vehicles with the same id are rejected. */
    @Test
    void rejectsDuplicateId() {
        board.addVehicle(new Vehicle('C', Orientation.VERTICAL, 2, 0, 0));
        assertThrows(IllegalArgumentException.class,
                () -> board.addVehicle(new Vehicle('C', Orientation.VERTICAL, 2, 0, 5)));
    }

    /** Hero cars must be horizontal because their exits are on the left/right edge. */
    @Test
    void rejectsVerticalHero() {
        assertThrows(IllegalArgumentException.class,
                () -> board.addVehicle(new Vehicle('A', Orientation.VERTICAL, 2, 0, 0)));
        assertThrows(IllegalArgumentException.class,
                () -> board.addVehicle(new Vehicle('B', Orientation.VERTICAL, 2, 0, 0)));
    }

    /** Removing a vehicle frees its cells; removing a missing one fails. */
    @Test
    void removeVehicle() {
        board.addVehicle(new Vehicle('C', Orientation.HORIZONTAL, 2, 0, 0));
        board.removeVehicle('c');
        assertTrue(board.isEmpty(0, 0));
        assertThrows(IllegalArgumentException.class, () -> board.removeVehicle('C'));
    }

    /** moveVehicle changes the position. */
    @Test
    void moveVehicle() {
        board.addVehicle(new Vehicle('C', Orientation.HORIZONTAL, 2, 0, 0));
        board.moveVehicle('C', 3);
        assertEquals(3, board.getVehicle('C').getCol());
        assertTrue(board.isEmpty(0, 0));
    }

    /** An invalid moveVehicle leaves the board exactly as it was. */
    @Test
    void failedMoveKeepsBoardUnchanged() {
        board.addVehicle(new Vehicle('C', Orientation.HORIZONTAL, 2, 0, 0));
        board.addVehicle(new Vehicle('D', Orientation.VERTICAL, 2, 0, 3));
        String before = board.toString();
        assertThrows(IllegalArgumentException.class, () -> board.moveVehicle('C', 2)); // onto D
        assertThrows(IllegalArgumentException.class, () -> board.moveVehicle('C', -1)); // off the board
        assertEquals(before, board.toString());
        assertNotNull(board.getVehicle('C'));
    }

    /** The board is ready for play only when both heroes are on it. */
    @Test
    void readyForPlayNeedsBothHeroes() {
        assertEquals(2, board.problemsForPlay().size());
        board.addVehicle(new Vehicle('A', Orientation.HORIZONTAL, 2, 0, 0));
        assertFalse(board.isReadyForPlay());
        board.addVehicle(new Vehicle('B', Orientation.HORIZONTAL, 2, 1, 0));
        assertTrue(board.isReadyForPlay());
    }

    /** A copy is independent of the original. */
    @Test
    void copyIsIndependent() {
        board.addVehicle(new Vehicle('C', Orientation.HORIZONTAL, 2, 0, 0));
        Board copy = board.copy();
        copy.moveVehicle('C', 1);
        copy.addVehicle(new Vehicle('D', Orientation.HORIZONTAL, 2, 3, 0));
        assertEquals(0, board.getVehicle('C').getCol());
        assertFalse(board.hasVehicle('D'));
        assertEquals(1, copy.getVehicle('C').getCol());
    }

    /** The vehicle list cannot be changed from outside. */
    @Test
    void vehiclesViewIsReadOnly() {
        assertThrows(UnsupportedOperationException.class, () -> board.getVehicles().clear());
    }

    /** toString draws the grid row by row. */
    @Test
    void toStringDrawsGrid() {
        Board small = new Board(2, 3);
        small.addVehicle(new Vehicle('A', Orientation.HORIZONTAL, 2, 1, 1));
        assertEquals("...\n.AA\n", small.toString());
    }
}
