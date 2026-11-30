package rushhour.command.impl;

import rushhour.businesslogic.BoardFactory;
import rushhour.command.Command;
import rushhour.model.GamePhase;
import rushhour.model.GameState;
import rushhour.model.PlayerType;

import java.util.Set;
import java.util.regex.Matcher;

public class StartCommand extends Command {

    public StartCommand() {
        super("^start$",
                "start",
                "Játék indítása / újraindítása",
                Set.of(GamePhase.HAVE_BOARD, GamePhase.GAME_ENDED));
    }

    @Override
    protected void apply(GameState state, Matcher matcher) {
        if (state.getPhase() == GamePhase.GAME_ENDED) {
            state.setBoard(BoardFactory.createDefaultBoard());
            state.setWinner(null);
        }
        state.setCurrentPlayer(PlayerType.HUMAN);
        state.setPhase(GamePhase.PLAYING);
        System.out.println("A játék elindult! Te kezdesz ('A' jármű).");
    }
}