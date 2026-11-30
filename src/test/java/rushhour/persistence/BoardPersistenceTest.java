package rushhour.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rushhour.businesslogic.BoardFactory;
import rushhour.model.Board;
import rushhour.model.GamePhase;
import rushhour.model.GameState;
import rushhour.model.PlayerType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BoardPersistenceTest {

    private BoardPersistence persistence;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        persistence = new BoardPersistence();
    }

    @Test
    void shouldSaveAndLoadTextBoard() throws IOException {
        Board original = BoardFactory.createDefaultBoard();
        Path file = tempDir.resolve("board.txt");

        persistence.saveToTextFile(original, file);
        Board loaded = persistence.loadFromTextFile(file);

        assertEquals(original, loaded);
    }

    @Test
    void shouldThrowIoExceptionOnMalformedTextFile() throws IOException {
        Path badFile = tempDir.resolve("bad.txt");
        Files.writeString(badFile, "abc def\n0 1 2 3\n");

        assertThrows(IOException.class, () -> persistence.loadFromTextFile(badFile));
    }

    @Test
    void shouldSaveAndLoadGameStateXml() throws IOException {
        Board originalBoard = BoardFactory.createDefaultBoard();
        GameState originalState = new GameState(originalBoard);
        originalState.setHumanPlayerName("TesztElek");
        originalState.setPhase(GamePhase.PLAYING);
        originalState.setCurrentPlayer(PlayerType.HUMAN);

        Path xmlFile = tempDir.resolve("save.xml");
        persistence.saveGameStateToXml(originalState, xmlFile);

        GameState restoredState = new GameState(BoardFactory.createDefaultBoard());
        persistence.loadGameStateFromXml(restoredState, xmlFile);

        assertEquals("TesztElek", restoredState.getHumanPlayerName());
        assertEquals(GamePhase.PLAYING, restoredState.getPhase());
        assertEquals(PlayerType.HUMAN, restoredState.getCurrentPlayer());
        assertEquals(originalBoard, restoredState.getBoard());
    }
}
