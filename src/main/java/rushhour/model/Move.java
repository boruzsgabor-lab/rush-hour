package rushhour.model;

import java.util.Objects;

public record Move(char vehicleId, Direction direction, int steps) {

    public Move {
        vehicleId = Character.toUpperCase(vehicleId);
        Objects.requireNonNull(direction, "Az irány nem lehet null");
        if (steps <= 0) {
            throw new IllegalArgumentException("A lépésszámnak pozitívnak kell lennie: " + steps);
        }
    }
}