package rules;

import core.Board;
import core.Piece;
import core.Position;

/**
 * Contrato polimórfico para condições de vitória da Engine.
 */
public interface WinCondition {

    boolean isGameWon(Board board, Position lastMove, Piece lastPiece);
}