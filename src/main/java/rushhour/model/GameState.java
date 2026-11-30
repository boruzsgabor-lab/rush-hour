package rushhour.model;

import java.util.Objects;

public class GameState {

    private Board board;
    private GamePhase phase;
    private PlayerType currentPlayer;
    private String humanPlayerName;
    private PlayerType winner;
    private boolean exitRequested;

    public GameState(Board initialBoard) {
        this.board = Objects.requireNonNull(initialBoard);
        this.phase = GamePhase.HAVE_BOARD;
        this.currentPlayer = PlayerType.HUMAN;
        this.humanPlayerName = "Player1";
        this.exitRequested = false;
    }

    public Board getBoard() {
        return board;
    }

    public void setBoard(Board board) {
        this.board = Objects.requireNonNull(board);
    }

    public GamePhase getPhase() {
        return phase;
    }

    public void setPhase(GamePhase phase) {
        this.phase = Objects.requireNonNull(phase);
    }

    public PlayerType getCurrentPlayer() {
        return currentPlayer;
    }

    public void setCurrentPlayer(PlayerType currentPlayer) {
        this.currentPlayer = Objects.requireNonNull(currentPlayer);
    }

    public String getHumanPlayerName() {
        return humanPlayerName;
    }

    public void setHumanPlayerName(String humanPlayerName) {
        if (humanPlayerName == null || humanPlayerName.isBlank()) {
            throw new IllegalArgumentException("A játékos neve nem lehet üres.");
        }
        this.humanPlayerName = humanPlayerName.trim();
    }

    public PlayerType getWinner() {
        return winner;
    }

    public void setWinner(PlayerType winner) {
        this.winner = winner;
    }

    public boolean isExitRequested() {
        return exitRequested;
    }

    public void requestExit() {
        this.exitRequested = true;
    }

    @Override
    public String toString() {
        return "GameState{"
                + "phase=" + phase
                + ", currentPlayer=" + currentPlayer
                + ", humanPlayerName='" + humanPlayerName + '\''
                + ", winner=" + winner
                + ", exitRequested=" + exitRequested + '}';
    }
}