package rules;

import core.Board;
import core.Move;
import core.MoveRequest;
import core.Player;
import exceptions.InvalidMoveException;

/**
 * Contrato polimórfico para regras de jogada. A regra valida a entrada do
 * jogador e devolve um {@link Move} com os efeitos sobre o tabuleiro,
 * sem alterá-lo diretamente.
 */
public interface MoveRule {

    /** Tipo de entrada que a regra espera do jogador. */
    enum InputType { COLUMN, CELL, FROM_TO }

    InputType inputType();

    Move resolve(Board board, Player player, MoveRequest request) throws InvalidMoveException;

    /** Indica se a regra funciona com a quantidade de jogadores configurada. */
    default boolean supportsPlayerCount(int count) {
        return true;
    }
}