package core;

import rules.MoveRule;

/**
 * Contrato de interação com o usuário. O {@link Game} descreve o que aconteceu
 * e o que precisa saber; a implementação decide como mostrar e como perguntar
 * (terminal, interface gráfica, testes...).
 */
public interface GameView {

    void showGameStart(String gameName);

    void showBoard(Board board);

    void showTurn(int turnNumber, Player player);

    void showVictory(Player winner);

    void showDraw();

    void showError(String message);

    /** Pergunta ao jogador a jogada, no formato exigido pelo tipo de entrada da regra. */
    MoveRequest askMove(Board board, MoveRule.InputType inputType);
}