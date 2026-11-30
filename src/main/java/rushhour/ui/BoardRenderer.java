package rushhour.ui;

import rushhour.model.Board;
import rushhour.model.GameState;
import rushhour.model.Position;
import rushhour.model.Vehicle;

public class BoardRenderer {

    public void render(GameState state) {
        Board board = state.getBoard();
        char[][] grid = buildGrid(board);

        System.out.println("\n=== RUSH HOUR (" + state.getPhase() + ") ===");
        System.out.println("Játékos: " + state.getHumanPlayerName()
                + " ('A' -> jobb kijárat) | AI ('B' <- bal kijárat)");

        System.out.print("    ");
        for (int c = 0; c < board.getCols(); c++) {
            System.out.print((char) ('a' + c) + " ");
        }
        System.out.println();

        for (int r = 0; r < board.getRows(); r++) {
            Position leftEdge = new Position(r, 0);
            String leftMarker = leftEdge.equals(board.getAiExit()) ? "<" : " ";
            System.out.printf("%2d %s", r + 1, leftMarker);

            for (int c = 0; c < board.getCols(); c++) {
                System.out.print(grid[r][c] + " ");
            }

            Position rightEdge = new Position(r, board.getCols() - 1);
            String rightMarker = rightEdge.equals(board.getHumanExit()) ? ">" : " ";
            System.out.println(rightMarker);
        }
        System.out.println();
    }

    private char[][] buildGrid(Board board) {
        char[][] grid = new char[board.getRows()][board.getCols()];
        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                grid[r][c] = '.';
            }
        }
        for (Vehicle v : board.getVehicles()) {
            for (Position pos : v.getOccupiedPositions()) {
                grid[pos.row()][pos.col()] = v.getId();
            }
        }
        return grid;
    }

    public void printMessage(String message) {
        System.out.println(message);
    }
}