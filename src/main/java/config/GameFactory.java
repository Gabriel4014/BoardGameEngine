package config;

import core.Board;
import core.Game;
import core.Player;
import rules.AlignmentWinCondition;
import rules.EmptyPositionPlacementRule;
import rules.GravityPlacementRule;
import rules.PlacementRule;
import rules.WinCondition;
import turns.TurnManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * aq é o nosso bob construtor, nosso cozinheiro, q vai montar esse programa maravilhoso :)
 *
 * Este é o único lugar da Engine que conhece os NOMES usados no JSON
 * ("EMPTY_POSITION", "GRAVITY", "ALIGNMENT", ...) e sabe para qual classe
 * concreta cada nome aponta. Adicionar uma nova regra é: criar a classe
 * (implementando PlacementRule ou WinCondition) e acrescentar uma linha
 * aqui — nenhuma outra classe da Engine precisa mudar.
 *
 * a ramificação aqui é por TIPO DE REGRA, não por NOME DE JOGO:
 */
public class GameFactory {

    private static final Set<String> KNOWN_PLACEMENT_RULES = Set.of("EMPTY_POSITION", "GRAVITY");
    private static final Set<String> KNOWN_WIN_CONDITIONS = Set.of("ALIGNMENT");

    public static boolean isPlacementRuleKnown(String type) {
        return type != null && KNOWN_PLACEMENT_RULES.contains(type);
    }

    public static boolean isWinConditionKnown(String type) {
        return type != null && KNOWN_WIN_CONDITIONS.contains(type);
    }

    public static Game create(GameConfig config) {
        Board board = new Board(config.getBoard().getRows(), config.getBoard().getColumns());
        List<Player> players = createPlayers(config.getPlayers());
        TurnManager turnManager = new TurnManager(players);

        PlacementRule placementRule = createPlacementRule(config.getRules().getPlacement());
        WinCondition winCondition = createWinCondition(config.getRules().getWinCondition());

        return new Game(config.getGame(), board, players, turnManager, placementRule, winCondition);
    }

    private static List<Player> createPlayers(GameConfig.PlayersConfig config) {
        List<Player> players = new ArrayList<>();
        List<String> symbols = config.getSymbols();

        for (int i = 0; i < config.getCount(); i++) {
            char symbol = symbols.get(i).charAt(0);
            players.add(new Player("Jogador " + (i + 1), i + 1, symbol));
        }

        return players;
    }

    private static PlacementRule createPlacementRule(String type) {
        return switch (type) {
            case "EMPTY_POSITION" -> new EmptyPositionPlacementRule();
            case "GRAVITY" -> new GravityPlacementRule();
            default -> throw new IllegalStateException("Regra de posicionamento desconhecida: " + type);
        };
    }

    private static WinCondition createWinCondition(GameConfig.WinConditionConfig config) {
        return switch (config.getType()) {
            case "ALIGNMENT" -> new AlignmentWinCondition(config.getQuantity());
            default -> throw new IllegalStateException("Condição de vitória desconhecida: " + config.getType());
        };
    }
}
