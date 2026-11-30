package rushhour.businesslogic;

import rushhour.model.Board;
import rushhour.model.Car;
import rushhour.model.Orientation;
import rushhour.model.Position;
import rushhour.model.Truck;
import rushhour.model.Vehicle;

import java.util.List;

public final class BoardFactory {

    private BoardFactory() {
    }

    public static Board createDefaultBoard() {
        int rows = 6;
        int cols = 12;

        Position humanExit = new Position(2, 11);
        Position aiExit = new Position(3, 0);

        List<Vehicle> vehicles = List.of(
                new Car('A', Orientation.HORIZONTAL, new Position(2, 1), true),
                new Car('B', Orientation.HORIZONTAL, new Position(3, 9), true),
                new Truck('C', Orientation.VERTICAL, new Position(1, 4)),
                new Truck('D', Orientation.VERTICAL, new Position(2, 7)),
                new Car('E', Orientation.HORIZONTAL, new Position(0, 5)),
                new Car('F', Orientation.VERTICAL, new Position(4, 2)),
                new Truck('G', Orientation.HORIZONTAL, new Position(5, 6)),
                new Car('H', Orientation.VERTICAL, new Position(0, 10))
        );

        return new Board(rows, cols, vehicles, humanExit, aiExit);
    }
}