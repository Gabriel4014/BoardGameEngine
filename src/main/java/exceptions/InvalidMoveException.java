package exceptions;

/**
 * Exceção de domínio lançada quando uma jogada solicitada não é permitida
 * pela regra de posicionamento ou pelo estado atual do tabuleiro.
 */
public class InvalidMoveException extends Exception {

    public InvalidMoveException(String message) {
        super(message);
    }

    public InvalidMoveException(String message, Throwable cause) {
        super(message, cause);
    }
}