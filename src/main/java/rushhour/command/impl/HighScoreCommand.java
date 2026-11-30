package rushhour.command.impl;

import rushhour.command.Command;
import rushhour.model.GamePhase;
import rushhour.model.GameState;
import rushhour.persistence.HighScoreRepository;

import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;

public class HighScoreCommand extends Command {

    private final HighScoreRepository repository;

    public HighScoreCommand(HighScoreRepository repository) {
        super("^highscore$",
                "highscore",
                "Dicsőséglista (győzelmek) megjelenítése",
                Set.of(GamePhase.HAVE_BOARD, GamePhase.PLAYING, GamePhase.GAME_ENDED));
        this.repository = repository;
    }

    @Override
    protected void apply(GameState state, Matcher matcher) {
        Map<String, Integer> scores = repository.getTopScores();
        System.out.println("\n=== HIGH SCORE TÁBLÁZAT ===");
        if (scores.isEmpty()) {
            System.out.println("Még nincs rögzített győzelem.");
        } else {
            int rank = 1;
            for (Map.Entry<String, Integer> entry : scores.entrySet()) {
                System.out.printf("%d. %-20s - %d győzelem%n", rank++, entry.getKey(), entry.getValue());
            }
        }
        System.out.println();
    }
}