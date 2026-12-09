package rules;

import core.Board;
import core.Move;

/**
 * Contrato polimórfico para condições de empate. É consultada depois que a
 * jogada foi aplicada e a vitória foi descartada.
 */
@FunctionalInterface
public interface DrawCondition {

    boolean isDraw(Board board, Move lastMove);

    /** Empate quando não resta nenhuma casa livre no tabuleiro. */
    static DrawCondition boardFull() {
        return (board, move) -> board.isFull();
    }

    /** Nunca declara empate (o jogo só termina por vitória). */
    static DrawCondition never() {
        return (board, move) -> false;
    }
}