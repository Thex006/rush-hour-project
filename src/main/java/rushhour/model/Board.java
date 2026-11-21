package rushhour.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The rectangular N x M grid and the vehicles on it.
 * <p>
 * The board keeps itself consistent: every vehicle is inside the grid,
 * no two vehicles overlap and ids are unique. It does <b>not</b> know the
 * game rules (whose turn it is, how far a vehicle may slide); that is the
 * job of {@link rushhour.game.GameRules}.
 */
public class Board {
    /** Largest number of columns, because columns are named a..z. */
    public static final int MAX_COLS = 26;

    /** Number of rows (N). */
    private final int rows;
    /** Number of columns (M). */
    private final int cols;
    /** Vehicles by id, in the order they were added. */
    private final Map<Character, Vehicle> vehicles = new LinkedHashMap<>();

    /**
     * Creates an empty board.
     *
     * @param rows number of rows N (at least 1)
     * @param cols number of columns M (1 to 26)
     * @throws IllegalArgumentException if the size is invalid
     */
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

    /**
     * Returns the number of rows (N).
     *
     * @return the row count
     */
    public int getRows() {
        return rows;
    }

    /**
     * Returns the number of columns (M).
     *
     * @return the column count
     */
    public int getCols() {
        return cols;
    }

    /**
     * Adds a vehicle after checking that it fits.
     *
     * @param vehicle the vehicle to add
     * @throws IllegalArgumentException if the id is taken, the vehicle is outside the grid,
     *                                  it overlaps another vehicle, or it is a vertical hero car
     */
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

    /**
     * Removes a vehicle from the board.
     *
     * @param id the vehicle id (case does not matter)
     * @return the removed vehicle
     * @throws IllegalArgumentException if there is no such vehicle
     */
    public Vehicle removeVehicle(char id) {
        Vehicle removed = vehicles.remove(Character.toUpperCase(id));
        if (removed == null) {
            throw new IllegalArgumentException("There is no vehicle " + id);
        }
        return removed;
    }

    /**
     * Slides a vehicle to a new position. The new position must be inside
     * the board and free; whether the path is clear is checked by the rules.
     *
     * @param id       the vehicle id
     * @param distance signed number of cells (positive = right/down)
     * @throws IllegalArgumentException if there is no such vehicle or the target position is invalid
     */
    public void moveVehicle(char id, int distance) {
        Vehicle old = removeVehicle(id);
        try {
            addVehicle(old.movedBy(distance));
        } catch (IllegalArgumentException e) {
            vehicles.put(old.getId(), old); // put it back so the board stays unchanged
            throw e;
        }
    }

    /**
     * Returns the vehicle with the given id.
     *
     * @param id the vehicle id (case does not matter)
     * @return the vehicle, or {@code null} if there is none
     */
    public Vehicle getVehicle(char id) {
        return vehicles.get(Character.toUpperCase(id));
    }

    /**
     * Tells whether a vehicle with this id is on the board.
     *
     * @param id the vehicle id
     * @return true if present
     */
    public boolean hasVehicle(char id) {
        return vehicles.containsKey(Character.toUpperCase(id));
    }

    /**
     * Returns all vehicles, in the order they were added.
     *
     * @return a read-only view of the vehicles
     */
    public Collection<Vehicle> getVehicles() {
        return Collections.unmodifiableCollection(vehicles.values());
    }

    /**
     * Tells whether a position is inside the grid.
     *
     * @param r 0-based row
     * @param c 0-based column
     * @return true if inside
     */
    public boolean isInside(int r, int c) {
        return r >= 0 && r < rows && c >= 0 && c < cols;
    }

    /**
     * Returns the vehicle covering a cell.
     *
     * @param r 0-based row
     * @param c 0-based column
     * @return the vehicle there, or {@code null} if the cell is empty
     */
    public Vehicle getVehicleAt(int r, int c) {
        for (Vehicle v : vehicles.values()) {
            if (v.occupies(r, c)) {
                return v;
            }
        }
        return null;
    }

    /**
     * Tells whether a cell is inside the board and not covered by any vehicle.
     *
     * @param r 0-based row
     * @param c 0-based column
     * @return true if inside and empty
     */
    public boolean isEmpty(int r, int c) {
        return isInside(r, c) && getVehicleAt(r, c) == null;
    }

    /**
     * Lists what is still missing before a game can start on this board.
     *
     * @return a list of problems; empty if the board is ready
     */
    public List<String> problemsForPlay() {
        List<String> problems = new ArrayList<>();
        if (!hasVehicle(Vehicle.HERO_A)) {
            problems.add("Hero car A (human) is missing");
        }
        if (!hasVehicle(Vehicle.HERO_B)) {
            problems.add("Hero car B (machine) is missing");
        }
        return problems;
    }

    /**
     * Tells whether a game can be started on this board.
     *
     * @return true if both hero cars are present
     */
    public boolean isReadyForPlay() {
        return problemsForPlay().isEmpty();
    }

    /**
     * Creates an independent copy. Changing the copy does not change this board.
     * (Vehicles are immutable, so they can be shared.)
     *
     * @return the copy
     */
    public Board copy() {
        Board copy = new Board(rows, cols);
        copy.vehicles.putAll(vehicles);
        return copy;
    }

    /**
     * Returns the grid as text: one line per row, '.' for an empty cell and
     * the vehicle id for a covered cell.
     *
     * @return the grid text
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Vehicle v = getVehicleAt(r, c);
                sb.append(v == null ? '.' : v.getId());
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
