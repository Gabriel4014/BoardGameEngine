package rules;

import core.Board;

public class PlacementRules extends Rules {

    public PlacementRules(Board board) {
        super(board);
    }

    public boolean isValidMove(int row, int col) {
        if (!board.isValidPosition(row, col)) {
            System.out.println("-> jogada invalida. Posicao fora do tabuleiro");
            return false;
        }
        if (board.isPositionNotEmpty(row, col)) {
            System.out.println("-> Jogada invalida. A posicao (" + (row+1) + ", " + (col+1) + ") esta ocupada");
            return false;
        }
        return true;
    }

}
