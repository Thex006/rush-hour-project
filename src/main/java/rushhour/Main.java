package rushhour;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import rushhour.cli.ConsoleApp;
import rushhour.cli.Session;
import rushhour.db.BoardDao;
import rushhour.db.JdbcBoardDao;
import rushhour.game.GameRules;
import rushhour.io.BoardFactory;
import rushhour.io.LevelParser;
import rushhour.model.Board;
import rushhour.player.RandomMoveStrategy;

/**
 * Program entry point. Builds the objects and starts the console.
 * <p>
 * Usage: {@code java -jar rush-hour.jar [levelFile]}. Without a level file,
 * or if the file cannot be read, the hardcoded default level is used.
 */
public final class Main {

    /**
     * Not used: this class only has the static main method.
     */
    private Main() {
    }

    /**
     * Starts the program.
     *
     * @param args optional: the path of a level file (.txt)
     * @throws IOException if reading the keyboard fails
     */
    public static void main(String[] args) throws IOException {
        BoardFactory factory = new BoardFactory(new LevelParser());
        Board board = factory.fromFileOrDefault(args.length > 0 ? Path.of(args[0]) : null);
        BoardDao dao = new JdbcBoardDao(JdbcBoardDao.DEFAULT_URL);
        Session session = new Session(System.out, dao, factory, new GameRules(), new RandomMoveStrategy(), board);
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        new ConsoleApp(session).run(in);
    }
}
