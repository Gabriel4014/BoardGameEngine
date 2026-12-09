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
 * Peões movem-se 1 casa na diagonal para frente ou capturam 2 casas na diagonal
 * sobre uma peça adversária adjacente. Damas deslizam por qualquer distância
 * na diagonal sobre casas vazias e podem capturar uma peça adversária no
 * caminho diagonal, parando em qualquer casa vazia após a peça capturada.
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
        int absRow = Math.abs(dRow);
        int absCol = Math.abs(dCol);

        if (absRow == 0 || absRow != absCol) {
            throw new InvalidMoveException("Movimento inválido: o deslocamento deve ser na diagonal.");
        }

        int forward = forwardDirection(player);
        List<BoardAction> actions = new ArrayList<>();
        actions.add(new RelocateAction(from, to));

        if (!piece.isKing()) {
            resolveManMove(board, player, from, to, dRow, absRow, forward, actions);
            if (to.getRow() == promotionRow(board, forward)) {
                actions.add(new PromoteAction(to));
            }
        } else {
            resolveKingMove(board, player, from, to, dRow, dCol, absRow, actions);
        }

        return new Move(player, actions, to);
    }

    private static void resolveManMove(Board board,
                                       Player player,
                                       Position from,
                                       Position to,
                                       int dRow,
                                       int absRow,
                                       int forward,
                                       List<BoardAction> actions) throws InvalidMoveException {
        if (absRow == 1) {
            if (dRow != forward) {
                throw new InvalidMoveException("Peões só podem andar para a frente.");
            }
            return;
        }

        if (absRow == 2) {
            if (dRow != 2 * forward) {
                throw new InvalidMoveException("Peões só podem capturar para a frente.");
            }
            int midRow = (from.getRow() + to.getRow()) / 2;
            int midCol = (from.getCol() + to.getCol()) / 2;
            Position captured = new Position(midRow, midCol);
            Piece victim = board.getPositionPiece(midRow, midCol);

            if (victim == null) {
                throw new InvalidMoveException("Não há peça adversária para capturar em " + captured + ".");
            }
            if (player.equals(victim.getOwner())) {
                throw new InvalidMoveException("Não é possível capturar a própria peça em " + captured + ".");
            }
            actions.add(new RemoveAction(captured));
            return;
        }

        throw new InvalidMoveException("Peões só podem andar 1 casa ou capturar em 2 casas na diagonal.");
    }

    private static void resolveKingMove(Board board,
                                        Player player,
                                        Position from,
                                        Position to,
                                        int dRow,
                                        int dCol,
                                        int steps,
                                        List<BoardAction> actions) throws InvalidMoveException {
        int stepR = Integer.signum(dRow);
        int stepC = Integer.signum(dCol);

        Position enemyPos = null;
        int enemyCount = 0;

        for (int i = 1; i < steps; i++) {
            int r = from.getRow() + i * stepR;
            int c = from.getCol() + i * stepC;
            Piece intermediate = board.getPositionPiece(r, c);

            if (intermediate != null) {
                if (player.equals(intermediate.getOwner())) {
                    throw new InvalidMoveException("Há uma peça própria bloqueando o caminho em (" + (r + 1) + ", " + (c + 1) + ").");
                }
                enemyCount++;
                enemyPos = new Position(r, c);
                if (enemyCount > 1) {
                    throw new InvalidMoveException("A dama não pode saltar mais de uma peça adversária no mesmo movimento.");
                }
            }
        }

        if (enemyCount == 1) {
            actions.add(new RemoveAction(enemyPos));
        }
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