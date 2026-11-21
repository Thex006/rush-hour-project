package rushhour.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import rushhour.TestBoards;
import rushhour.io.BoardFactory;
import rushhour.io.LevelParser;
import rushhour.model.Board;
import rushhour.model.Direction;
import rushhour.model.Move;
import rushhour.model.PlayerSide;

/**
 * Tests for {@link GameRules}: which moves are legal, which moves win,
 * and the list of all legal moves (the one-turn state space).
 */
class GameRulesTest {
    private final GameRules rules = new GameRules();

    /** A vehicle can slide one cell or many cells (long slides) into empty space. */
    @Test
    void allowsShortAndLongSlides() {
        Board board = TestBoards.of(
                "C.....",
                "C.....");
        Board wide = TestBoards.of(
                "DD....",
                "......");
        assertTrue(rules.isLegal(wide, new Move('D', Direction.RIGHT, 1), PlayerSide.HUMAN));
        assertTrue(rules.isLegal(wide, new Move('D', Direction.RIGHT, 4), PlayerSide.HUMAN));
        assertFalse(rules.isLegal(board, new Move('C', Direction.DOWN, 1), PlayerSide.HUMAN));
    }

    /** A vehicle cannot pass through or land on another vehicle. */
    @Test
    void blockedByOtherVehicle() {
        Board board = TestBoards.of(
                "DD..E.",
                "....E.");
        assertTrue(rules.isLegal(board, new Move('D', Direction.RIGHT, 2), PlayerSide.HUMAN));
        IllegalMoveException e = assertThrows(IllegalMoveException.class,
                () -> rules.validate(board, new Move('D', Direction.RIGHT, 3), PlayerSide.HUMAN));
        assertTrue(e.getMessage().contains("blocked by E"));
        assertFalse(rules.isLegal(board, new Move('D', Direction.RIGHT, 4), PlayerSide.HUMAN)); // jump over
    }

    /** A vehicle can only move along its own axis. */
    @Test
    void wrongAxisIsIllegal() {
        Board board = TestBoards.of(
                "......",
                ".DD...",
                "......");
        IllegalMoveException e = assertThrows(IllegalMoveException.class,
                () -> rules.validate(board, new Move('D', Direction.UP, 1), PlayerSide.HUMAN));
        assertTrue(e.getMessage().contains("horizontal"));
    }

    /** Moving a vehicle that does not exist is illegal. */
    @Test
    void unknownVehicleIsIllegal() {
        Board board = TestBoards.of("DD....");
        assertThrows(IllegalMoveException.class,
                () -> rules.validate(board, new Move('Z', Direction.RIGHT, 1), PlayerSide.HUMAN));
    }

    /** Obstacles can never leave the board. */
    @Test
    void obstacleCannotLeaveBoard() {
        Board board = TestBoards.of(
                "....DD",
                "C.....",
                "C.....");
        assertFalse(rules.isLegal(board, new Move('D', Direction.RIGHT, 1), PlayerSide.HUMAN));
        assertFalse(rules.isLegal(board, new Move('C', Direction.DOWN, 1), PlayerSide.HUMAN));
        assertFalse(rules.isLegal(board, new Move('C', Direction.UP, 2), PlayerSide.MACHINE));
    }

    /** The human may drive hero A out on the right: that is a winning move. */
    @Test
    void humanHeroExitsRight() {
        Board board = TestBoards.of(
                "...AA.",
                "BB....");
        Move exit = new Move('A', Direction.RIGHT, 2);
        assertTrue(rules.isLegal(board, exit, PlayerSide.HUMAN));
        assertTrue(rules.isWinningMove(board, exit, PlayerSide.HUMAN));
        Move longExit = new Move('A', Direction.RIGHT, 7);
        assertTrue(rules.isLegal(board, longExit, PlayerSide.HUMAN));
        assertTrue(rules.isWinningMove(board, longExit, PlayerSide.HUMAN));
        Move inside = new Move('A', Direction.RIGHT, 1);
        assertTrue(rules.isLegal(board, inside, PlayerSide.HUMAN));
        assertFalse(rules.isWinningMove(board, inside, PlayerSide.HUMAN));
    }

    /** The machine may drive hero B out on the left. */
    @Test
    void machineHeroExitsLeft() {
        Board board = TestBoards.of(
                "...AA.",
                ".BB...");
        Move exit = new Move('B', Direction.LEFT, 2);
        assertTrue(rules.isLegal(board, exit, PlayerSide.MACHINE));
        assertTrue(rules.isWinningMove(board, exit, PlayerSide.MACHINE));
    }

    /** A hero cannot exit through the wrong edge. */
    @Test
    void heroCannotUseWrongExit() {
        Board board = TestBoards.of(
                "AA....",
                "....BB");
        assertFalse(rules.isLegal(board, new Move('A', Direction.LEFT, 1), PlayerSide.HUMAN));
        assertFalse(rules.isLegal(board, new Move('B', Direction.RIGHT, 1), PlayerSide.MACHINE));
    }

    /** A player may move the opponent's hero inside the board, but never drive it out. */
    @Test
    void opponentHeroCanBeMovedButNotDrivenOut() {
        Board board = TestBoards.of(
                "...AA.",
                ".BB...");
        assertTrue(rules.isLegal(board, new Move('A', Direction.RIGHT, 1), PlayerSide.MACHINE));
        assertFalse(rules.isLegal(board, new Move('A', Direction.RIGHT, 2), PlayerSide.MACHINE));
        assertTrue(rules.isLegal(board, new Move('B', Direction.LEFT, 1), PlayerSide.HUMAN));
        assertFalse(rules.isLegal(board, new Move('B', Direction.LEFT, 2), PlayerSide.HUMAN));
    }

    /** A hero cannot exit if something is in the way. */
    @Test
    void blockedHeroCannotExit() {
        Board board = TestBoards.of(
                "AA..C.",
                "BB..C.");
        assertFalse(rules.isLegal(board, new Move('A', Direction.RIGHT, 6), PlayerSide.HUMAN));
        assertFalse(rules.isWinningMove(board, new Move('A', Direction.LEFT, 1), PlayerSide.HUMAN));
    }

    /** Every move in the list is legal and every legal move is in the list (exact count). */
    @Test
    void legalMovesExactList() {
        Board board = TestBoards.of(
                "C...AA",
                "C.....",
                "..BB..");
        List<Move> human = rules.legalMoves(board, PlayerSide.HUMAN);
        // C down 1; A left 1,2,3; A right 1 (exit); B left 1,2; B right 1,2
        assertEquals(Set.of(
                new Move('C', Direction.DOWN, 1),
                new Move('A', Direction.LEFT, 1), new Move('A', Direction.LEFT, 2), new Move('A', Direction.LEFT, 3),
                new Move('A', Direction.RIGHT, 1),
                new Move('B', Direction.LEFT, 1), new Move('B', Direction.LEFT, 2),
                new Move('B', Direction.RIGHT, 1), new Move('B', Direction.RIGHT, 2)),
                new HashSet<>(human));
        assertEquals(9, human.size());

        List<Move> machine = rules.legalMoves(board, PlayerSide.MACHINE);
        // same, but A cannot exit for the machine and B can exit left (B left 3)
        assertEquals(9, machine.size());
        assertFalse(machine.contains(new Move('A', Direction.RIGHT, 1)));
        assertTrue(machine.contains(new Move('B', Direction.LEFT, 3)));
    }

    /** Every listed move passes validate, and different moves give different boards. */
    @Test
    void legalMovesAreLegalAndDistinctOnDefaultBoard() {
        Board board = new BoardFactory(new LevelParser()).createDefault();
        for (PlayerSide side : PlayerSide.values()) {
            List<Move> moves = rules.legalMoves(board, side);
            assertFalse(moves.isEmpty());
            Set<String> resultingBoards = new HashSet<>();
            for (Move move : moves) {
                assertTrue(rules.isLegal(board, move, side), move.toString());
                Board after = board.copy();
                after.moveVehicle(move.getVehicleId(), move.getDistance());
                resultingBoards.add(after.toString());
            }
            assertEquals(moves.size(), resultingBoards.size(), "each move must give a different board");
        }
    }

    /** A completely jammed board has no legal moves. */
    @Test
    void jammedBoardHasNoMoves() {
        Board board = TestBoards.of(
                "CAA",
                "CBB");
        // C cannot move (vertical, board full height); A blocked left by C, cannot exit for the machine
        assertTrue(rules.legalMoves(board, PlayerSide.MACHINE).isEmpty());
        // the human can drive A out
        assertEquals(List.of(new Move('A', Direction.RIGHT, 1)), rules.legalMoves(board, PlayerSide.HUMAN));
    }

    /** Only one exit move (the shortest) is listed, because all exits give the same result. */
    @Test
    void onlyOneExitMoveListed() {
        Board board = TestBoards.of(
                "AA....",
                "BB....");
        long exits = rules.legalMoves(board, PlayerSide.HUMAN).stream()
                .filter(m -> rules.isWinningMove(board, m, PlayerSide.HUMAN))
                .count();
        assertEquals(1, exits);
        assertTrue(rules.legalMoves(board, PlayerSide.HUMAN).contains(new Move('A', Direction.RIGHT, 5)));
    }
}
