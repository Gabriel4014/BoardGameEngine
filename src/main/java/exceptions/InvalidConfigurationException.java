package exceptions;

/**
 * Exceção lançada quando o arquivo de configuração do jogo é inexistente,
 * possui sintaxe JSON inválida ou viola regras estruturais/semânticas da Engine.
 */
public class InvalidConfigurationException extends Exception {

    public InvalidConfigurationException(String message) {
        super(message);
    }

    public InvalidConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }
}