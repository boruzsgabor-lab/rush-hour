package rushhour.engine;

public class Game {

    private final GameEngine engine;

    public Game(GameEngine engine) {
        this.engine = engine;
    }

    public void start() {
        engine.run();
    }
}