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
 * Regra de posicionamento livre em posição vazia (ex.: Jogo da Velha).
 */
public class EmptyPositionMoveRule implements MoveRule {

    @Override
    public InputType inputType() {
        return InputType.CELL;
    }

    @Override
    public Move resolve(Board board, Player player, MoveRequest request) throws InvalidMoveException {
        Position target = request.to();
        if (target == null) {
            throw new IllegalArgumentException("A regra EMPTY_POSITION exige uma posição de destino.");
        }

        if (!board.isValidPosition(target.getRow(), target.getCol())) {
            throw new InvalidPositionException("Posição " + target + " está fora do tabuleiro.");
        }
        if (!board.isPositionEmpty(target.getRow(), target.getCol())) {
            throw new InvalidMoveException("A posição " + target + " já está ocupada.");
        }

        Piece piece = new Piece(player.getSymbol(), player);
        return new Move(player, List.of(new PlaceAction(target, piece)), target);
    }
}