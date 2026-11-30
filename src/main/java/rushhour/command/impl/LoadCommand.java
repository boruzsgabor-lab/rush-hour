package rushhour.command.impl;

import rushhour.command.Command;
import rushhour.model.GamePhase;
import rushhour.model.GameState;
import rushhour.model.PlayerType;
import rushhour.persistence.BoardPersistence;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Set;
import java.util.regex.Matcher;

public class LoadCommand extends Command {

    private final BoardPersistence persistence;

    public LoadCommand(BoardPersistence persistence) {
        super("^load\\s+([a-zA-Z0-9_./-]+\\.(txt|xml))$",
                "load <fajlnev.txt|xml>",
                "Pálya betöltése szövegfájlból vagy XML-ből",
                Set.of(GamePhase.HAVE_BOARD, GamePhase.PLAYING, GamePhase.GAME_ENDED));
        this.persistence = persistence;
    }

    @Override
    protected void apply(GameState state, Matcher matcher) {
        String fileName = matcher.group(1);
        if (fileName.contains("..")) {
            System.out.println("Érvénytelen fájlnév: a '..' útvonal-navigáció nem engedélyezett.");
            return;
        }
        Path path = Path.of("data", fileName);
        try {
            if (fileName.toLowerCase().endsWith(".xml")) {
                persistence.loadGameStateFromXml(state, path);
            } else {
                state.setBoard(persistence.loadFromTextFile(path));
                state.setWinner(null);
                state.setCurrentPlayer(PlayerType.HUMAN);
                if (state.getPhase() == GamePhase.GAME_ENDED) {
                    state.setPhase(GamePhase.PLAYING);
                }
            }
            System.out.println("Sikeresen betöltve innen: " + path);
        } catch (IOException e) {
            System.out.println("Nem sikerült betölteni a fájlt (" + path + "): " + e.getMessage());
        }
    }
}