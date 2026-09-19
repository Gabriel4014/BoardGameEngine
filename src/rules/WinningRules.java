package rules;

import core.Board;
import core.Piece;

public class WinningRules extends Rules {

    public WinningRules(Board board) {
        super(board);
    }

    // Verifica se a jogada resulta em vitória
    public boolean checkWin(int lastRow, int lastCol) {
        Piece lastPiece = board.getPositionPiece(lastRow, lastCol);

        if (lastPiece == null) return false;

        char symbol = lastPiece.getSymbol();

        return (checkRow(lastRow, symbol) ||
                checkCol(lastCol, symbol) ||
                checkMainDiagonal(symbol) ||
                checkAntiDiagonal(symbol));

    }

    // Vitoria por alinhamento na linha
    private boolean checkRow(int row, char symbol) {
        for (int col = 0; col < board.getCols(); col ++) {
            Piece p = board.getPositionPiece(row, col);
            if (!(p != null && p.getSymbol() == symbol)) return false;
        }
        return true;
    }

    public boolean checkDraw() {
        return board.isFull();
    }

    // Vitoria por alinhamento na coluna
    private boolean checkCol(int col, char symbol) {
        for (int row = 0; row < board.getRows(); row ++) {
            Piece p = board.getPositionPiece(row, col);
            if (!(p != null && p.getSymbol() == symbol)) return false;
        }
        return true;
    }

    // vitoria por alinhamento na diag principal
    private boolean checkMainDiagonal(char symbol) {
        for (int i = 0; i < board.getRows(); i++) {
            Piece p = board.getPositionPiece(i, i);
            if (!(p != null && p.getSymbol() == symbol)) {
                return false;
            }
        }
        return true;
    }

    // vitoria por alinhamento na diag secundaria
    private boolean checkAntiDiagonal(char symbol) {
        int cols = board.getCols();
        for (int i = 0; i < board.getRows(); i++) {
            Piece p = board.getPositionPiece(i, cols - 1 - i);
            if (!(p != null && p.getSymbol() == symbol)) {
                return false;
            }
        }
        return true;
    }

}
