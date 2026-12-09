package rules;

import core.Board;
import core.Move;

/**
 * Contrato polimórfico para condições de vitória da Engine.
 * É consultada depois que a jogada já foi aplicada ao tabuleiro.
 */
public interface WinCondition {

    boolean isGameWon(Board board, Move lastMove);
}