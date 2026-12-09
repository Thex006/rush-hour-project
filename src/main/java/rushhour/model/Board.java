package rushhour.model;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** The rectangular N x M grid and the vehicles on it. */
public class Board {
    public static final int MAX_COLS = 26;

    private final int rows;
    private final int cols;
    private final Map<Character, Vehicle> vehicles = new LinkedHashMap<>();

    /** Creates an empty board. */
    public Board(int rows, int cols) {
        if (rows < 1 || cols < 1) {
            throw new IllegalArgumentException("Board size must be positive, got " + rows + "x" + cols);
        }
        if (cols > MAX_COLS) {
            throw new IllegalArgumentException("At most " + MAX_COLS + " columns are supported, got " + cols);
        }
        this.rows = rows;
        this.cols = cols;
    }

    /** Returns the number of rows (N). */
    public int getRows() {
        return rows;
    }

    /** Returns the number of columns (M). */
    public int getCols() {
        return cols;
    }

    /** Adds a vehicle after checking that it fits. */
    public void addVehicle(Vehicle vehicle) {
        if (vehicles.containsKey(vehicle.getId())) {
            throw new IllegalArgumentException("There is already a vehicle " + vehicle.getId());
        }
        if (vehicle.isHero() && vehicle.getOrientation() != Orientation.HORIZONTAL) {
            throw new IllegalArgumentException("Hero car " + vehicle.getId() + " must be horizontal");
        }
        for (Cell cell : vehicle.getCells()) {
            if (!isInside(cell.getRow(), cell.getCol())) {
                throw new IllegalArgumentException("Vehicle " + vehicle.getId() + " does not fit: " + cell + " is outside the board");
            }
            Vehicle other = getVehicleAt(cell.getRow(), cell.getCol());
            if (other != null) {
                throw new IllegalArgumentException("Vehicle " + vehicle.getId() + " overlaps vehicle " + other.getId() + " at " + cell);
            }
        }
        vehicles.put(vehicle.getId(), vehicle);
    }

    /** Removes a vehicle from the board. */
    public Vehicle removeVehicle(char id) {
        Vehicle removed = vehicles.remove(Character.toUpperCase(id));
        if (removed == null) {
            throw new IllegalArgumentException("There is no vehicle " + id);
        }
        return removed;
    }

    /** Slides a vehicle to a new position. */
    public void moveVehicle(char id, int distance) {
        Vehicle old = removeVehicle(id);
        try {
            addVehicle(old.movedBy(distance));
        } catch (IllegalArgumentException e) {
            vehicles.put(old.getId(), old); // put it back so the board stays unchanged
            throw e;
        }
    }

    /** Returns the vehicle with the given id. */
    public Vehicle getVehicle(char id) {
        return vehicles.get(Character.toUpperCase(id));
    }

    /** Tells whether a vehicle with this id is on the board. */
    public boolean hasVehicle(char id) {
        return vehicles.containsKey(Character.toUpperCase(id));
    }

    /** Returns all vehicles, in the order they were added. */
    public Collection<Vehicle> getVehicles() {
        return Collections.unmodifiableCollection(vehicles.values());
    }

    /** Tells whether a position is inside the grid. */
    public boolean isInside(int r, int c) {
        return r >= 0 && r < rows && c >= 0 && c < cols;
    }

    /** Returns the vehicle covering a cell. */
    public Vehicle getVehicleAt(int r, int c) {
        for (Vehicle v : vehicles.values()) {
            if (v.occupies(r, c)) {
                return v;
            }
        }
        return null;
    }

    /** Tells whether a cell is inside the board and not covered by any vehicle. */
    public boolean isEmpty(int r, int c) {
        return isInside(r, c) && getVehicleAt(r, c) == null;
    }

    /** Tells whether a game can be started on this board. */
    public boolean isReadyForPlay() {
        return hasVehicle(Vehicle.HERO_A) && hasVehicle(Vehicle.HERO_B);
    }

    /** Creates an independent copy. */
    public Board copy() {
        Board copy = new Board(rows, cols);
        copy.vehicles.putAll(vehicles);
        return copy;
    }

    /** Returns the grid as text: one line per row, '.' for an empty cell and the vehicle id for a covered cell. */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Vehicle v = getVehicleAt(r, c);
                if (v == null) {
                    sb.append('.');
                } else {
                    sb.append(v.getId());
                }
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
