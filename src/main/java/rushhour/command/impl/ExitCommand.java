package rushhour.command.impl;

import rushhour.command.Command;
import rushhour.model.GamePhase;
import rushhour.model.GameState;

import java.util.Set;
import java.util.regex.Matcher;

public class ExitCommand extends Command {

    public ExitCommand() {
        super("^exit$",
                "exit",
                "Kilépés a programból",
                Set.of(GamePhase.HAVE_BOARD, GamePhase.PLAYING, GamePhase.GAME_ENDED));
    }

    @Override
    protected void apply(GameState state, Matcher matcher) {
        state.requestExit();
        System.out.println("Kilépés... Viszlát!");
    }
}