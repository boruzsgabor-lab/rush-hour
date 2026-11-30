package rushhour.businesslogic;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rushhour.model.Board;
import rushhour.model.Direction;
import rushhour.model.Move;

import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiPlayerServiceTest {

    @Mock
    private BoardService boardService;

    @Test
    void shouldReturnEmptyWhenNoValidMovesExist() {
        Board board = BoardFactory.createDefaultBoard();
        when(boardService.getAllValidMoves(board)).thenReturn(List.of());

        AiPlayerService aiService = new AiPlayerService(boardService);
        assertTrue(aiService.chooseMove(board).isEmpty());
        verify(boardService).getAllValidMoves(board);
    }

    @Test
    void shouldChooseMoveDeterministicallyWithSeededRandom() {
        Board board = BoardFactory.createDefaultBoard();
        List<Move> candidates = List.of(
                new Move('B', Direction.LEFT, 1),
                new Move('B', Direction.LEFT, 2),
                new Move('C', Direction.UP, 1)
        );
        when(boardService.getAllValidMoves(board)).thenReturn(candidates);

        AiPlayerService aiService1 = new AiPlayerService(boardService, new Random(42));
        AiPlayerService aiService2 = new AiPlayerService(boardService, new Random(42));

        Optional<Move> chosen1 = aiService1.chooseMove(board);
        Optional<Move> chosen2 = aiService2.chooseMove(board);

        assertTrue(chosen1.isPresent());
        assertEquals(chosen1, chosen2);
        assertTrue(candidates.contains(chosen1.get()));
    }
}