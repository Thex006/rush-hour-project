package rushhour.model;

/** The two players. */
public enum PlayerSide {
    HUMAN(Vehicle.HERO_A, Direction.RIGHT),
    MACHINE(Vehicle.HERO_B, Direction.LEFT);

    private final char heroId;
    private final Direction exitDirection;

    /** Creates a player side constant. */
    PlayerSide(char heroId, Direction exitDirection) {
        this.heroId = heroId;
        this.exitDirection = exitDirection;
    }

    /** Returns the id of this player's hero car. */
    public char getHeroId() {
        return heroId;
    }

    /** Returns the direction this player's hero must drive off the board. */
    public Direction getExitDirection() {
        return exitDirection;
    }

    /** Returns the other player. */
    public PlayerSide opponent() {
        if (this == HUMAN) {
            return MACHINE;
        }
        return HUMAN;
    }
}
