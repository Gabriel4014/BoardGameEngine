package ui;

import config.GameConfig;
import config.GameFactory;
import config.GameLoader;
import core.Board;
import core.Game;
import core.GameView;
import core.MoveRequest;
import core.Piece;
import core.Player;
import core.Position;
import exceptions.InvalidConfigurationException;
import rules.MoveRule;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

public class BoardGameFrame extends JFrame implements GameView {

    private static final class GameRestartedException extends RuntimeException {
    }

    private final JComboBox<String> gameSelector = new JComboBox<>();
    private final JButton startButton = new JButton("Iniciar / Reiniciar");
    private final JButton reloadButton = new JButton("Atualizar lista");
    private final JLabel statusLabel = new JLabel("Selecione um jogo para iniciar.");
    private final JPanel boardPanel = new JPanel();

    private JButton[][] cellButtons;
    private Board currentBoard;
    private MoveRule.InputType currentInputType;
    private Position pendingFrom;
    private CompletableFuture<MoveRequest> pendingMoveFuture;

    public BoardGameFrame() {
        super("Board Game Engine");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(580, 660);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        boardPanel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                if (cellButtons != null && currentBoard != null) {
                    refreshBoard(currentBoard);
                }
            }
        });

        add(buildTopBar(), BorderLayout.NORTH);
        add(boardPanel, BorderLayout.CENTER);
        add(buildBottomBar(), BorderLayout.SOUTH);

        loadGamesList();
        if (gameSelector.getItemCount() > 0) {
            startSelectedGame();
        }
    }

    private JPanel buildTopBar() {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        topPanel.setBorder(BorderFactory.createEmptyBorder(6, 10, 0, 10));

        reloadButton.addActionListener(e -> loadGamesList());
        startButton.addActionListener(e -> startSelectedGame());

        topPanel.add(new JLabel("Jogo:"));
        topPanel.add(gameSelector);
        topPanel.add(startButton);
        topPanel.add(reloadButton);
        return topPanel;
    }

    private JPanel buildBottomBar() {
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 10, 12));
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        bottomPanel.add(statusLabel, BorderLayout.CENTER);
        return bottomPanel;
    }

    private void loadGamesList() {
        gameSelector.removeAllItems();
        Path gamesDir = Paths.get("games");

        if (!Files.exists(gamesDir) || !Files.isDirectory(gamesDir)) {
            statusLabel.setText("Diretório 'games' não encontrado.");
            return;
        }

        try (Stream<Path> stream = Files.list(gamesDir)) {
            List<String> jsonFiles = stream
                    .filter(Files::isRegularFile)
                    .map(p -> p.getFileName().toString())
                    .filter(name -> name.toLowerCase(Locale.ROOT).endsWith(".json"))
                    .sorted()
                    .toList();

            for (String fileName : jsonFiles) {
                gameSelector.addItem(fileName);
            }

            if (jsonFiles.isEmpty()) {
                statusLabel.setText("Nenhum arquivo .json encontrado em 'games/'.");
            }
        } catch (Exception ex) {
            statusLabel.setText("Erro ao listar jogos: " + ex.getMessage());
        }
    }

    private void cancelPendingMove() {
        CompletableFuture<MoveRequest> future = this.pendingMoveFuture;
        this.pendingMoveFuture = null;
        this.pendingFrom = null;
        if (future != null && !future.isDone()) {
            future.cancel(true);
        }
    }

    private void startSelectedGame() {
        cancelPendingMove();

        Object selected = gameSelector.getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Nenhum arquivo JSON selecionado.");
            return;
        }

        Path configPath = Paths.get("games").resolve(selected.toString());

        try {
            GameLoader loader = new GameLoader();
            GameConfig config = loader.load(configPath);
            Game game = GameFactory.create(config, this);

            Thread gameThread = new Thread(() -> {
                try {
                    game.run();
                } catch (GameRestartedException ignored) {
                    // Encerramento intencional ao reiniciar ou trocar de jogo
                }
            }, "GameEngine-Thread");
            gameThread.setDaemon(true);
            gameThread.setUncaughtExceptionHandler((t, e) -> {
                if (!(e instanceof GameRestartedException)) {
                    e.printStackTrace();
                }
            });
            gameThread.start();
        } catch (InvalidConfigurationException ex) {
            boardPanel.removeAll();
            boardPanel.revalidate();
            boardPanel.repaint();
            statusLabel.setText("Erro de configuração: " + ex.getMessage());
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Erro de Configuração",
                    JOptionPane.ERROR_MESSAGE
            );
        } catch (Exception ex) {
            statusLabel.setText("Erro ao iniciar partida: " + ex.getMessage());
        }
    }

    private void buildGridIfNeeded(Board board) {
        int rows = board.getRows();
        int cols = board.getCols();

        if (cellButtons != null && cellButtons.length == rows && cellButtons[0].length == cols) {
            return;
        }

        boardPanel.removeAll();
        boardPanel.setLayout(new GridLayout(rows, cols, 2, 2));
        boardPanel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        cellButtons = new JButton[rows][cols];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                final int row = r;
                final int col = c;

                JButton btn = new JButton("");
                btn.setMargin(new Insets(0, 0, 0, 0));
                btn.setFocusPainted(false);
                btn.setOpaque(true);
                btn.addActionListener(e -> onCellClicked(row, col));

                cellButtons[r][c] = btn;
                boardPanel.add(btn);
            }
        }

        boardPanel.revalidate();
        boardPanel.repaint();
    }

    private void onCellClicked(int row, int col) {
        if (pendingMoveFuture == null || pendingMoveFuture.isDone() || currentInputType == null) {
            return;
        }

        switch (currentInputType) {
            case COLUMN -> {
                CompletableFuture<MoveRequest> future = pendingMoveFuture;
                pendingMoveFuture = null;
                future.complete(MoveRequest.ofColumn(col));
            }
            case FROM_TO -> {
                if (pendingFrom == null) {
                    pendingFrom = new Position(row, col);
                    statusLabel.setText("Origem em (" + (row + 1) + ", " + (col + 1) + ") — clique no destino.");
                    refreshBoard(currentBoard);
                } else {
                    Position from = pendingFrom;
                    Position to = new Position(row, col);
                    pendingFrom = null;
                    CompletableFuture<MoveRequest> future = pendingMoveFuture;
                    pendingMoveFuture = null;
                    refreshBoard(currentBoard);
                    future.complete(MoveRequest.ofFromTo(from, to));
                }
            }
            case CELL -> {
                CompletableFuture<MoveRequest> future = pendingMoveFuture;
                pendingMoveFuture = null;
                future.complete(MoveRequest.ofCell(row, col));
            }
        }
    }

    private int calculateCellFontSize(Board board) {
        int maxDim = Math.max(board.getRows(), board.getCols());
        int panelWidth = boardPanel.getWidth() > 0 ? boardPanel.getWidth() : getWidth() - 40;
        int panelHeight = boardPanel.getHeight() > 0 ? boardPanel.getHeight() : getHeight() - 120;
        int panelSize = Math.max(120, Math.min(panelWidth, panelHeight));
        int approxCellSize = panelSize / Math.max(1, maxDim);
        return Math.max(10, Math.min(28, (int) (approxCellSize * 0.55)));
    }

    private Color baseSquareColor(int row, int col) {
        if (currentInputType == MoveRule.InputType.FROM_TO) {
            boolean dark = (row + col) % 2 == 1;
            return dark ? new Color(130, 160, 100) : new Color(238, 238, 210);
        }
        return UIManager.getColor("Button.background");
    }

    private void refreshBoard(Board board) {
        if (board == null) {
            return;
        }
        buildGridIfNeeded(board);
        int fontSize = calculateCellFontSize(board);
        Font font = new Font("SansSerif", Font.BOLD, fontSize);

        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                Piece piece = board.getPositionPiece(r, c);
                JButton btn = cellButtons[r][c];
                btn.setFont(font);

                boolean isSelectedFrom = pendingFrom != null && pendingFrom.getRow() == r && pendingFrom.getCol() == c;
                if (isSelectedFrom) {
                    btn.setBackground(new Color(246, 246, 105));
                } else {
                    btn.setBackground(baseSquareColor(r, c));
                }

                if (piece != null) {
                    String symbol = String.valueOf(piece.getDisplaySymbol());
                    btn.setText(piece.isKing() ? "[" + symbol + "]" : symbol);
                } else {
                    btn.setText("");
                }
            }
        }
    }

    private void setBoardEnabled(boolean enabled) {
        if (cellButtons == null) {
            return;
        }
        for (JButton[] row : cellButtons) {
            for (JButton btn : row) {
                btn.setEnabled(enabled);
            }
        }
    }

    @Override
    public void showGameStart(String gameName) {
        SwingUtilities.invokeLater(() -> {
            setTitle("Board Game Engine - " + gameName);
            statusLabel.setText("Iniciando " + gameName + "...");
        });
    }

    @Override
    public void showBoard(Board board) {
        this.currentBoard = board;
        SwingUtilities.invokeLater(() -> refreshBoard(board));
    }

    @Override
    public void showTurn(int turnNumber, Player player) {
        SwingUtilities.invokeLater(() -> statusLabel.setText(
                "Turno " + turnNumber + " — Vez de " + player.getName() + " (" + player.getSymbol() + ")"
        ));
    }

    @Override
    public void showVictory(Player winner) {
        SwingUtilities.invokeLater(() -> {
            setBoardEnabled(false);
            String msg = "Vitória de " + winner.getName() + " (" + winner.getSymbol() + ")!";
            statusLabel.setText(msg);
            JOptionPane.showMessageDialog(this, msg, "Fim de Jogo", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    @Override
    public void showDraw() {
        SwingUtilities.invokeLater(() -> {
            setBoardEnabled(false);
            String msg = "Empate!";
            statusLabel.setText(msg);
            JOptionPane.showMessageDialog(this, msg, "Fim de Jogo", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    @Override
    public void showError(String message) {
        SwingUtilities.invokeLater(() -> {
            pendingFrom = null;
            refreshBoard(currentBoard);
            String currentText = statusLabel.getText();
            statusLabel.setText(currentText + " | " + message);
        });
    }

    @Override
    public MoveRequest askMove(Board board, MoveRule.InputType inputType) {
        CompletableFuture<MoveRequest> future = new CompletableFuture<>();
        SwingUtilities.invokeLater(() -> {
            this.currentBoard = board;
            this.currentInputType = inputType;
            this.pendingFrom = null;
            this.pendingMoveFuture = future;
            refreshBoard(board);
            setBoardEnabled(true);
        });

        try {
            return future.get();
        } catch (CancellationException | InterruptedException ex) {
            throw new GameRestartedException();
        } catch (Exception ex) {
            throw new RuntimeException("Erro ao aguardar jogada.", ex);
        }
    }
}