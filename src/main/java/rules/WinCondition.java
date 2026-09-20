package rules;

import core.Board;
import core.Piece;
import core.Position;

/**
 * Contrato para condições de vitória.
 *
 * A Engine consulta esta abstração sem conhecer a implementação
 * concreta (ex: AlignmentWinCondition), permitindo acrescentar novas
 * condições de vitória (ex: EliminationWinCondition, ReachPositionWinCondition)
 * sem alterar nenhuma classe existente.
 */
public interface WinCondition {

    /**
     * Verifica se a última jogada (lastMove/lastPiece) faz o jogo terminar
     * em vitória, considerando o estado atual do tabuleiro.
     */
    boolean isGameWon(Board board, Position lastMove, Piece lastPiece);
}
