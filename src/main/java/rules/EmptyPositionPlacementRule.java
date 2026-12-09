package rules;

import core.Board;
import core.Position;
import exceptions.InvalidMoveException;
import exceptions.InvalidPositionException;

/**
 * Regra de posicionamento livre em posição vazia (ex.: Jogo da Velha).
 */
public class EmptyPositionPlacementRule implements PlacementRule {

    @Override
    public boolean requiresRowInput() {
        return true;
    }

    @Override
    public Position resolveMove(Board board, int row, int col) throws InvalidMoveException {
        if (!board.isValidPosition(row, col)) {
            throw new InvalidPositionException(
                    "Posição (" + (row + 1) + ", " + (col + 1) + ") está fora do tabuleiro.");
        }

        if (!board.isPositionEmpty(row, col)) {
            throw new InvalidMoveException(
                    "A posição (" + (row + 1) + ", " + (col + 1) + ") já está ocupada.");
        }

        return new Position(row, col);
    }
}