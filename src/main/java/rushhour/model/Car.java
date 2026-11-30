package rushhour.model;

public final class Car extends Vehicle {

    public static final int LENGTH = 2;

    public Car(char id, Orientation orientation, Position headPosition, boolean target) {
        super(id, orientation, headPosition, target);
    }

    public Car(char id, Orientation orientation, Position headPosition) {
        this(id, orientation, headPosition, false);
    }

    @Override
    public int getLength() {
        return LENGTH;
    }

    @Override
    public Vehicle withPosition(Position newPosition) {
        return new Car(getId(), getOrientation(), newPosition, isTarget());
    }
}