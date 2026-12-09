package rushhour.ui;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import rushhour.ai.RandomMoveStrategy;
import rushhour.database.BoardDao;
import rushhour.database.JdbcBoardDao;
import rushhour.engine.GameRules;
import rushhour.loader.BoardFactory;
import rushhour.loader.LevelParser;
import rushhour.model.Board;

/** Program entry point. */
public class RushHourApplication {

    /** Starts the program. */
    public static void main(String[] args) throws IOException {
        BoardFactory factory = new BoardFactory(new LevelParser());
        Path levelFile = null;
        if (args.length > 0) {
            levelFile = Path.of(args[0]);
        }
        Board board = factory.fromFileOrDefault(levelFile);

        BoardDao dao = new JdbcBoardDao(JdbcBoardDao.DEFAULT_URL);
        Session session = new Session(System.out, dao, factory, new GameRules(), new RandomMoveStrategy(), board);
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        ConsoleApp app = new ConsoleApp(session);
        app.run(in);
    }
}
