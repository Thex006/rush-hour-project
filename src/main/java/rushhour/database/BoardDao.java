package rushhour.database;

import java.util.List;

import rushhour.model.Board;

/** DAO (Data Access Object) pattern: everything the program needs from storage, without saying how it is stored. */
public interface BoardDao {

    /** Saves a board under a name. */
    int save(String name, Board board);

    /** Loads a saved board. */
    Board findById(int id);

    /** Lists all saved boards, oldest first. */
    List<SavedBoard> findAll();

    /** Deletes a saved board. */
    boolean delete(int id);
}
