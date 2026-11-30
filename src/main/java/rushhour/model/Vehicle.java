package rushhour.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class Vehicle {

    private final char id;
    private final Orientation orientation;
    private final Position headPosition;
    private final boolean target;

    protected Vehicle(char id, Orientation orientation, Position headPosition, boolean target) {
        this.id = Character.toUpperCase(id);
        this.orientation = Objects.requireNonNull(orientation, "Az orientáció nem lehet null");
        this.headPosition = Objects.requireNonNull(headPosition, "A pozíció nem lehet null");
        this.target = target;
    }

    public abstract int getLength();

    public abstract Vehicle withPosition(Position newPosition);

    public List<Position> getOccupiedPositions() {
        List<Position> positions = new ArrayList<>(getLength());
        Direction stepDir = (orientation == Orientation.HORIZONTAL) ? Direction.RIGHT : Direction.DOWN;
        for (int i = 0; i < getLength(); i++) {
            positions.add(headPosition.shift(stepDir, i));
        }
        return List.copyOf(positions);
    }

    public char getId() {
        return id;
    }

    public Orientation getOrientation() {
        return orientation;
    }

    public Position getHeadPosition() {
        return headPosition;
    }

    public boolean isTarget() {
        return target;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Vehicle vehicle = (Vehicle) o;
        return id == vehicle.id
                && target == vehicle.target
                && orientation == vehicle.orientation
                && Objects.equals(headPosition, vehicle.headPosition);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, orientation, headPosition, target);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{"
                + "id=" + id
                + ", orientation=" + orientation
                + ", headPosition=" + headPosition
                + ", length=" + getLength()
                + ", target=" + target + '}';
    }
}