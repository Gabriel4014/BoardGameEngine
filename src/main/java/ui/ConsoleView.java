package ui;

import core.Board;
import core.GameView;
import core.MoveRequest;
import core.Piece;
import core.Player;
import core.Position;
import rules.MoveRule;

import java.io.PrintStream;
import java.util.Objects;
import java.util.Scanner;

/**
 * Implementação de {@link GameView} para o terminal: exibe o estado da partida
 * e lê as jogadas digitadas pelo usuário.
 */
public class ConsoleView implements GameView {

    private final PrintStream out;
    private final Scanner scanner;

    public ConsoleView(PrintStream out, Scanner scanner) {
        this.out = Objects.requireNonNull(out, "O PrintStream de saída não pode ser nulo.");
        this.scanner = Objects.requireNonNull(scanner, "O Scanner de entrada não pode ser nulo.");
    }

    @Override
    public void showGameStart(String gameName) {
        out.println("INICIANDO: " + gameName.toUpperCase() + "\n");
    }

    @Override
    public void showBoard(Board board) {
        out.print(render(board));
    }

    @Override
    public void showTurn(int turnNumber, Player player) {
        out.println("Turno " + turnNumber + " - " + player.getName() + " (" + player.getSymbol() + ")");
    }

    @Override
    public void showVictory(Player winner) {
        out.println("PARABÉNS " + winner.getName() + " (" + winner.getSymbol() + ")!");
        out.println("Você venceu a partida!");
    }

    @Override
    public void showDraw() {
        out.println("Empate! A partida terminou sem vencedor.");
    }

    @Override
    public void showError(String message) {
        out.println("-> " + message);
    }

    @Override
    public MoveRequest askMove(Board board, MoveRule.InputType inputType) {
        return switch (inputType) {
            case COLUMN -> MoveRequest.ofColumn(readNumber("Informe a coluna", board.getCols()) - 1);
            case CELL -> {
                int row = readNumber("Informe a linha", board.getRows()) - 1;
                int col = readNumber("Informe a coluna", board.getCols()) - 1;
                yield MoveRequest.ofCell(row, col);
            }
            case FROM_TO -> {
                int fromRow = readNumber("Origem - linha", board.getRows()) - 1;
                int fromCol = readNumber("Origem - coluna", board.getCols()) - 1;
                int toRow = readNumber("Destino - linha", board.getRows()) - 1;
                int toCol = readNumber("Destino - coluna", board.getCols()) - 1;
                yield MoveRequest.ofFromTo(new Position(fromRow, fromCol), new Position(toRow, toCol));
            }
        };
    }

    private int readNumber(String label, int max) {
        while (true) {
            out.print(label + " (1 a " + max + "): ");
            out.flush();
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                showError("Entrada inválida! Digite apenas números inteiros.");
            }
        }
    }

    private String render(Board board) {
        int rows = board.getRows();
        int cols = board.getCols();
        StringBuilder sb = new StringBuilder("  ");

        for (int c = 0; c < cols; c++) {
            sb.append(c + 1);
            if (c < cols - 1) {
                sb.append("   ");
            }
        }
        sb.append('\n');

        for (int r = 0; r < rows; r++) {
            sb.append(r + 1).append(' ');
            for (int c = 0; c < cols; c++) {
                Piece piece = board.getPositionPiece(r, c);
                sb.append(piece == null ? ' ' : piece.getDisplaySymbol());
                if (c < cols - 1) {
                    sb.append(" | ");
                }
            }
            sb.append('\n');
            if (r < rows - 1) {
                sb.append("  ").append("-".repeat(cols * 4 - 1)).append('\n');
            }
        }

        return sb.append('\n').toString();
    }
}