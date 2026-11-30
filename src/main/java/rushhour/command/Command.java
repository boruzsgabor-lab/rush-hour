package rushhour.command;

import rushhour.model.GamePhase;
import rushhour.model.GameState;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class Command {

    private final Pattern pattern;
    private final String syntaxHint;
    private final String description;
    private final Set<GamePhase> allowedPhases;

    protected Command(String regex, String syntaxHint, String description, Set<GamePhase> allowedPhases) {
        this.pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        this.syntaxHint = syntaxHint;
        this.description = description;
        this.allowedPhases = Set.copyOf(allowedPhases);
    }

    public boolean isAllowedIn(GamePhase phase) {
        return allowedPhases.contains(phase);
    }

    public boolean tryExecute(String input, GameState state) {
        if (!isAllowedIn(state.getPhase())) {
            return false;
        }
        Matcher matcher = pattern.matcher(input.trim());
        if (!matcher.matches()) {
            return false;
        }
        apply(state, matcher);
        return true;
    }

    protected abstract void apply(GameState state, Matcher matcher);

    public String getSyntaxHint() {
        return syntaxHint;
    }

    public String getDescription() {
        return description;
    }
}