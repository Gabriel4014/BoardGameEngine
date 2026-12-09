package rules;

import core.Board;
import core.Move;
import core.Piece;
import core.Player;

/**
 * Condição de vitória quando nenhum adversário possui peças restantes no tabuleiro.
 */
public class NoPiecesWinCondition implements WinCondition {

    @Override
    public boolean isGameWon(Board board, Move lastMove) {
        if (board == null || lastMove == null) {
            return false;
        }

        Player mover = lastMove.getPlayer();
        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                Piece piece = board.getPositionPiece(r, c);
                if (piece != null && piece.getOwner() != null && !mover.equals(piece.getOwner())) {
                    return false;
                }
            }
        }
        return true;
    }
}