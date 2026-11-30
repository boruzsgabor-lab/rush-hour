package rushhour.model;

import java.util.Objects;

public record Position(int row, int col) {

    public Position shift(Direction direction, int steps) {
        Objects.requireNonNull(direction, "Az irány nem lehet null");
        return new Position(
                this.row + direction.getRowDelta() * steps,
                this.col + direction.getColDelta() * steps
        );
    }
}
