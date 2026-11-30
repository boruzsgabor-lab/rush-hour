package rushhour.engine;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rushhour.businesslogic.AiPlayerService;
import rushhour.businesslogic.BoardService;
import rushhour.command.Command;
import rushhour.command.CommandRegistry;
import rushhour.model.GamePhase;
import rushhour.model.GameState;
import rushhour.model.Move;
import rushhour.model.PlayerType;
import rushhour.persistence.HighScoreRepository;
import rushhour.ui.BoardRenderer;

import java.util.Optional;
import java.util.Scanner;

public class GameEngine {

    private static final Logger LOGGER = LoggerFactory.getLogger(GameEngine.class);

    private final GameState state;
    private final BoardService boardService;
    private final AiPlayerService aiService;
    private final CommandRegistry registry;
    private final BoardRenderer renderer;
    private final HighScoreRepository highScoreRepository;

    public GameEngine(GameState state,
                      BoardService boardService,
                      AiPlayerService aiService,
                      CommandRegistry registry,
                      BoardRenderer renderer,
                      HighScoreRepository highScoreRepository) {
        this.state = state;
        this.boardService = boardService;
        this.aiService = aiService;
        this.registry = registry;
        this.renderer = renderer;
        this.highScoreRepository = highScoreRepository;
    }

    public void run() {
        LOGGER.info("Rush Hour játék elindult.");
        try (Scanner scanner = new Scanner(System.in)) {
            while (!state.isExitRequested()) {
                renderer.render(state);
                printAvailableCommands();

                System.out.print("> ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String input = scanner.nextLine();

                boolean handled = registry.dispatch(input, state);
                if (!handled) {
                    LOGGER.debug("Nem felismert vagy tiltott parancs: '{}'", input);
                    renderer.printMessage("Ismeretlen vagy ebben a fázisban nem használható parancs!");
                    continue;
                }

                if (state.getPhase() == GamePhase.PLAYING) {
                    checkEndCondition();
                    if (state.getPhase() == GamePhase.PLAYING && state.getCurrentPlayer() == PlayerType.AI) {
                        renderer.render(state);
                        executeAiTurn();
                        checkEndCondition();
                    }
                }
            }
        }
        LOGGER.info("Rush Hour játék leállt.");
    }

    private void executeAiTurn() {
        Optional<Move> aiMoveOpt = aiService.chooseMove(state.getBoard());
        if (aiMoveOpt.isEmpty()) {
            LOGGER.info("Az AI nem talált érvényes lépést, passzol.");
            renderer.printMessage("Az AI nem tud lépni, passzol.");
            state.setCurrentPlayer(PlayerType.HUMAN);
            return;
        }
        Move aiMove = aiMoveOpt.get();
        state.setBoard(boardService.applyMove(state.getBoard(), aiMove));
        LOGGER.info("AI lépett: {}", aiMove);
        renderer.printMessage(String.format("AI lépett: %c %s %d",
                aiMove.vehicleId(), aiMove.direction(), aiMove.steps()));
        state.setCurrentPlayer(PlayerType.HUMAN);
    }

    private void checkEndCondition() {
        Optional<PlayerType> winner = boardService.checkWinner(state.getBoard());
        if (winner.isPresent()) {
            state.setWinner(winner.get());
            state.setPhase(GamePhase.GAME_ENDED);
            renderer.render(state);
            if (winner.get() == PlayerType.HUMAN) {
                LOGGER.info("A humán játékos ({}) nyert!", state.getHumanPlayerName());
                highScoreRepository.recordWin(state.getHumanPlayerName());
                renderer.printMessage("GRATULÁLOK " + state.getHumanPlayerName() + ", NYERTÉL!");
            } else {
                LOGGER.info("A gépi játékos (AI) nyert!");
                highScoreRepository.recordWin("AI");
                renderer.printMessage("A GÉPI JÁTÉKOS (AI) NYERT!");
            }
        }
    }

    private void printAvailableCommands() {
        System.out.println("Elérhető parancsok:");
        for (Command cmd : registry.getAvailableCommands(state.getPhase())) {
            System.out.printf("  %-32s - %s%n", cmd.getSyntaxHint(), cmd.getDescription());
        }
    }
}