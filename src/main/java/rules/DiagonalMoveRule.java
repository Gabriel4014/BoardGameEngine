package rules;

import core.Board;
import core.BoardAction;
import core.BoardAction.PromoteAction;
import core.BoardAction.RelocateAction;
import core.BoardAction.RemoveAction;
import core.Move;
import core.MoveRequest;
import core.Piece;
import core.Player;
import core.Position;
import exceptions.InvalidMoveException;
import exceptions.InvalidPositionException;

import java.util.ArrayList;
import java.util.List;

/**
 * Regra de movimentação diagonal (ex.: Damas), para dois jogadores.
 *
 * O jogador 1 avança para as linhas de maior índice e o jogador 2 para as de
 * menor índice. Peões andam uma casa para a frente; damas andam uma casa em
 * qualquer diagonal. Qualquer peça pode capturar saltando uma peça adversária
 * adjacente. A captura é opcional e o salto é de uma peça por jogada.
 * O peão que alcança a última linha é promovido a dama.
 */
public class DiagonalMoveRule implements MoveRule {

    @Override
    public InputType inputType() {
        return InputType.FROM_TO;
    }

    @Override
    public boolean supportsPlayerCount(int count) {
        return count == 2;
    }

    @Override
    public Move resolve(Board board, Player player, MoveRequest request) throws InvalidMoveException {
        Position from = request.from();
        Position to = request.to();
        if (from == null || to == null) {
            throw new IllegalArgumentException("A regra DIAGONAL exige origem e destino.");
        }

        requireInside(board, from);
        requireInside(board, to);

        Piece piece = board.getPositionPiece(from.getRow(), from.getCol());
        if (piece == null) {
            throw new InvalidMoveException("Não há peça em " + from + ".");
        }
        if (!player.equals(piece.getOwner())) {
            throw new InvalidMoveException("A peça em " + from + " não pertence a você.");
        }
        if (!board.isPositionEmpty(to.getRow(), to.getCol())) {
            throw new InvalidMoveException("A posição " + to + " já está ocupada.");
        }

        int dRow = to.getRow() - from.getRow();
        int dCol = to.getCol() - from.getCol();
        int forward = forwardDirection(player);

        List<BoardAction> actions = new ArrayList<>();
        actions.add(new RelocateAction(from, to));

        if (Math.abs(dRow) == 1 && Math.abs(dCol) == 1) {
            if (!piece.isKing() && dRow != forward) {
                throw new InvalidMoveException("Peões só podem andar para a frente.");
            }
        } else if (Math.abs(dRow) == 2 && Math.abs(dCol) == 2) {
            Position captured = new Position(from.getRow() + dRow / 2, from.getCol() + dCol / 2);
            Piece victim = board.getPositionPiece(captured.getRow(), captured.getCol());
            if (victim == null) {
                throw new InvalidMoveException("Não há peça adversária para capturar em " + captured + ".");
            }
            if (player.equals(victim.getOwner())) {
                throw new InvalidMoveException("Não é possível capturar a própria peça em " + captured + ".");
            }
            actions.add(new RemoveAction(captured));
        } else {
            throw new InvalidMoveException(
                    "Movimento inválido: ande 1 casa na diagonal, ou 2 casas para capturar uma peça.");
        }

        if (!piece.isKing() && to.getRow() == promotionRow(board, forward)) {
            actions.add(new PromoteAction(to));
        }

        return new Move(player, actions, to);
    }

    private static void requireInside(Board board, Position position) throws InvalidPositionException {
        if (!board.isValidPosition(position.getRow(), position.getCol())) {
            throw new InvalidPositionException("Posição " + position + " está fora do tabuleiro.");
        }
    }

    private static int forwardDirection(Player player) {
        return player.getId() == 1 ? 1 : -1;
    }

    private static int promotionRow(Board board, int forward) {
        return forward == 1 ? board.getRows() - 1 : 0;
    }
}