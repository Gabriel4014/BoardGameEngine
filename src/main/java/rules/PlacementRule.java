package rules;

import core.Board;
import core.Position;
import exceptions.InvalidMoveException;

/**
 * Contrato polimórfico para regras de posicionamento de peças no tabuleiro.
 */
public interface PlacementRule {

    boolean requiresRowInput();

    Position resolveMove(Board board, int row, int col) throws InvalidMoveException;
}