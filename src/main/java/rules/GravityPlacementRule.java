package rules;

import core.Board;
import core.Position;
import exceptions.InvalidMoveException;
import exceptions.InvalidPositionException;

/**
 * Regra de posicionamento com gravidade: escolhe-se a coluna e a peça
 * ocupa a posição livre mais baixa disponível.
 */
public class GravityPlacementRule implements PlacementRule {

    @Override
    public boolean requiresRowInput() {
        return false;
    }

    @Override
    public Position resolveMove(Board board, int row, int col) throws InvalidMoveException {
        if (col < 0 || col >= board.getCols()) {
            throw new InvalidPositionException("A coluna " + (col + 1) + " está fora do tabuleiro.");
        }

        for (int r = board.getRows() - 1; r >= 0; r--) {
            if (board.isPositionEmpty(r, col)) {
                return new Position(r, col);
            }
        }

        throw new InvalidMoveException("A coluna " + (col + 1) + " já está cheia.");
    }
}