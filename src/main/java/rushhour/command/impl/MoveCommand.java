package rushhour.command.impl;

import rushhour.businesslogic.BoardService;
import rushhour.command.Command;
import rushhour.model.Direction;
import rushhour.model.GamePhase;
import rushhour.model.GameState;
import rushhour.model.Move;
import rushhour.model.PlayerType;

import java.util.Set;
import java.util.regex.Matcher;

public class MoveCommand extends Command {

    private final BoardService boardService;

    public MoveCommand(BoardService boardService) {
        super("^move\\s+([a-zA-Z])\\s+(up|down|left|right)\\s+(\\d+)$",
                "move <id> <up|down|left|right> <lepes>",
                "Jármű elcsúsztatása (pl. move A right 2)",
                Set.of(GamePhase.PLAYING));
        this.boardService = boardService;
    }

    @Override
    protected void apply(GameState state, Matcher matcher) {
        char vehicleId = Character.toUpperCase(matcher.group(1).charAt(0));
        Direction direction = Direction.valueOf(matcher.group(2).toUpperCase());

        Move move;
        try {
            int steps = Integer.parseInt(matcher.group(3));
            move = new Move(vehicleId, direction, steps);
        } catch (IllegalArgumentException e) {
            System.out.println("Érvénytelen lépésszám! Pozitív egész számot adj meg.");
            return;
        }

        if (!boardService.isValidMove(state.getBoard(), move)) {
            System.out.println("Érvénytelen lépés! Ellenőrizd az irányt, az akadályokat és a pályaszélt.");
            return;
        }

        state.setBoard(boardService.applyMove(state.getBoard(), move));
        state.setCurrentPlayer(PlayerType.AI);
    }
}