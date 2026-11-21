package rushhour.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Tests for {@link Vehicle} and {@link Move}.
 */
class VehicleTest {

    /** A horizontal vehicle covers cells to the right of its start. */
    @Test
    void horizontalCells() {
        Vehicle v = new Vehicle('C', Orientation.HORIZONTAL, 3, 1, 2);
        assertEquals(List.of(new Cell(1, 2), new Cell(1, 3), new Cell(1, 4)), v.getCells());
    }

    /** A vertical vehicle covers cells below its start. */
    @Test
    void verticalCells() {
        Vehicle v = new Vehicle('C', Orientation.VERTICAL, 2, 1, 2);
        assertEquals(List.of(new Cell(1, 2), new Cell(2, 2)), v.getCells());
    }

    /** occupies() is true exactly for the covered cells. */
    @Test
    void occupies() {
        Vehicle v = new Vehicle('C', Orientation.HORIZONTAL, 2, 0, 0);
        assertTrue(v.occupies(0, 0));
        assertTrue(v.occupies(0, 1));
        assertFalse(v.occupies(0, 2));
        assertFalse(v.occupies(1, 0));
    }

    /** cellAhead gives the next cells in front of the vehicle in both directions. */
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

    /** movedBy returns a new vehicle and leaves the original unchanged. */
    @Test
    void movedByIsImmutable() {
        Vehicle v = new Vehicle('C', Orientation.VERTICAL, 2, 1, 2);
        Vehicle moved = v.movedBy(-1);
        assertEquals(0, moved.getRow());
        assertEquals(2, moved.getCol());
        assertEquals(1, v.getRow());
    }

    /** Ids are stored in upper case; A and B are heroes. */
    @Test
    void idAndHero() {
        assertEquals('A', new Vehicle('a', Orientation.HORIZONTAL, 2, 0, 0).getId());
        assertTrue(new Vehicle('B', Orientation.HORIZONTAL, 2, 0, 0).isHero());
        assertFalse(new Vehicle('C', Orientation.HORIZONTAL, 2, 0, 0).isHero());
    }

    /** Invalid vehicles are rejected. */
    @Test
    void rejectsInvalidVehicles() {
        assertThrows(IllegalArgumentException.class, () -> new Vehicle('C', Orientation.HORIZONTAL, 1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Vehicle('.', Orientation.HORIZONTAL, 2, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Vehicle('C', null, 2, 0, 0));
    }

    /** A move has a signed distance and a readable form. */
    @Test
    void moveBasics() {
        Move m = new Move('c', Direction.LEFT, 3);
        assertEquals('C', m.getVehicleId());
        assertEquals(-3, m.getDistance());
        assertEquals("C left 3", m.toString());
        assertEquals(new Move('C', Direction.LEFT, 3), m);
        assertEquals(4, new Move('D', Direction.DOWN, 4).getDistance());
    }

    /** A move must be at least one cell. */
    @Test
    void moveRejectsZeroSteps() {
        assertThrows(IllegalArgumentException.class, () -> new Move('C', Direction.LEFT, 0));
        assertThrows(IllegalArgumentException.class, () -> new Move('C', null, 1));
    }
}
