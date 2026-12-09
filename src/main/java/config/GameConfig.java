package config;

import java.util.List;

/**
 * Representa a estrutura completa de configuração de um jogo carregada do JSON.
 * Serve como modelo de dados validado antes da instanciação da partida pela {@link GameFactory}.
 */
public class GameConfig {

    private String game;
    private BoardConfig board;
    private PlayersConfig players;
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

    public RulesConfig getRules() {
        return rules;
    }

    public void setRules(RulesConfig rules) {
        this.rules = rules;
    }

    /**
     * Configuração das dimensões do tabuleiro.
     */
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

    /**
     * Configuração dos jogadores e seus respectivos símbolos.
     */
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
     * Configuração geral das regras da partida.
     */
    public static class RulesConfig {
        private String placement;
        private WinConditionConfig winCondition;

        public String getPlacement() {
            return placement;
        }

        public void setPlacement(String placement) {
            this.placement = placement;
        }

        public WinConditionConfig getWinCondition() {
            return winCondition;
        }

        public void setWinCondition(WinConditionConfig winCondition) {
            this.winCondition = winCondition;
        }
    }

    /**
     * Configuração específica da condição de vitória.
     */
    public static class WinConditionConfig {
        private String type;
        private int quantity;

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }
    }
}