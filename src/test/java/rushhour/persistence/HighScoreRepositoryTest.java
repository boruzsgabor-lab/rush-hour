package rushhour.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HighScoreRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldRecordAndOrderHighScores() {
        Path dbFile = tempDir.resolve("test_scores.db");
        HighScoreRepository repository = new HighScoreRepository("jdbc:sqlite:" + dbFile.toAbsolutePath());

        repository.recordWin("Anna");
        repository.recordWin("Bela");
        repository.recordWin("Anna");
        repository.recordWin("AI");

        Map<String, Integer> scores = repository.getTopScores();
        assertEquals(3, scores.size());
        assertEquals(2, scores.get("Anna"));
        assertEquals(1, scores.get("AI"));
        assertEquals(1, scores.get("Bela"));
        assertEquals(List.of("Anna", "AI", "Bela"), List.copyOf(scores.keySet()));
    }

    @Test
    void shouldRejectBlankPlayerName() {
        Path dbFile = tempDir.resolve("test_scores_blank.db");
        HighScoreRepository repository = new HighScoreRepository("jdbc:sqlite:" + dbFile.toAbsolutePath());

        assertThrows(IllegalArgumentException.class, () -> repository.recordWin("   "));
    }
}
