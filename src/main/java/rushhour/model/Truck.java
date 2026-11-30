package rushhour.model;

public final class Truck extends Vehicle {

    public static final int LENGTH = 3;

    public Truck(char id, Orientation orientation, Position headPosition) {
        super(id, orientation, headPosition, false);
    }

    @Override
    public int getLength() {
        return LENGTH;
    }

    @Override
    public Vehicle withPosition(Position newPosition) {
        return new Truck(getId(), getOrientation(), newPosition);
    }
}