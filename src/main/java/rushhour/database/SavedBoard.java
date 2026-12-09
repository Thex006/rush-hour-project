package rushhour.database;

/** Summary of one board stored in the database (used for the "list" command). */
public class SavedBoard {
    private final int id;
    private final String name;
    private final int rows;
    private final int cols;
    private final int vehicleCount;

    /** Creates a summary. */
    public SavedBoard(int id, String name, int rows, int cols, int vehicleCount) {
        this.id = id;
        this.name = name;
        this.rows = rows;
        this.cols = cols;
        this.vehicleCount = vehicleCount;
    }

    /** Returns the database id. */
    public int getId() {
        return id;
    }

    /** Returns the name. */
    public String getName() {
        return name;
    }

    /** Returns the number of rows. */
    public int getRows() {
        return rows;
    }

    /** Returns the number of columns. */
    public int getCols() {
        return cols;
    }

    /** Returns the number of vehicles. */
    public int getVehicleCount() {
        return vehicleCount;
    }

    /** Returns a line such as "#3 tricky (6x12, 11 vehicles)". */
    @Override
    public String toString() {
        return "#" + id + " " + name + " (" + rows + "x" + cols + ", " + vehicleCount + " vehicles)";
    }
}
