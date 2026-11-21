package rushhour.db;

import java.util.List;
import java.util.Optional;

import rushhour.model.Board;

/**
 * <b>DAO (Data Access Object) pattern:</b> everything the program needs
 * from storage, without saying how it is stored.
 * <p>
 * The rest of the program only uses this interface. The SQL lives in
 * {@link JdbcBoardDao}, so the database could be replaced without
 * changing the game or the console code.
 */
public interface BoardDao {

    /**
     * Saves a board under a name.
     *
     * @param name  the name to save it under
     * @param board the board to save
     * @return the id of the new database record
     */
    int save(String name, Board board);

    /**
     * Loads a saved board.
     *
     * @param id the id returned by {@link #save}
     * @return the board, or an empty Optional if there is no board with that id
     */
    Optional<Board> findById(int id);

    /**
     * Lists all saved boards, oldest first.
     *
     * @return the summaries of all saved boards
     */
    List<SavedBoard> findAll();

    /**
     * Deletes a saved board.
     *
     * @param id the board id
     * @return true if a board was deleted, false if there was none with that id
     */
    boolean delete(int id);
}
