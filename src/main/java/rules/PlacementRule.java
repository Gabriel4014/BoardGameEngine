package rules;

import core.Board;
import core.Position;
import exceptions.InvalidMoveException;

/**
 *
 * Cada jogo pode ter uma forma diferente de posicionar peças
 * (ex: "EMPTY_POSITION" no jogo da velha, onde o jogador escolhe
 * livremente linha e coluna; "GRAVITY" no Connect Four, onde o
 * jogador só escolhe a coluna e a peça "cai" até a posição livre
 * mais baixa). A Engine trabalha apenas com esta abstração.
 */
public interface PlacementRule {

    /**
     * Indica se esta regra precisa que o jogador informe a linha,
     * ou se a linha é resolvida automaticamente (ex: gravidade).
     */
    boolean requiresRowInput();

    /**
     * Resolve a posição final de uma jogada a partir da entrada bruta
     * do jogador. Quando requiresRowInput() é false, o valor de row
     * é ignorado.
     *
     * @throws InvalidMoveException se a jogada não for permitida
     */
    Position resolveMove(Board board, int row, int col) throws InvalidMoveException;
}
