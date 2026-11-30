package rushhour.command.impl;

import rushhour.command.Command;
import rushhour.model.GamePhase;
import rushhour.model.GameState;

import java.util.Set;
import java.util.regex.Matcher;

public class NameCommand extends Command {

    public NameCommand() {
        super("^name\\s+([a-zA-Z0-9_áéíóöőúüűÁÉÍÓÖŐÚÜŰ]{2,20})$",
                "name <nev>",
                "Játékos nevének beállítása",
                Set.of(GamePhase.HAVE_BOARD));
    }

    @Override
    protected void apply(GameState state, Matcher matcher) {
        String name = matcher.group(1);
        state.setHumanPlayerName(name);
        System.out.println("Játékos neve beállítva: " + name);
    }
}