package exceptions;

/**
 * Especialização de InvalidMoveException para o caso específico de
 * uma posição (linha/coluna) estar fora dos limites do tabuleiro.
 */
public class InvalidPositionException extends InvalidMoveException {

    public InvalidPositionException(String message) {
        super(message);
    }
}
