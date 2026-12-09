package rushhour.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Tests for Cell: parsing and printing user coordinates. */
class CellTest {

    @Test
    void parsesTopLeftCell() {
        Cell cell = Cell.parse("a1");
        assertEquals(0, cell.getRow());
        assertEquals(0, cell.getCol());
    }

    @Test
    void parsesUpperCaseAndTwoDigitRows() {
        assertEquals(new Cell(11, 2), Cell.parse("C12"));
    }

    @Test
    void toStringIsInverseOfParse() {
        assertEquals("l6", new Cell(5, 11).toString());
        assertEquals(new Cell(5, 11), Cell.parse(new Cell(5, 11).toString()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "a", "1a", "a0", "a-1", "ax", "?3"})
    void rejectsInvalidText(String text) {
        assertThrows(IllegalArgumentException.class, () -> Cell.parse(text));
    }

    @Test
    void equalsAndHashCode() {
        assertEquals(new Cell(2, 3), new Cell(2, 3));
        assertEquals(new Cell(2, 3).hashCode(), new Cell(2, 3).hashCode());
        assertNotEquals(new Cell(2, 3), new Cell(3, 2));
    }
}
