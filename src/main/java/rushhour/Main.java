package rushhour;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rushhour.businesslogic.AiPlayerService;
import rushhour.businesslogic.BoardFactory;
import rushhour.businesslogic.BoardService;
import rushhour.command.CommandRegistry;
import rushhour.command.impl.ExitCommand;
import rushhour.command.impl.HighScoreCommand;
import rushhour.command.impl.LoadCommand;
import rushhour.command.impl.MoveCommand;
import rushhour.command.impl.NameCommand;
import rushhour.command.impl.SaveCommand;
import rushhour.command.impl.StartCommand;
import rushhour.engine.GameEngine;
import rushhour.engine.Game;
import rushhour.model.Board;
import rushhour.model.GameState;
import rushhour.persistence.BoardPersistence;
import rushhour.persistence.HighScoreRepository;
import rushhour.ui.BoardRenderer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {

    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        BoardService boardService = new BoardService();
        AiPlayerService aiService = new AiPlayerService(boardService);
        BoardRenderer renderer = new BoardRenderer();
        BoardPersistence persistence = new BoardPersistence();
        HighScoreRepository highScoreRepository = new HighScoreRepository();

        Board startingBoard = loadInitialBoard(persistence);
        GameState initialState = new GameState(startingBoard);

        CommandRegistry registry = new CommandRegistry();
        registry.register(new NameCommand());
        registry.register(new StartCommand());
        registry.register(new MoveCommand(boardService));
        registry.register(new SaveCommand(persistence));
        registry.register(new LoadCommand(persistence));
        registry.register(new HighScoreCommand(highScoreRepository));
        registry.register(new ExitCommand());

        GameEngine engine = new GameEngine(
                initialState, boardService, aiService, registry, renderer, highScoreRepository);
        Game game = new Game(engine);
        game.start();
    }

    private static Board loadInitialBoard(BoardPersistence persistence) {
        Path defaultPath = Path.of("data", "default_board.txt");
        if (Files.exists(defaultPath)) {
            try {
                return persistence.loadFromTextFile(defaultPath);
            } catch (IOException e) {
                LOGGER.warn("Hibás kezdőpálya fájl ({}), alapértelmezett pálya betöltése.", defaultPath, e);
                System.out.println("Figyelmeztetés: hibás kezdőpálya fájl, alapértelmezett pálya betöltése.");
            }
        } else {
            LOGGER.info("Nem található külső kezdőpálya ({}), beégetett pálya betöltése.", defaultPath);
        }
        return BoardFactory.createDefaultBoard();
    }
}