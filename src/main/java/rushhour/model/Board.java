package rushhour.model;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class Board {

    private final int rows;
    private final int cols;
    private final List<Vehicle> vehicles;
    private final Position humanExit;
    private final Position aiExit;

    public Board(int rows, int cols, List<Vehicle> vehicles, Position humanExit, Position aiExit) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("A tábla méreteinek pozitívnak kell lenniük.");
        }
        this.rows = rows;
        this.cols = cols;
        this.vehicles = List.copyOf(Objects.requireNonNull(vehicles, "A járműlista nem lehet null."));
        this.humanExit = Objects.requireNonNull(humanExit, "A humán kijárat nem lehet null.");
        this.aiExit = Objects.requireNonNull(aiExit, "Az AI kijárat nem lehet null.");

        validatePositionInsideBoard(this.humanExit, "Humán kijárat");
        validatePositionInsideBoard(this.aiExit, "AI kijárat");
        validateVehicles(this.vehicles);
    }

    private void validatePositionInsideBoard(Position pos, String label) {
        if (pos.row() < 0 || pos.row() >= rows || pos.col() < 0 || pos.col() >= cols) {
            throw new IllegalArgumentException(label + " a táblán kívülre esik: " + pos);
        }
    }

    private void validateVehicles(List<Vehicle> vehicleList) {
        Set<Character> seenIds = new HashSet<>();
        Set<Position> occupied = new HashSet<>();
        for (Vehicle vehicle : vehicleList) {
            if (!seenIds.add(vehicle.getId())) {
                throw new IllegalArgumentException("Duplikált járműazonosító: " + vehicle.getId());
            }
            for (Position pos : vehicle.getOccupiedPositions()) {
                validatePositionInsideBoard(pos, "Jármű (" + vehicle.getId() + ") pozíciója");
                if (!occupied.add(pos)) {
                    throw new IllegalArgumentException(
                            "Járműátfedés észlelve a(z) " + pos + " pozíción (jármű: " + vehicle.getId() + ").");
                }
            }
        }
    }

    public Optional<Vehicle> findVehicleById(char id) {
        char upperId = Character.toUpperCase(id);
        return vehicles.stream()
                .filter(v -> v.getId() == upperId)
                .findFirst();
    }

    public Board withUpdatedVehicle(Vehicle updatedVehicle) {
        Objects.requireNonNull(updatedVehicle, "A frissített jármű nem lehet null.");
        List<Vehicle> updatedList = vehicles.stream()
                .map(v -> v.getId() == updatedVehicle.getId() ? updatedVehicle : v)
                .toList();
        return new Board(rows, cols, updatedList, humanExit, aiExit);
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public List<Vehicle> getVehicles() {
        return vehicles;
    }

    public Position getHumanExit() {
        return humanExit;
    }

    public Position getAiExit() {
        return aiExit;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Board board = (Board) o;
        return rows == board.rows
                && cols == board.cols
                && Objects.equals(vehicles, board.vehicles)
                && Objects.equals(humanExit, board.humanExit)
                && Objects.equals(aiExit, board.aiExit);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rows, cols, vehicles, humanExit, aiExit);
    }

    @Override
    public String toString() {
        return "Board{"
                + "rows=" + rows
                + ", cols=" + cols
                + ", humanExit=" + humanExit
                + ", aiExit=" + aiExit
                + ", vehicles=" + vehicles + '}';
    }
}