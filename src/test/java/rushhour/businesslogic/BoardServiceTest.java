package rushhour.businesslogic;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import rushhour.model.Board;
import rushhour.model.Car;
import rushhour.model.Direction;
import rushhour.model.Move;
import rushhour.model.Orientation;
import rushhour.model.PlayerType;
import rushhour.model.Position;
import rushhour.model.Truck;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardServiceTest {

    private BoardService boardService;

    @BeforeEach
    void setUp() {
        boardService = new BoardService();
    }

    @Test
    void shouldAllowValidHorizontalMove() {
        Board board = new Board(6, 6,
                List.of(new Car('A', Orientation.HORIZONTAL, new Position(2, 1), true)),
                new Position(2, 5), new Position(3, 0));

        Move move = new Move('A', Direction.RIGHT, 2);

        assertTrue(boardService.isValidMove(board, move));
        Board updated = boardService.applyMove(board, move);
        assertNotSame(board, updated);
        assertEquals(new Position(2, 3), updated.findVehicleById('A').orElseThrow().getHeadPosition());
    }

    @Test
    void shouldRejectMoveInWrongOrientation() {
        Board board = new Board(6, 6,
                List.of(new Car('A', Orientation.HORIZONTAL, new Position(2, 1), true)),
                new Position(2, 5), new Position(3, 0));

        assertFalse(boardService.isValidMove(board, new Move('A', Direction.UP, 1)));
        assertFalse(boardService.isValidMove(board, new Move('A', Direction.DOWN, 1)));
    }

    @Test
    void shouldRejectMoveOutOfBounds() {
        Board board = new Board(6, 6,
                List.of(new Car('A', Orientation.HORIZONTAL, new Position(2, 4), true)),
                new Position(2, 5), new Position(3, 0));

        assertFalse(boardService.isValidMove(board, new Move('A', Direction.RIGHT, 1)));
    }

    @Test
    void shouldRejectCollisionAndJumpingOverVehicle() {
        Board board = new Board(6, 6,
                List.of(
                        new Car('A', Orientation.HORIZONTAL, new Position(2, 0), true),
                        new Truck('C', Orientation.VERTICAL, new Position(1, 3))
                ),
                new Position(2, 5), new Position(3, 0));

        // Közvetlen ütközés a 'C' kamionnal (3. oszlop)
        assertFalse(boardService.isValidMove(board, new Move('A', Direction.RIGHT, 2)));
        // Átugrás kísérlete a 'C' kamionon keresztül
        assertFalse(boardService.isValidMove(board, new Move('A', Direction.RIGHT, 3)));
    }

    @Test
    void shouldRejectUnknownVehicleAndThrowOnApply() {
        Board board = BoardFactory.createDefaultBoard();
        Move invalidMove = new Move('Z', Direction.LEFT, 1);

        assertFalse(boardService.isValidMove(board, invalidMove));
        assertThrows(IllegalArgumentException.class, () -> boardService.applyMove(board, invalidMove));
    }

    @Test
    void shouldDetectHumanAndAiWinners() {
        Board humanWinBoard = new Board(6, 6,
                List.of(new Car('A', Orientation.HORIZONTAL, new Position(2, 4), true)),
                new Position(2, 5), new Position(3, 0));
        assertEquals(Optional.of(PlayerType.HUMAN), boardService.checkWinner(humanWinBoard));

        Board aiWinBoard = new Board(6, 6,
                List.of(new Car('B', Orientation.HORIZONTAL, new Position(3, 0), true)),
                new Position(2, 5), new Position(3, 0));
        assertEquals(Optional.of(PlayerType.AI), boardService.checkWinner(aiWinBoard));

        Board ongoingBoard = BoardFactory.createDefaultBoard();
        assertEquals(Optional.empty(), boardService.checkWinner(ongoingBoard));
    }

    @Test
    void shouldReturnAllValidMovesOnBoard() {
        Board board = new Board(4, 4,
                List.of(
                        new Car('A', Orientation.HORIZONTAL, new Position(0, 0), true),
                        new Truck('C', Orientation.VERTICAL, new Position(1, 3))
                ),
                new Position(0, 3), new Position(1, 0));

        List<Move> moves = boardService.getAllValidMoves(board);
        assertEquals(3, moves.size());
        assertTrue(moves.contains(new Move('A', Direction.RIGHT, 1)));
        assertTrue(moves.contains(new Move('A', Direction.RIGHT, 2)));
        assertTrue(moves.contains(new Move('C', Direction.UP, 1)));
    }

    @Test
    void shouldAllowValidVerticalMoveAndLongSlide() {
        Board board = new Board(6, 6,
                List.of(new Truck('C', Orientation.VERTICAL, new Position(0, 2))),
                new Position(2, 5), new Position(3, 0));

        Move move = new Move('C', Direction.DOWN, 3);
        assertTrue(boardService.isValidMove(board, move));

        Board updated = boardService.applyMove(board, move);
        assertEquals(new Position(3, 2), updated.findVehicleById('C').orElseThrow().getHeadPosition());
    }
}