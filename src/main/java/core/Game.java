package core;

import exceptions.InvalidMoveException;
import rules.PlacementRule;
import rules.WinCondition;
import turns.TurnManager;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

/**
 * Orquestra o ciclo de vida de uma partida de tabuleiro.
 *
 * Não conhece regras concretas nem nomes de jogos específicos: toda a lógica
 * variável é delegada às abstrações {@link PlacementRule} e {@link WinCondition},
 * garantindo polimorfismo e permitindo executar novos jogos sem alterar esta classe.
 */
public class Game {

    private final String name;
    private final Board board;
    private final List<Player> players;
    private final TurnManager turnManager;
    private final PlacementRule placementRule;
    private final WinCondition winCondition;
    private final Scanner scanner;

    public Game(String name,
                Board board,
                List<Player> players,
                TurnManager turnManager,
                PlacementRule placementRule,
                WinCondition winCondition,
                Scanner scanner) {
        this.name = Objects.requireNonNull(name, "O nome do jogo não pode ser nulo.");
        this.board = Objects.requireNonNull(board, "O tabuleiro não pode ser nulo.");
        this.players = List.copyOf(Objects.requireNonNull(players, "A lista de jogadores não pode ser nula."));
        this.turnManager = Objects.requireNonNull(turnManager, "O gerenciador de turnos não pode ser nulo.");
        this.placementRule = Objects.requireNonNull(placementRule, "A regra de posicionamento não pode ser nula.");
        this.winCondition = Objects.requireNonNull(winCondition, "A condição de vitória não pode ser nula.");
        this.scanner = Objects.requireNonNull(scanner, "O Scanner de entrada não pode ser nulo.");
    }

    public void run() {
        boolean gameFinished = false;

        System.out.println("INICIANDO: " + name.toUpperCase() + "\n");

        while (!gameFinished) {
            board.printBoard();

            Player curPlayer = turnManager.getCurrentPlayer();
            System.out.println("Turno " + turnManager.getTurnCount()
                    + " - " + curPlayer.getName() + " (" + curPlayer.getSymbol() + ")");

            Position target = readValidMove();

            Piece piece = new Piece(curPlayer.getSymbol(), curPlayer);
            try {
                board.placePiece(target.getRow(), target.getCol(), piece);
            } catch (InvalidMoveException e) {
                throw new IllegalStateException("Falha interna ao posicionar jogada já validada: " + e.getMessage(), e);
            }

            if (winCondition.isGameWon(board, target, piece)) {
                board.printBoard();
                System.out.println("PARABÉNS " + curPlayer.getName() + " (" + curPlayer.getSymbol() + ")!");
                System.out.println("Você venceu a partida!");
                gameFinished = true;
            } else if (board.isFull()) {
                board.printBoard();
                System.out.println("Empate! O tabuleiro ficou completamente preenchido.");
                gameFinished = true;
            } else {
                turnManager.nextTurn();
            }
        }
    }

    private Position readValidMove() {
        while (true) {
            try {
                int row = -1;
                if (placementRule.requiresRowInput()) {
                    System.out.print("Informe a linha (1 a " + board.getRows() + "): ");
                    row = scanner.nextInt() - 1;
                }

                System.out.print("Informe a coluna (1 a " + board.getCols() + "): ");
                int col = scanner.nextInt() - 1;

                return placementRule.resolveMove(board, row, col);

            } catch (InvalidMoveException e) {
                System.out.println("-> " + e.getMessage());
            } catch (InputMismatchException e) {
                System.out.println("-> Entrada inválida! Digite apenas números inteiros.");
                scanner.nextLine();
            }
        }
    }
}