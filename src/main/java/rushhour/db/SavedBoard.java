package rushhour.db;

/**
 * Summary of one board stored in the database (used for the "list" command).
 * Immutable.
 */
public final class SavedBoard {
    /** Database id. */
    private final int id;
    /** Name given when saving. */
    private final String name;
    /** Number of rows. */
    private final int rows;
    /** Number of columns. */
    private final int cols;
    /** Number of vehicles. */
    private final int vehicleCount;

    /**
     * Creates a summary.
     *
     * @param id           database id of the board
     * @param name         name given when saving
     * @param rows         number of rows
     * @param cols         number of columns
     * @param vehicleCount number of vehicles on the board
     */
    public SavedBoard(int id, String name, int rows, int cols, int vehicleCount) {
        this.id = id;
        this.name = name;
        this.rows = rows;
        this.cols = cols;
        this.vehicleCount = vehicleCount;
    }

    /**
     * Returns the database id.
     *
     * @return the id
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the number of rows.
     *
     * @return the rows
     */
    public int getRows() {
        return rows;
    }

    /**
     * Returns the number of columns.
     *
     * @return the columns
     */
    public int getCols() {
        return cols;
    }

    /**
     * Returns the number of vehicles.
     *
     * @return the vehicle count
     */
    public int getVehicleCount() {
        return vehicleCount;
    }

    /**
     * Returns a line such as "#3 tricky (6x12, 11 vehicles)".
     *
     * @return the description
     */
    @Override
    public String toString() {
        return "#" + id + " " + name + " (" + rows + "x" + cols + ", " + vehicleCount + " vehicles)";
    }
}
