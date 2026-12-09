package rushhour.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** Tests for the small enums Orientation, Direction and PlayerSide. */
class EnumsTest {

    @Test
    void parsesOrientation() {
        assertEquals(Orientation.HORIZONTAL, Orientation.parse("h"));
        assertEquals(Orientation.HORIZONTAL, Orientation.parse("Horizontal"));
        assertEquals(Orientation.VERTICAL, Orientation.parse("V"));
        assertThrows(IllegalArgumentException.class, () -> Orientation.parse("x"));
    }

    @Test
    void parsesDirection() {
        assertEquals(Direction.LEFT, Direction.parse("l"));
        assertEquals(Direction.RIGHT, Direction.parse("RIGHT"));
        assertEquals(Direction.UP, Direction.parse("up"));
        assertEquals(Direction.DOWN, Direction.parse("d"));
        assertThrows(IllegalArgumentException.class, () -> Direction.parse("north"));
    }

    @Test
    void directionAxisAndSign() {
        assertEquals(Orientation.HORIZONTAL, Direction.LEFT.getOrientation());
        assertEquals(Orientation.HORIZONTAL, Direction.RIGHT.getOrientation());
        assertEquals(Orientation.VERTICAL, Direction.UP.getOrientation());
        assertEquals(Orientation.VERTICAL, Direction.DOWN.getOrientation());
        assertEquals(-1, Direction.LEFT.getSign());
        assertEquals(1, Direction.RIGHT.getSign());
        assertEquals(-1, Direction.UP.getSign());
        assertEquals(1, Direction.DOWN.getSign());
    }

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
