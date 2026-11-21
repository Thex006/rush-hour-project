package rushhour.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * Tests for the small enums {@link Orientation}, {@link Direction} and {@link PlayerSide}.
 */
class EnumsTest {

    /** Orientation accepts short and long names in any case. */
    @Test
    void parsesOrientation() {
        assertEquals(Orientation.HORIZONTAL, Orientation.parse("h"));
        assertEquals(Orientation.HORIZONTAL, Orientation.parse("Horizontal"));
        assertEquals(Orientation.VERTICAL, Orientation.parse("V"));
        assertThrows(IllegalArgumentException.class, () -> Orientation.parse("x"));
    }

    /** Direction accepts short and long names. */
    @Test
    void parsesDirection() {
        assertEquals(Direction.LEFT, Direction.parse("l"));
        assertEquals(Direction.RIGHT, Direction.parse("RIGHT"));
        assertEquals(Direction.UP, Direction.parse("up"));
        assertEquals(Direction.DOWN, Direction.parse("d"));
        assertThrows(IllegalArgumentException.class, () -> Direction.parse("north"));
    }

    /** Each direction has the right axis and sign, and of() finds it back. */
    @Test
    void directionAxisAndSign() {
        for (Direction d : Direction.values()) {
            assertEquals(d, Direction.of(d.getOrientation(), d.getSign()));
        }
        assertEquals(-1, Direction.LEFT.getSign());
        assertEquals(Orientation.VERTICAL, Direction.DOWN.getOrientation());
    }

    /** Human owns A and exits right; machine owns B and exits left. */
    @Test
    void playerSides() {
        assertEquals('A', PlayerSide.HUMAN.getHeroId());
        assertEquals(Direction.RIGHT, PlayerSide.HUMAN.getExitDirection());
        assertEquals('B', PlayerSide.MACHINE.getHeroId());
        assertEquals(Direction.LEFT, PlayerSide.MACHINE.getExitDirection());
        assertEquals(PlayerSide.MACHINE, PlayerSide.HUMAN.opponent());
        assertEquals(PlayerSide.HUMAN, PlayerSide.MACHINE.opponent());
    }
}
