package rules;

import core.Board;
import core.BoardAction.PlaceAction;
import core.Move;
import core.MoveRequest;
import core.Piece;
import core.Player;
import core.Position;
import exceptions.InvalidMoveException;
import exceptions.InvalidPositionException;

import java.util.List;

/**
 * Regra de posicionamento com gravidade: escolhe-se a coluna e a peça
 * ocupa a posição livre mais baixa disponível.
 */
public class GravityMoveRule implements MoveRule {

    @Override
    public InputType inputType() {
        return InputType.COLUMN;
    }

    @Override
    public Move resolve(Board board, Player player, MoveRequest request) throws InvalidMoveException {
        if (request.column() == null) {
            throw new IllegalArgumentException("A regra GRAVITY exige uma coluna.");
        }
        int col = request.column();

        if (col < 0 || col >= board.getCols()) {
            throw new InvalidPositionException("A coluna " + (col + 1) + " está fora do tabuleiro.");
        }

        for (int r = board.getRows() - 1; r >= 0; r--) {
            if (board.isPositionEmpty(r, col)) {
                Position target = new Position(r, col);
                Piece piece = new Piece(player.getSymbol(), player);
                return new Move(player, List.of(new PlaceAction(target, piece)), target);
            }
        }

        throw new InvalidMoveException("A coluna " + (col + 1) + " já está cheia.");
    }
}