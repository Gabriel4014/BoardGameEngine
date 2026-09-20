package config;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import exceptions.InvalidConfigurationException;

import java.io.FileReader;
import java.io.IOException;
//esse acaba sendo, de fato, o "tradutor" responsavel por validar oq tava no oq tava no dicionario,
//Toda a validação fica concentrada aqui: se o arquivo não existir, estiver
//mal formado, tiver campos faltando, valores fora do domínio (ex: linhas
//negativas) ou referenciar uma regra que a Engine não conhece, eh aqui que
//isso eh detectado e mostrado numa mensagem legivel fofinha

public class GameLoader {

    private final Gson gson = new Gson();

    public GameConfig load(String path) throws InvalidConfigurationException {
        GameConfig config;

        try (FileReader reader = new FileReader(path)) {
            config = gson.fromJson(reader, GameConfig.class);
        } catch (IOException e) {
            throw new InvalidConfigurationException("Não foi possível ler o arquivo de configuração: " + path);
        } catch (JsonSyntaxException e) {
            throw new InvalidConfigurationException("O arquivo de configuração está mal formado: " + path);
        }

        if (config == null) {
            throw new InvalidConfigurationException("O arquivo de configuração está vazio: " + path);
        }

        validate(config);
        return config;
    }

    private void validate(GameConfig config) throws InvalidConfigurationException {
        if (isBlank(config.getGame())) {
            fail("O campo 'game' é obrigatório.");
        }

        validateBoard(config.getBoard());
        validatePlayers(config.getPlayers());
        validateRules(config.getRules());
    }

    private void validateBoard(GameConfig.BoardConfig board) throws InvalidConfigurationException {
        if (board == null) {
            fail("A configuração de tabuleiro ('board') é obrigatória.");
        }
        if (board.getRows() <= 0 || board.getColumns() <= 0) {
            fail("O tabuleiro deve ter 'rows' e 'columns' maiores que zero.");
        }
    }

    private void validatePlayers(GameConfig.PlayersConfig players) throws InvalidConfigurationException {
        if (players == null) {
            fail("A configuração de jogadores ('players') é obrigatória.");
        }
        if (players.getCount() < 2) {
            fail("São necessários ao menos 2 jogadores.");
        }
        if (players.getSymbols() == null || players.getSymbols().size() != players.getCount()) {
            fail("A quantidade de símbolos ('symbols') deve ser igual à quantidade de jogadores ('count').");
        }
        for (String symbol : players.getSymbols()) {
            if (isBlank(symbol)) {
                fail("Um dos símbolos de jogador está vazio.");
            }
        }
    }

    private void validateRules(GameConfig.RulesConfig rules) throws InvalidConfigurationException {
        if (rules == null) {
            fail("A configuração de regras ('rules') é obrigatória.");
        }
        if (isBlank(rules.getPlacement())) {
            fail("O campo 'rules.placement' é obrigatório.");
        }
        if (!GameFactory.isPlacementRuleKnown(rules.getPlacement())) {
            fail("Regra de posicionamento '" + rules.getPlacement() + "' não reconhecida.");
        }

        GameConfig.WinConditionConfig winCondition = rules.getWinCondition();
        if (winCondition == null || isBlank(winCondition.getType())) {
            fail("O campo 'rules.winCondition.type' é obrigatório.");
        }
        if (!GameFactory.isWinConditionKnown(winCondition.getType())) {
            fail("Regra de vitória '" + winCondition.getType() + "' não reconhecida.");
        }
        if (winCondition.getQuantity() <= 0) {
            fail("'rules.winCondition.quantity' deve ser maior que zero.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private void fail(String message) throws InvalidConfigurationException {
        throw new InvalidConfigurationException(message);
    }
}
