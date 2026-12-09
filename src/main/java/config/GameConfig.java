package config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import exceptions.InvalidConfigurationException;

import java.math.BigDecimal;
import java.util.List;

/**
 * Representa a estrutura completa de configuração de um jogo carregada do JSON.
 * Serve como modelo de dados para a montagem da partida pela {@link GameFactory}.
 */
public class GameConfig {

    private String game;
    private BoardConfig board;
    private PlayersConfig players;
    private List<SetupEntry> setup;
    private RulesConfig rules;

    public String getGame() {
        return game;
    }

    public void setGame(String game) {
        this.game = game;
    }

    public BoardConfig getBoard() {
        return board;
    }

    public void setBoard(BoardConfig board) {
        this.board = board;
    }

    public PlayersConfig getPlayers() {
        return players;
    }

    public void setPlayers(PlayersConfig players) {
        this.players = players;
    }

    public List<SetupEntry> getSetup() {
        return setup;
    }

    public void setSetup(List<SetupEntry> setup) {
        this.setup = setup;
    }

    public RulesConfig getRules() {
        return rules;
    }

    public void setRules(RulesConfig rules) {
        this.rules = rules;
    }

    /** Configuração das dimensões do tabuleiro. */
    public static class BoardConfig {
        private int rows;
        private int columns;

        public int getRows() {
            return rows;
        }

        public void setRows(int rows) {
            this.rows = rows;
        }

        public int getColumns() {
            return columns;
        }

        public void setColumns(int columns) {
            this.columns = columns;
        }
    }

    /** Configuração dos jogadores e seus respectivos símbolos. */
    public static class PlayersConfig {
        private int count;
        private List<String> symbols;

        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }

        public List<String> getSymbols() {
            return symbols;
        }

        public void setSymbols(List<String> symbols) {
            this.symbols = symbols;
        }
    }

    /**
     * Trecho da configuração inicial: preenche as linhas indicadas com peças de
     * um jogador, ocupando todas as casas ou apenas as claras/escuras.
     */
    public static class SetupEntry {
        private int player;
        private List<Integer> rows;
        private String squares;

        public int getPlayer() {
            return player;
        }

        public void setPlayer(int player) {
            this.player = player;
        }

        public List<Integer> getRows() {
            return rows;
        }

        public void setRows(List<Integer> rows) {
            this.rows = rows;
        }

        public String getSquares() {
            return squares;
        }

        public void setSquares(String squares) {
            this.squares = squares;
        }
    }

    /** Configuração geral das regras da partida. */
    public static class RulesConfig {
        private RuleConfig placement;
        private RuleConfig winCondition;
        private RuleConfig drawCondition;
        private RuleConfig turns;

        public RuleConfig getPlacement() {
            return placement;
        }

        public void setPlacement(RuleConfig placement) {
            this.placement = placement;
        }

        public RuleConfig getWinCondition() {
            return winCondition;
        }

        public void setWinCondition(RuleConfig winCondition) {
            this.winCondition = winCondition;
        }

        public RuleConfig getDrawCondition() {
            return drawCondition;
        }

        public void setDrawCondition(RuleConfig drawCondition) {
            this.drawCondition = drawCondition;
        }

        public RuleConfig getTurns() {
            return turns;
        }

        public void setTurns(RuleConfig turns) {
            this.turns = turns;
        }
    }

    /**
     * Configuração genérica de uma regra: o identificador ({@code type}) e os
     * demais parâmetros do JSON, interpretados pela própria regra.
     * Aceita a forma curta ({@code "GRAVITY"}) e a forma objeto
     * ({@code {"type": "ALIGNMENT", "quantity": 4}}).
     */
    public static final class RuleConfig {

        private final String type;
        private final JsonObject params;

        private RuleConfig(String type, JsonObject params) {
            this.type = type;
            this.params = params;
        }

        /** Cria uma configuração sem parâmetros, usada para os valores padrão. */
        public static RuleConfig of(String type) {
            return new RuleConfig(type, new JsonObject());
        }

        public static RuleConfig fromJson(JsonElement element) {
            if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
                return new RuleConfig(element.getAsString(), new JsonObject());
            }
            if (element.isJsonObject()) {
                JsonObject obj = element.getAsJsonObject();
                JsonElement typeElement = obj.get("type");
                String type = null;
                if (typeElement != null && !typeElement.isJsonNull()) {
                    if (!typeElement.isJsonPrimitive() || !typeElement.getAsJsonPrimitive().isString()) {
                        throw new JsonParseException("O campo 'type' de uma regra deve ser um texto.");
                    }
                    type = typeElement.getAsString();
                }
                return new RuleConfig(type, obj);
            }
            throw new JsonParseException("Uma regra deve ser um texto ou um objeto.");
        }

        public String getType() {
            return type;
        }

        /** Lê um parâmetro inteiro obrigatório da regra. */
        public int requireInt(String key) throws InvalidConfigurationException {
            JsonElement element = params.get(key);
            if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
                throw new InvalidConfigurationException(
                        "A regra '" + type + "' exige o parâmetro numérico '" + key + "'.");
            }
            try {
                return new BigDecimal(element.getAsString()).intValueExact();
            } catch (ArithmeticException | NumberFormatException e) {
                throw new InvalidConfigurationException(
                        "O parâmetro '" + key + "' da regra '" + type + "' deve ser um número inteiro.");
            }
        }
    }
}