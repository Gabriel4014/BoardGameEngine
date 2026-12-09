package config;

import core.Board;
import core.BoardAction.PlaceAction;
import core.Game;
import core.GameView;
import core.Piece;
import core.Player;
import core.Position;
import exceptions.InvalidConfigurationException;
import rules.AlignmentWinCondition;
import rules.DrawCondition;
import rules.EmptyPositionMoveRule;
import rules.GravityMoveRule;
import rules.MoveRule;
import rules.WinCondition;
import turns.TurnManager;
import rules.DiagonalMoveRule;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;
import java.util.function.BiPredicate;

/**
 * Fábrica responsável por traduzir os dados de {@link GameConfig} nos objetos
 * concretos que compõem a partida, validando os parâmetros de cada regra
 * durante a montagem.
 *
 * Ponto central de extensibilidade: para adicionar uma nova regra, implemente
 * a interface correspondente e acrescente uma entrada no mapa abaixo, sem
 * alterar {@link Game}, {@link GameLoader} ou {@link GameConfig}.
 */
public class GameFactory {

    /** Constrói uma regra a partir da sua configuração, validando os parâmetros. */
    @FunctionalInterface
    private interface RuleBuilder<T> {
        T build(GameConfig.RuleConfig config, GameConfig.BoardConfig board) throws InvalidConfigurationException;
    }

    private static final Map<String, RuleBuilder<MoveRule>> MOVE_RULES = Map.of(
            "EMPTY_POSITION", (cfg, board) -> new EmptyPositionMoveRule(),
            "GRAVITY", (cfg, board) -> new GravityMoveRule(),
            "DIAGONAL", (cfg, board) -> new DiagonalMoveRule()
    );

    private static final Map<String, RuleBuilder<WinCondition>> WIN_CONDITIONS = Map.of(
            "ALIGNMENT", GameFactory::buildAlignment
    );

    private static final Map<String, RuleBuilder<DrawCondition>> DRAW_CONDITIONS = Map.of(
            "BOARD_FULL", (cfg, board) -> DrawCondition.boardFull(),
            "NONE", (cfg, board) -> DrawCondition.never()
    );

    private static final Map<String, RuleBuilder<TurnManager.Policy>> TURN_POLICIES = Map.of(
            "ROUND_ROBIN", (cfg, board) -> TurnManager.Policy.roundRobin(),
            "EXTRA_TURN_ON_CAPTURE", (cfg, board) -> TurnManager.Policy.extraTurnOnCapture()
    );

    /**
     * Filtros de casas para a configuração inicial, sobre índices base 0.
     * Uma casa é escura quando linha + coluna é ímpar (convenção das damas).
     */
    private static final Map<String, BiPredicate<Integer, Integer>> SQUARE_FILTERS = Map.of(
            "ALL", (row, col) -> true,
            "DARK", (row, col) -> (row + col) % 2 == 1,
            "LIGHT", (row, col) -> (row + col) % 2 == 0
    );

    public static Game create(GameConfig config, GameView view) throws InvalidConfigurationException {
        GameConfig.BoardConfig boardConfig = config.getBoard();
        GameConfig.RulesConfig rules = config.getRules();

        Board board = new Board(boardConfig.getRows(), boardConfig.getColumns());
        List<Player> players = createPlayers(config.getPlayers());
        applySetup(board, players, config.getSetup());

        MoveRule moveRule = build(MOVE_RULES, "Regra de jogada", rules.getPlacement(), boardConfig);

        if (!moveRule.supportsPlayerCount(players.size())) {
            throw new InvalidConfigurationException(
                    "A regra de jogada escolhida não suporta " + players.size() + " jogadores.");
        }

        WinCondition winCondition = build(WIN_CONDITIONS, "Regra de vitória", rules.getWinCondition(), boardConfig);
        DrawCondition drawCondition = buildOrDefault(DRAW_CONDITIONS, "Condição de empate",
                rules.getDrawCondition(), boardConfig, "BOARD_FULL");
        TurnManager.Policy turnPolicy = buildOrDefault(TURN_POLICIES, "Política de turnos",
                rules.getTurns(), boardConfig, "ROUND_ROBIN");

        TurnManager turnManager = new TurnManager(players, turnPolicy);

        return new Game(config.getGame(), board, turnManager, moveRule, winCondition, drawCondition, view);
    }

    private static <T> T build(Map<String, RuleBuilder<T>> registry,
                               String label,
                               GameConfig.RuleConfig rule,
                               GameConfig.BoardConfig board) throws InvalidConfigurationException {
        if (rule == null || rule.getType() == null || rule.getType().isBlank()) {
            throw new InvalidConfigurationException(label + " ausente ou sem o campo 'type'.");
        }
        RuleBuilder<T> builder = registry.get(rule.getType().trim().toUpperCase(Locale.ROOT));
        if (builder == null) {
            throw new InvalidConfigurationException(label + " '" + rule.getType()
                    + "' não reconhecida. Disponíveis: " + String.join(", ", new TreeSet<>(registry.keySet())) + ".");
        }
        return builder.build(rule, board);
    }

    private static <T> T buildOrDefault(Map<String, RuleBuilder<T>> registry,
                                        String label,
                                        GameConfig.RuleConfig rule,
                                        GameConfig.BoardConfig board,
                                        String defaultType) throws InvalidConfigurationException {
        GameConfig.RuleConfig effective = rule != null ? rule : GameConfig.RuleConfig.of(defaultType);
        return build(registry, label, effective, board);
    }

    private static WinCondition buildAlignment(GameConfig.RuleConfig cfg, GameConfig.BoardConfig board)
            throws InvalidConfigurationException {
        int quantity = cfg.requireInt("quantity");
        if (quantity <= 0) {
            throw new InvalidConfigurationException("Para 'ALIGNMENT', 'quantity' deve ser maior que zero.");
        }
        int maxDimension = Math.max(board.getRows(), board.getColumns());
        if (quantity > maxDimension) {
            throw new InvalidConfigurationException("A quantidade para alinhamento (" + quantity
                    + ") não pode exceder a maior dimensão do tabuleiro (" + maxDimension + ").");
        }
        return new AlignmentWinCondition(quantity);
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

    /**
     * Posiciona as peças da configuração inicial no tabuleiro, validando cada
     * trecho. O bloco 'setup' é opcional.
     */
    private static void applySetup(Board board, List<Player> players, List<GameConfig.SetupEntry> setup)
            throws InvalidConfigurationException {
        if (setup == null) {
            return;
        }

        for (int i = 0; i < setup.size(); i++) {
            GameConfig.SetupEntry entry = setup.get(i);
            String where = "setup[" + (i + 1) + "]";

            if (entry == null) {
                throw new InvalidConfigurationException("O item " + where + " está vazio.");
            }
            if (entry.getPlayer() < 1 || entry.getPlayer() > players.size()) {
                throw new InvalidConfigurationException(where + ": 'player' deve estar entre 1 e "
                        + players.size() + ".");
            }
            if (entry.getRows() == null || entry.getRows().isEmpty()) {
                throw new InvalidConfigurationException(where + ": 'rows' deve listar ao menos uma linha.");
            }

            String squares = entry.getSquares() == null
                    ? "ALL"
                    : entry.getSquares().trim().toUpperCase(Locale.ROOT);
            BiPredicate<Integer, Integer> filter = SQUARE_FILTERS.get(squares);
            if (filter == null) {
                throw new InvalidConfigurationException(where + ": 'squares' '" + entry.getSquares()
                        + "' não reconhecido. Disponíveis: " + String.join(", ", new TreeSet<>(SQUARE_FILTERS.keySet())) + ".");
            }

            Player owner = players.get(entry.getPlayer() - 1);

            for (Integer rowNumber : entry.getRows()) {
                if (rowNumber == null || rowNumber < 1 || rowNumber > board.getRows()) {
                    throw new InvalidConfigurationException(where + ": linha " + rowNumber
                            + " fora do tabuleiro (1 a " + board.getRows() + ").");
                }
                int row = rowNumber - 1;

                for (int col = 0; col < board.getCols(); col++) {
                    if (!filter.test(row, col)) {
                        continue;
                    }
                    Position position = new Position(row, col);
                    if (!board.isPositionEmpty(row, col)) {
                        throw new InvalidConfigurationException(where + ": a posição " + position
                                + " já foi ocupada por outro trecho do setup.");
                    }
                    new PlaceAction(position, new Piece(owner.getSymbol(), owner)).applyTo(board);
                }
            }
        }
    }
}