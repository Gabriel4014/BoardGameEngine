package config;

import java.util.List;
//Os nomes dos campos batem com as chaves do JSON de propósito
//assim, a classe serve basicamente como o nosso dicionário de dados, analogamente à um dicionário, n faz nada sozinha
//na prática qm acaba validando msm é o GameLoader.

public class GameConfig {

    private String game;
    private BoardConfig board;
    private PlayersConfig players;
    private RulesConfig rules;

    public String getGame() {
        return game;
    }

    public BoardConfig getBoard() {
        return board;
    }

    public PlayersConfig getPlayers() {
        return players;
    }

    public RulesConfig getRules() {
        return rules;
    }

    public static class BoardConfig {
        private int rows;
        private int columns;

        public int getRows() {
            return rows;
        }

        public int getColumns() {
            return columns;
        }
    }

    public static class PlayersConfig {
        private int count;
        private List<String> symbols;

        public int getCount() {
            return count;
        }

        public List<String> getSymbols() {
            return symbols;
        }
    }

    public static class RulesConfig {
        private String placement;
        private WinConditionConfig winCondition;

        public String getPlacement() {
            return placement;
        }

        public WinConditionConfig getWinCondition() {
            return winCondition;
        }
    }

    public static class WinConditionConfig {
        private String type;
        private int quantity;

        public String getType() {
            return type;
        }

        public int getQuantity() {
            return quantity;
        }
    }
}
