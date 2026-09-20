package exceptions;

/**
 * Lançada quando um jogador tenta realizar uma jogada que
 * viola as regras de posicionamento do jogo (ex: posição já ocupada,
 * coluna cheia em um jogo com gravidade, etc.).
 */
public class InvalidMoveException extends Exception {

    public InvalidMoveException(String message) {
        super(message);
    }
}
