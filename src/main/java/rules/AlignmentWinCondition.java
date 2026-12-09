package rules;

import core.Board;
import core.Move;
import core.Piece;
import core.Position;

/**
 * Condição de vitória baseada em peças consecutivas alinhadas na horizontal,
 * vertical ou diagonais a partir da última jogada.
 */
public class AlignmentWinCondition implements WinCondition {

    private final int quantity;

    public AlignmentWinCondition(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("A quantidade para alinhamento deve ser maior que zero.");
        }
        this.quantity = quantity;
    }

    @Override
    public boolean isGameWon(Board board, Move lastMove) {
        if (board == null || lastMove == null) {
            return false;
        }

        Position last = lastMove.getDestination();
        Piece lastPiece = board.getPositionPiece(last.getRow(), last.getCol());
        if (lastPiece == null) {
            return false;
        }

        char symbol = lastPiece.getSymbol();

        return hasAlignmentInAxis(board, last, symbol, 0, 1)    // horizontal
                || hasAlignmentInAxis(board, last, symbol, 1, 0)  // vertical
                || hasAlignmentInAxis(board, last, symbol, 1, 1)  // diagonal principal (\)
                || hasAlignmentInAxis(board, last, symbol, 1, -1); // diagonal secundária (/)
    }

    private boolean hasAlignmentInAxis(Board board, Position last, char symbol, int rowStep, int colStep) {
        int count = 1;
        count += countInDirection(board, last, symbol, rowStep, colStep);
        count += countInDirection(board, last, symbol, -rowStep, -colStep);
        return count >= quantity;
    }

    private int countInDirection(Board board, Position last, char symbol, int rowStep, int colStep) {
        int count = 0;
        int row = last.getRow() + rowStep;
        int col = last.getCol() + colStep;

        while (board.isValidPosition(row, col)) {
            Piece piece = board.getPositionPiece(row, col);
            if (piece == null || piece.getSymbol() != symbol) {
                break;
            }
            count++;
            row += rowStep;
            col += colStep;
        }

        return count;
    }
}