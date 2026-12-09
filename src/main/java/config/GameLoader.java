package config;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import exceptions.InvalidConfigurationException;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Responsável por ler o arquivo JSON em UTF-8, desserializar via Gson
 * e validar todas as restrições estruturais e semânticas antes de criar o jogo.
 */
public class GameLoader {

    private final Gson gson = new Gson();

    /**
     * Carrega e valida um arquivo de configuração JSON.
     *
     * @param configPath caminho para o arquivo {@code .json}
     * @return instância válida de {@link GameConfig}
     * @throws InvalidConfigurationException se o arquivo não existir, for inválido ou violar alguma regra
     */
    public GameConfig load(Path configPath) throws InvalidConfigurationException {
        if (configPath == null) {
            throw new InvalidConfigurationException("O caminho do arquivo de configuração não pode ser nulo.");
        }
        if (!Files.exists(configPath) || !Files.isRegularFile(configPath)) {
            throw new InvalidConfigurationException("Arquivo de configuração não encontrado: " + configPath);
        }

        GameConfig config;
        try (BufferedReader reader = Files.newBufferedReader(configPath, StandardCharsets.UTF_8)) {
            config = gson.fromJson(reader, GameConfig.class);
        } catch (JsonSyntaxException e) {
            throw new InvalidConfigurationException("JSON malformado em '" + configPath.getFileName() + "': verifique a sintaxe.");
        } catch (IOException e) {
            throw new InvalidConfigurationException("Falha ao ler o arquivo '" + configPath.getFileName() + "'.");
        }

        validate(config);
        return config;
    }

    private void validate(GameConfig config) throws InvalidConfigurationException {
        if (config == null) {
            throw new InvalidConfigurationException("O conteúdo do JSON está vazio ou inválido.");
        }

        if (config.getGame() == null || config.getGame().isBlank()) {
            throw new InvalidConfigurationException("O campo 'game' é obrigatório e não pode estar vazio.");
        }

        validateBoard(config.getBoard());
        validatePlayers(config.getPlayers());
        validateRules(config.getRules(), config.getBoard());
    }

    private void validateBoard(GameConfig.BoardConfig board) throws InvalidConfigurationException {
        if (board == null) {
            throw new InvalidConfigurationException("O bloco 'board' é obrigatório.");
        }
        if (board.getRows() <= 0 || board.getColumns() <= 0) {
            throw new InvalidConfigurationException("As dimensões do tabuleiro ('rows' e 'columns') devem ser maiores que zero.");
        }
    }

    private void validatePlayers(GameConfig.PlayersConfig players) throws InvalidConfigurationException {
        if (players == null) {
            throw new InvalidConfigurationException("O bloco 'players' é obrigatório.");
        }
        if (players.getCount() < 2) {
            throw new InvalidConfigurationException("A quantidade de jogadores ('players.count') deve ser pelo menos 2.");
        }

        List<String> symbols = players.getSymbols();
        if (symbols == null || symbols.size() < players.getCount()) {
            throw new InvalidConfigurationException("A lista 'players.symbols' deve conter ao menos " + players.getCount() + " símbolos.");
        }

        Set<Character> usedSymbols = new HashSet<>();
        for (int i = 0; i < players.getCount(); i++) {
            String rawSymbol = symbols.get(i);
            if (rawSymbol == null || rawSymbol.isBlank()) {
                throw new InvalidConfigurationException("O símbolo do jogador " + (i + 1) + " não pode ser vazio.");
            }
            String trimmed = rawSymbol.trim();
            if (trimmed.length() != 1) {
                throw new InvalidConfigurationException("O símbolo do jogador " + (i + 1) + " deve ser um único caractere válido.");
            }
            char symbol = trimmed.charAt(0);
            if (!usedSymbols.add(symbol)) {
                throw new InvalidConfigurationException("Os símbolos dos jogadores devem ser únicos; repetição encontrada: '" + symbol + "'.");
            }
        }
    }

    private void validateRules(GameConfig.RulesConfig rules, GameConfig.BoardConfig board) throws InvalidConfigurationException {
        if (rules == null) {
            throw new InvalidConfigurationException("O bloco 'rules' é obrigatório.");
        }

        String placement = rules.getPlacement();
        if (!GameFactory.isPlacementRuleKnown(placement)) {
            throw new InvalidConfigurationException("Regra de posicionamento desconhecida ou ausente: '" + placement + "'.");
        }

        GameConfig.WinConditionConfig winCondition = rules.getWinCondition();
        if (winCondition == null || !GameFactory.isWinConditionKnown(winCondition.getType())) {
            String type = winCondition == null ? "null" : winCondition.getType();
            throw new InvalidConfigurationException("Condição de vitória desconhecida ou ausente: '" + type + "'.");
        }

        String normalizedWinType = winCondition.getType().trim().toUpperCase(Locale.ROOT);
        if ("ALIGNMENT".equals(normalizedWinType)) {
            int quantity = winCondition.getQuantity();
            if (quantity <= 0) {
                throw new InvalidConfigurationException("Para 'ALIGNMENT', 'winCondition.quantity' deve ser maior que zero.");
            }
            int maxDimension = Math.max(board.getRows(), board.getColumns());
            if (quantity > maxDimension) {
                throw new InvalidConfigurationException(
                        "A quantidade para alinhamento (" + quantity + ") não pode exceder a maior dimensão do tabuleiro (" + maxDimension + ")."
                );
            }
        }
    }
}