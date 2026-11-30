package rushhour.businesslogic;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rushhour.model.Board;
import rushhour.model.Direction;
import rushhour.model.Move;
import rushhour.model.Orientation;
import rushhour.model.PlayerType;
import rushhour.model.Position;
import rushhour.model.Vehicle;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public class BoardService {

    private static final Logger LOGGER = LoggerFactory.getLogger(BoardService.class);
    public static final char HUMAN_TARGET_ID = 'A';
    public static final char AI_TARGET_ID = 'B';

    public boolean isValidMove(Board board, Move move) {
        Objects.requireNonNull(board, "A tábla nem lehet null.");
        Objects.requireNonNull(move, "A lépés nem lehet null.");
        Optional<Vehicle> vehicleOpt = board.findVehicleById(move.vehicleId());
        if (vehicleOpt.isEmpty()) {
            return false;
        }

        Vehicle vehicle = vehicleOpt.get();
        if (vehicle.getOrientation() != move.direction().getRequiredOrientation()) {
            return false;
        }

        Set<Position> occupiedByOthers = getOccupiedPositionsExcept(board, vehicle.getId());

        for (int step = 1; step <= move.steps(); step++) {
            Position candidateHead = vehicle.getHeadPosition().shift(move.direction(), step);
            Vehicle candidateVehicle = vehicle.withPosition(candidateHead);

            for (Position pos : candidateVehicle.getOccupiedPositions()) {
                if (!isInsideBoard(board, pos)) {
                    return false;
                }
                if (occupiedByOthers.contains(pos)) {
                    return false;
                }
            }
        }
        return true;
    }

    public Board applyMove(Board board, Move move) {
        Objects.requireNonNull(board, "A tábla nem lehet null.");
        Objects.requireNonNull(move, "A lépés nem lehet null.");
        if (!isValidMove(board, move)) {
            throw new IllegalArgumentException("Érvénytelen lépés: " + move);
        }

        Vehicle vehicle = board.findVehicleById(move.vehicleId()).orElseThrow();
        Position newHead = vehicle.getHeadPosition().shift(move.direction(), move.steps());
        Vehicle movedVehicle = vehicle.withPosition(newHead);

        LOGGER.debug("Lépés végrehajtva: {} -> {}", vehicle.getId(), newHead);
        return board.withUpdatedVehicle(movedVehicle);
    }

    public Optional<PlayerType> checkWinner(Board board) {
        Objects.requireNonNull(board, "A tábla nem lehet null.");
        Optional<Vehicle> humanCar = board.findVehicleById(HUMAN_TARGET_ID);
        if (humanCar.isPresent() && humanCar.get().getOccupiedPositions().contains(board.getHumanExit())) {
            return Optional.of(PlayerType.HUMAN);
        }

        Optional<Vehicle> aiCar = board.findVehicleById(AI_TARGET_ID);
        if (aiCar.isPresent() && aiCar.get().getOccupiedPositions().contains(board.getAiExit())) {
            return Optional.of(PlayerType.AI);
        }

        return Optional.empty();
    }

    public List<Move> getAllValidMoves(Board board) {
        Objects.requireNonNull(board, "A tábla nem lehet null.");
        List<Move> validMoves = new ArrayList<>();
        int maxPossibleSteps = Math.max(board.getRows(), board.getCols());

        for (Vehicle vehicle : board.getVehicles()) {
            List<Direction> allowedDirs = (vehicle.getOrientation() == Orientation.HORIZONTAL)
                    ? List.of(Direction.LEFT, Direction.RIGHT)
                    : List.of(Direction.UP, Direction.DOWN);

            for (Direction dir : allowedDirs) {
                for (int steps = 1; steps < maxPossibleSteps; steps++) {
                    Move candidate = new Move(vehicle.getId(), dir, steps);
                    if (isValidMove(board, candidate)) {
                        validMoves.add(candidate);
                    } else {
                        break;
                    }
                }
            }
        }
        return validMoves;
    }

    private Set<Position> getOccupiedPositionsExcept(Board board, char excludedVehicleId) {
        Set<Position> occupied = new HashSet<>();
        for (Vehicle v : board.getVehicles()) {
            if (v.getId() != excludedVehicleId) {
                occupied.addAll(v.getOccupiedPositions());
            }
        }
        return occupied;
    }

    private boolean isInsideBoard(Board board, Position pos) {
        return pos.row() >= 0 && pos.row() < board.getRows()
                && pos.col() >= 0 && pos.col() < board.getCols();
    }
}