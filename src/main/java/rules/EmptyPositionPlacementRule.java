package rules;

import core.Board;
import core.Position;
import exceptions.InvalidMoveException;
import exceptions.InvalidPositionException;

/**
 * Regra de posicionamento livre em posição vazia (padrão de jogos como Jogo da Velha).
 * O jogador informa linha e coluna e a peça é posicionada diretamente se a casa
 * estiver dentro dos limites do tabuleiro e sem nenhuma peça.
 */
public class EmptyPositionPlacementRule implements PlacementRule {

    @Override
    public boolean requiresRowInput() {
        return true;
    }

    @Override
    public Position resolveMove(Board board, int row, int col) throws InvalidMoveException {
        // Verifica se as coordenadas (base 0) pertencem ao tabuleiro
        if (!board.isValidPosition(row, col)) {
            throw new InvalidPositionException(
                    "Posição (" + (row + 1) + ", " + (col + 1) + ") está fora do tabuleiro.");
        }

        // Impede sobrescrever uma casa já ocupada por outra peça
        if (!board.isPositionEmpty(row, col)) {
            throw new InvalidMoveException(
                    "A posição (" + (row + 1) + ", " + (col + 1) + ") já está ocupada.");
        }

        return new Position(row, col);
    }
}