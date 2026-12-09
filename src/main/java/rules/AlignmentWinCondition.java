package rules;

import core.Board;
import core.Piece;
import core.Position;

/**
 * Condição de vitória baseada em peças consecutivas alinhadas na horizontal,
 * vertical ou em qualquer uma das duas diagonais, a partir da última jogada.
 *
 * Funciona para diferentes quantidades exigidas (ex.: 3 em linha, 4 em linha)
 * e diferentes dimensões de tabuleiro sem depender de uma linha inteira do grid.
 */
public class AlignmentWinCondition implements WinCondition {

    private final int quantity;

    /**
     * Cria uma condição de alinhamento exigindo {@code quantity} peças iguais seguidas.
     *
     * @param quantity quantidade mínima de peças alinhadas para vencer (deve ser >= 1)
     */
    public AlignmentWinCondition(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("A quantidade para alinhamento deve ser maior que zero.");
        }
        this.quantity = quantity;
    }

    @Override
    public boolean isGameWon(Board board, Position lastMove, Piece lastPiece) {
        if (board == null || lastMove == null || lastPiece == null) {
            return false;
        }

        char symbol = lastPiece.getSymbol();

        // Testa os 4 eixos principais (cada verificação avalia ambos os sentidos opostos)
        return hasAlignmentInAxis(board, lastMove, symbol, 0, 1)    // horizontal
                || hasAlignmentInAxis(board, lastMove, symbol, 1, 0)  // vertical
                || hasAlignmentInAxis(board, lastMove, symbol, 1, 1)  // diagonal principal (\)
                || hasAlignmentInAxis(board, lastMove, symbol, 1, -1); // diagonal secundária (/)
    }

    /**
     * Soma a peça recém-posicionada (1) com as peças iguais consecutivas nos dois
     * sentidos opostos de um mesmo eixo.
     */
    private boolean hasAlignmentInAxis(Board board, Position last, char symbol, int rowStep, int colStep) {
        int count = 1;
        count += countInDirection(board, last, symbol, rowStep, colStep);
        count += countInDirection(board, last, symbol, -rowStep, -colStep);
        return count >= quantity;
    }

    /**
     * Conta quantas peças consecutivas com o mesmo símbolo existem a partir de {@code last}
     * seguindo o passo ({@code rowStep}, {@code colStep}).
     */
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