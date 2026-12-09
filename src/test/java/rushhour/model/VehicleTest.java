package rushhour.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/** Tests for Vehicle and Move. */
class VehicleTest {

    @Test
    void horizontalCells() {
        Vehicle v = new Vehicle('C', Orientation.HORIZONTAL, 3, 1, 2);
        assertEquals(List.of(new Cell(1, 2), new Cell(1, 3), new Cell(1, 4)), v.getCells());
    }

    @Test
    void verticalCells() {
        Vehicle v = new Vehicle('C', Orientation.VERTICAL, 2, 1, 2);
        assertEquals(List.of(new Cell(1, 2), new Cell(2, 2)), v.getCells());
    }

    @Test
    void occupies() {
        Vehicle v = new Vehicle('C', Orientation.HORIZONTAL, 2, 0, 0);
        assertTrue(v.occupies(0, 0));
        assertTrue(v.occupies(0, 1));
        assertFalse(v.occupies(0, 2));
        assertFalse(v.occupies(1, 0));
    }

    @Test
    void cellAhead() {
        Vehicle h = new Vehicle('C', Orientation.HORIZONTAL, 2, 0, 3); // d1-e1
        assertEquals(new Cell(0, 5), h.cellAhead(+1, 1));
        assertEquals(new Cell(0, 6), h.cellAhead(+1, 2));
        assertEquals(new Cell(0, 2), h.cellAhead(-1, 1));
        Vehicle v = new Vehicle('D', Orientation.VERTICAL, 3, 2, 0); // a3-a5
        assertEquals(new Cell(5, 0), v.cellAhead(+1, 1));
        assertEquals(new Cell(0, 0), v.cellAhead(-1, 2));
    }

    @Test
    void movedByIsImmutable() {
        Vehicle v = new Vehicle('C', Orientation.VERTICAL, 2, 1, 2);
        Vehicle moved = v.movedBy(-1);
        assertEquals(0, moved.getRow());
        assertEquals(2, moved.getCol());
        assertEquals(1, v.getRow());
    }

    @Test
    void idAndHero() {
        assertEquals('A', new Vehicle('a', Orientation.HORIZONTAL, 2, 0, 0).getId());
        assertTrue(new Vehicle('B', Orientation.HORIZONTAL, 2, 0, 0).isHero());
        assertFalse(new Vehicle('C', Orientation.HORIZONTAL, 2, 0, 0).isHero());
    }

    @Test
    void rejectsInvalidVehicles() {
        assertThrows(IllegalArgumentException.class, () -> new Vehicle('C', Orientation.HORIZONTAL, 1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Vehicle('.', Orientation.HORIZONTAL, 2, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Vehicle('C', null, 2, 0, 0));
    }

    @Test
    void moveBasics() {
        Move m = new Move('c', Direction.LEFT, 3);
        assertEquals('C', m.getVehicleId());
        assertEquals(-3, m.getDistance());
        assertEquals("C left 3", m.toString());
        assertEquals(new Move('C', Direction.LEFT, 3), m);
        assertEquals(4, new Move('D', Direction.DOWN, 4).getDistance());
    }

    @Test
    void moveRejectsZeroSteps() {
        assertThrows(IllegalArgumentException.class, () -> new Move('C', Direction.LEFT, 0));
        assertThrows(IllegalArgumentException.class, () -> new Move('C', null, 1));
    }
}
