package rushhour.command.impl;

import rushhour.command.Command;
import rushhour.model.GamePhase;
import rushhour.model.GameState;
import rushhour.persistence.BoardPersistence;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Set;
import java.util.regex.Matcher;

public class SaveCommand extends Command {

    private final BoardPersistence persistence;

    public SaveCommand(BoardPersistence persistence) {
        super("^save\\s+([a-zA-Z0-9_./-]+\\.(txt|xml))$",
                "save <fajlnev.txt|xml>",
                "Pálya mentése szövegfájlba vagy XML-be",
                Set.of(GamePhase.HAVE_BOARD, GamePhase.PLAYING));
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
                persistence.saveGameStateToXml(state, path);
            } else {
                persistence.saveToTextFile(state.getBoard(), path);
            }
            System.out.println("Sikeres mentés ide: " + path);
        } catch (IOException e) {
            System.out.println("Hiba a mentés során: " + e.getMessage());
        }
    }
}