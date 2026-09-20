package rules;

import core.Board;
import core.Position;
import exceptions.InvalidMoveException;
import exceptions.InvalidPositionException;

/**
 * o regra de posicionamento livre, padrao jogo da velha, pode colocar a peca em qualquer quadrado q n esteja ocupado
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
                    "Posição " + new Position(row, col) + " está fora do tabuleiro.");
        }
        if (!board.isPositionEmpty(row, col)) {
            throw new InvalidMoveException(
                    "A posição " + new Position(row, col) + " já está ocupada.");
        }
        return new Position(row, col);
    }
}
