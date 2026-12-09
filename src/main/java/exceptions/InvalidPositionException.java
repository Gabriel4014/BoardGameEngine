package exceptions;

/**
 * Exceção especializada de jogada inválida lançada quando uma coordenada
 * está fora dos limites do tabuleiro ou é inválida para a operação solicitada.
 */
public class InvalidPositionException extends InvalidMoveException {

    public InvalidPositionException(String message) {
        super(message);
    }

    public InvalidPositionException(String message, Throwable cause) {
        super(message, cause);
    }
}