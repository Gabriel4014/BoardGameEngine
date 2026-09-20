package exceptions;

/**
 * Lançada quando um arquivo de configuração de jogo é inválido:
 * campos ausentes, valores fora do domínio (ex: linhas/colunas negativas)
 * ou referências a regras que a Engine não conhece.
 */
public class InvalidConfigurationException extends Exception {

    public InvalidConfigurationException(String message) {
        super(message);
    }

    public InvalidConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }
}
