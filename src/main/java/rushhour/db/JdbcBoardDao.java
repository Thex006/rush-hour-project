package rushhour.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import rushhour.model.Board;
import rushhour.model.Orientation;
import rushhour.model.Vehicle;

/**
 * Stores boards in a relational database using plain JDBC.
 * <p>
 * Two tables are used (created automatically if they do not exist):
 * <pre>
 * boards   (id PK, name, num_rows, num_cols, created_at)
 * vehicles (board_id FK -&gt; boards.id, vehicle_id, start_row, start_col, veh_length, orientation)
 * </pre>
 * One board has many vehicles (one-to-many relation). The default
 * database is an embedded H2 file, so no database server is needed.
 */
public class JdbcBoardDao implements BoardDao {
    /** Default database: a file "data/rushhour.mv.db" in the working directory. */
    public static final String DEFAULT_URL = "jdbc:h2:./data/rushhour";

    /** Logger for this class. */
    private static final Logger LOG = LoggerFactory.getLogger(JdbcBoardDao.class);

    /** The JDBC connection url. */
    private final String url;

    /**
     * Connects to the database and creates the tables if needed.
     *
     * @param url the JDBC url, e.g. {@link #DEFAULT_URL} or "jdbc:h2:mem:test" for tests
     * @throws DataAccessException if the database cannot be opened
     */
    public JdbcBoardDao(String url) {
        this.url = url;
        createTables();
    }

    /**
     * Opens a new connection. Each method opens and closes its own connection
     * with try-with-resources, which keeps the code simple.
     *
     * @return an open connection
     * @throws SQLException if the database cannot be reached
     */
    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, "sa", "");
    }

    /**
     * Creates the two tables if they do not exist yet.
     */
    private void createTables() {
        String boards = "CREATE TABLE IF NOT EXISTS boards ("
                + " id INT AUTO_INCREMENT PRIMARY KEY,"
                + " name VARCHAR(100) NOT NULL,"
                + " num_rows INT NOT NULL,"
                + " num_cols INT NOT NULL,"
                + " created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
        String vehicles = "CREATE TABLE IF NOT EXISTS vehicles ("
                + " board_id INT NOT NULL,"
                + " vehicle_id CHAR(1) NOT NULL,"
                + " start_row INT NOT NULL,"
                + " start_col INT NOT NULL,"
                + " veh_length INT NOT NULL,"
                + " orientation VARCHAR(10) NOT NULL,"
                + " PRIMARY KEY (board_id, vehicle_id),"
                + " FOREIGN KEY (board_id) REFERENCES boards(id) ON DELETE CASCADE)";
        try (Connection conn = connect(); Statement st = conn.createStatement()) {
            st.execute(boards);
            st.execute(vehicles);
        } catch (SQLException e) {
            throw new DataAccessException("Could not create the database tables", e);
        }
    }

    /**
     * Saves the board row and all vehicle rows in one transaction, so either
     * everything is saved or nothing is.
     *
     * @param name  the name to save it under
     * @param board the board to save
     * @return the id of the new board record
     * @throws DataAccessException if saving fails
     */
    @Override
    public int save(String name, Board board) {
        String insertBoard = "INSERT INTO boards (name, num_rows, num_cols) VALUES (?, ?, ?)";
        String insertVehicle = "INSERT INTO vehicles (board_id, vehicle_id, start_row, start_col, veh_length, orientation)"
                + " VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement boardSt = conn.prepareStatement(insertBoard, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement vehicleSt = conn.prepareStatement(insertVehicle)) {
                boardSt.setString(1, name);
                boardSt.setInt(2, board.getRows());
                boardSt.setInt(3, board.getCols());
                boardSt.executeUpdate();
                int boardId;
                try (ResultSet keys = boardSt.getGeneratedKeys()) {
                    keys.next();
                    boardId = keys.getInt(1);
                }
                for (Vehicle v : board.getVehicles()) {
                    vehicleSt.setInt(1, boardId);
                    vehicleSt.setString(2, String.valueOf(v.getId()));
                    vehicleSt.setInt(3, v.getRow());
                    vehicleSt.setInt(4, v.getCol());
                    vehicleSt.setInt(5, v.getLength());
                    vehicleSt.setString(6, v.getOrientation().name());
                    vehicleSt.executeUpdate();
                }
                conn.commit();
                LOG.info("Saved board '{}' with id {} ({} vehicles)", name, boardId, board.getVehicles().size());
                return boardId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not save board '" + name + "'", e);
        }
    }

    /**
     * Loads a board and its vehicles.
     *
     * @param id the board id
     * @return the board, or empty if not found
     * @throws DataAccessException if reading fails
     */
    @Override
    public Optional<Board> findById(int id) {
        String selectBoard = "SELECT num_rows, num_cols FROM boards WHERE id = ?";
        String selectVehicles = "SELECT vehicle_id, start_row, start_col, veh_length, orientation"
                + " FROM vehicles WHERE board_id = ?";
        try (Connection conn = connect();
             PreparedStatement boardSt = conn.prepareStatement(selectBoard);
             PreparedStatement vehicleSt = conn.prepareStatement(selectVehicles)) {
            boardSt.setInt(1, id);
            Board board;
            try (ResultSet rs = boardSt.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                board = new Board(rs.getInt("num_rows"), rs.getInt("num_cols"));
            }
            vehicleSt.setInt(1, id);
            try (ResultSet rs = vehicleSt.executeQuery()) {
                while (rs.next()) {
                    board.addVehicle(new Vehicle(
                            rs.getString("vehicle_id").charAt(0),
                            Orientation.valueOf(rs.getString("orientation")),
                            rs.getInt("veh_length"),
                            rs.getInt("start_row"),
                            rs.getInt("start_col")));
                }
            }
            LOG.info("Loaded board with id {} from the database", id);
            return Optional.of(board);
        } catch (SQLException e) {
            throw new DataAccessException("Could not load board " + id, e);
        }
    }

    /**
     * Lists all boards with their vehicle counts (uses a LEFT JOIN and GROUP BY).
     *
     * @return the summaries, ordered by id
     * @throws DataAccessException if reading fails
     */
    @Override
    public List<SavedBoard> findAll() {
        String sql = "SELECT b.id, b.name, b.num_rows, b.num_cols, COUNT(v.vehicle_id) AS vehicle_count"
                + " FROM boards b LEFT JOIN vehicles v ON v.board_id = b.id"
                + " GROUP BY b.id, b.name, b.num_rows, b.num_cols"
                + " ORDER BY b.id";
        List<SavedBoard> result = new ArrayList<>();
        try (Connection conn = connect();
             PreparedStatement st = conn.prepareStatement(sql);
             ResultSet rs = st.executeQuery()) {
            while (rs.next()) {
                result.add(new SavedBoard(rs.getInt("id"), rs.getString("name"),
                        rs.getInt("num_rows"), rs.getInt("num_cols"), rs.getInt("vehicle_count")));
            }
            return result;
        } catch (SQLException e) {
            throw new DataAccessException("Could not list boards", e);
        }
    }

    /**
     * Deletes a board; its vehicles are deleted by the ON DELETE CASCADE rule.
     *
     * @param id the board id
     * @return true if a board was deleted
     * @throws DataAccessException if deleting fails
     */
    @Override
    public boolean delete(int id) {
        try (Connection conn = connect();
             PreparedStatement st = conn.prepareStatement("DELETE FROM boards WHERE id = ?")) {
            st.setInt(1, id);
            boolean deleted = st.executeUpdate() > 0;
            if (deleted) {
                LOG.info("Deleted board with id {}", id);
            }
            return deleted;
        } catch (SQLException e) {
            throw new DataAccessException("Could not delete board " + id, e);
        }
    }
}
