package rushhour.command;

import rushhour.model.GamePhase;
import rushhour.model.GameState;

import java.util.ArrayList;
import java.util.List;

public class CommandRegistry {

    private final List<Command> commands = new ArrayList<>();

    public void register(Command command) {
        commands.add(command);
    }

    public List<Command> getAvailableCommands(GamePhase phase) {
        return commands.stream()
                .filter(cmd -> cmd.isAllowedIn(phase))
                .toList();
    }

    public boolean dispatch(String rawInput, GameState state) {
        for (Command cmd : commands) {
            if (cmd.tryExecute(rawInput, state)) {
                return true;
            }
        }
        return false;
    }
}