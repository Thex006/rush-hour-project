package rushhour.logging;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;

import rushhour.model.Direction;
import rushhour.model.Move;
import rushhour.model.PlayerSide;

/** Tests for GameLogger: the messages are collected in a list and checked. */
class GameLoggerTest {
    private final Logger log = (Logger) LoggerFactory.getLogger(GameLogger.class);
    private final ListAppender<ILoggingEvent> messages = new ListAppender<>();

    @BeforeEach
    void setUp() {
        messages.start();
        log.addAppender(messages);
        log.setLevel(Level.INFO);
        log.setAdditive(false);
    }

    @AfterEach
    void tearDown() {
        log.detachAppender(messages);
        log.setLevel(null);
        log.setAdditive(true);
    }

    @Test
    void logsMovesAndWinner() {
        GameLogger logger = new GameLogger();
        logger.movePlayed(1, PlayerSide.HUMAN, new Move('C', Direction.DOWN, 2));
        logger.gameOver(PlayerSide.HUMAN, 1);
        assertEquals("Move 1 by HUMAN: C down 2", messages.list.get(0).getFormattedMessage());
        assertEquals("Game over, winner: HUMAN after 1 moves", messages.list.get(1).getFormattedMessage());
    }
}
