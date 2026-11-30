package rushhour.businesslogic;

import rushhour.model.Board;
import rushhour.model.Move;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

public class AiPlayerService {

    private final BoardService boardService;
    private final Random random;

    public AiPlayerService(BoardService boardService) {
        this(boardService, new Random());
    }

    public AiPlayerService(BoardService boardService, Random random) {
        this.boardService = Objects.requireNonNull(boardService, "A BoardService nem lehet null.");
        this.random = Objects.requireNonNull(random, "A Random generátor nem lehet null.");
    }

    public Optional<Move> chooseMove(Board board) {
        Objects.requireNonNull(board, "A tábla nem lehet null.");
        List<Move> validMoves = boardService.getAllValidMoves(board);
        if (validMoves.isEmpty()) {
            return Optional.empty();
        }

        Map<Character, List<Move>> movesByVehicle = validMoves.stream()
                .collect(Collectors.groupingBy(Move::vehicleId, LinkedHashMap::new, Collectors.toList()));
        List<Character> movableVehicleIds = new ArrayList<>(movesByVehicle.keySet());
        char chosenVehicleId = movableVehicleIds.get(random.nextInt(movableVehicleIds.size()));
        List<Move> vehicleMoves = movesByVehicle.get(chosenVehicleId);

        return Optional.of(vehicleMoves.get(random.nextInt(vehicleMoves.size())));
    }
}