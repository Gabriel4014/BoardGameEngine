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
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Fábrica responsável por traduzir os dados validados de {@link GameConfig}
 * nos objetos concretos que compõem a partida ({@link Board}, {@link Player},
 * {@link TurnManager}, {@link PlacementRule} e {@link WinCondition}).
 *
 * Ponto central de extensibilidade: para adicionar uma nova regra ou condição
 * de vitória, basta implementar a interface correspondente e registrar a nova
 * entrada nos mapas abaixo, sem alterar {@link Game} ou o núcleo da Engine.
 */
public class GameFactory {

    /**
     * Registro central das regras de posicionamento suportadas pela Engine.
     */
    private static final Map<String, Supplier<PlacementRule>> PLACEMENT_RULES = Map.of(
            "EMPTY_POSITION", EmptyPositionPlacementRule::new,
            "GRAVITY", GravityPlacementRule::new
    );

    /**
     * Registro central das condições de vitória suportadas pela Engine.
     */
    private static final Map<String, Function<GameConfig.WinConditionConfig, WinCondition>> WIN_CONDITIONS = Map.of(
            "ALIGNMENT", cfg -> new AlignmentWinCondition(cfg.getQuantity())
    );

    public static boolean isPlacementRuleKnown(String type) {
        return type != null && !type.isBlank() && PLACEMENT_RULES.containsKey(normalize(type));
    }

    public static boolean isWinConditionKnown(String type) {
        return type != null && !type.isBlank() && WIN_CONDITIONS.containsKey(normalize(type));
    }

    public static Game create(GameConfig config, Scanner scanner) {
        Board board = new Board(config.getBoard().getRows(), config.getBoard().getColumns());
        List<Player> players = createPlayers(config.getPlayers());
        TurnManager turnManager = new TurnManager(players);

        PlacementRule placementRule = createPlacementRule(config.getRules().getPlacement());
        WinCondition winCondition = createWinCondition(config.getRules().getWinCondition());

        return new Game(config.getGame(), board, players, turnManager, placementRule, winCondition, scanner);
    }

    private static List<Player> createPlayers(GameConfig.PlayersConfig config) {
        List<Player> players = new ArrayList<>();
        List<String> symbols = config.getSymbols();

        for (int i = 0; i < config.getCount(); i++) {
            char symbol = symbols.get(i).trim().charAt(0);
            players.add(new Player("Jogador " + (i + 1), i + 1, symbol));
        }

        return players;
    }

    private static PlacementRule createPlacementRule(String type) {
        Supplier<PlacementRule> supplier = PLACEMENT_RULES.get(normalize(type));
        if (supplier == null) {
            throw new IllegalStateException("Regra de posicionamento desconhecida: " + type);
        }
        return supplier.get();
    }

    private static WinCondition createWinCondition(GameConfig.WinConditionConfig config) {
        Function<GameConfig.WinConditionConfig, WinCondition> factory = WIN_CONDITIONS.get(normalize(config.getType()));
        if (factory == null) {
            throw new IllegalStateException("Condição de vitória desconhecida: " + config.getType());
        }
        return factory.apply(config);
    }

    private static String normalize(String value) {
        return value.trim().toUpperCase(Locale.ROOT);
    }
}