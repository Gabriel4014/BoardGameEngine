package rules;

import core.Board;
import core.Piece;
import core.Position;

/**
 * Regra de alinhamento, pode ser horizontal, vertical ou nas diagonais.
 *
 * em vez de verificar apenas linhas/colunas/diagonais completas do tamanho do tabuleiro, a checagem
 * é feita a partir da última jogada, contando quantas peças iguais existem
 * consecutivamente em cada direção. Isso funciona tanto para "3 em linha"
 * num tabuleiro 3x3 (jogo da velha) quanto para "4 em linha" num tabuleiro
 * 6x7 (Connect Four), sem exigir que a linha inteira esteja alinhada.
 */
public class AlignmentWinCondition implements WinCondition {

    private final int quantity;

    public AlignmentWinCondition(int quantity) {
        this.quantity = quantity;
    }

    @Override
    public boolean isGameWon(Board board, Position lastMove, Piece lastPiece) {
        if (lastMove == null || lastPiece == null) return false;

        char symbol = lastPiece.getSymbol();

        return checkDirection(board, lastMove, symbol, 0, 1)    // horizontal
                || checkDirection(board, lastMove, symbol, 1, 0)  // vertical
                || checkDirection(board, lastMove, symbol, 1, 1)  // diagonal principal
                || checkDirection(board, lastMove, symbol, 1, -1); // diagonal secundária
    }

    // Conta a peça da jogada + quantas peças iguais existem para os dois lados dessa direção
    private boolean checkDirection(Board board, Position last, char symbol, int rowStep, int colStep) {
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
            if (piece == null || piece.getSymbol() != symbol) break;
            count++;
            row += rowStep;
            col += colStep;
        }

        return count;
    }
}
