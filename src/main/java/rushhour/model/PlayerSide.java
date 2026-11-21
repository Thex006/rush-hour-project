package rushhour.model;

/**
 * The two players. Each player owns one hero car and has its own exit.
 * <ul>
 *   <li>HUMAN owns hero car A and wins by driving it out of the right edge.</li>
 *   <li>MACHINE owns hero car B and wins by driving it out of the left edge.</li>
 * </ul>
 * Both hero cars must therefore be horizontal; they may be on different rows.
 */
public enum PlayerSide {
    /** The human player: hero A, exit on the right edge. Moves first. */
    HUMAN(Vehicle.HERO_A, Direction.RIGHT),
    /** The machine player: hero B, exit on the left edge. */
    MACHINE(Vehicle.HERO_B, Direction.LEFT);

    /** Id of this player's hero car. */
    private final char heroId;
    /** Direction in which this player's hero leaves the board. */
    private final Direction exitDirection;

    /**
     * Creates a player side constant.
     *
     * @param heroId        id of this player's hero car
     * @param exitDirection the direction the hero must leave the board in
     */
    PlayerSide(char heroId, Direction exitDirection) {
        this.heroId = heroId;
        this.exitDirection = exitDirection;
    }

    /**
     * Returns the id of this player's hero car.
     *
     * @return 'A' or 'B'
     */
    public char getHeroId() {
        return heroId;
    }

    /**
     * Returns the direction this player's hero must drive off the board.
     *
     * @return RIGHT for the human, LEFT for the machine
     */
    public Direction getExitDirection() {
        return exitDirection;
    }

    /**
     * Returns the other player.
     *
     * @return MACHINE for HUMAN and HUMAN for MACHINE
     */
    public PlayerSide opponent() {
        return this == HUMAN ? MACHINE : HUMAN;
    }
}
