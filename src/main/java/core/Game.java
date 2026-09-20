package core;

import exceptions.InvalidMoveException;
import rules.PlacementRule;
import rules.WinCondition;
import turns.TurnManager;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

/**
 * Orquestra a execução de uma partida. Não conhece o nome de nenhum
 * jogo específico nem regras concretas — apenas coordena Board,
 * Player, TurnManager e as estratégias PlacementRule/WinCondition
 * que a GameFactory injetou. Isso é o que permite executar jogos
 * diferentes sem alterar esta classe.
 */
public class Game {

    private final String name;
    private final Board board;
    private final List<Player> players;
    private final TurnManager turnManager;
    private final PlacementRule placementRule;
    private final WinCondition winCondition;

    public Game(String name, Board board, List<Player> players, TurnManager turnManager,
                PlacementRule placementRule, WinCondition winCondition) {
        this.name = name;
        this.board = board;
        this.players = players;
        this.turnManager = turnManager;
        this.placementRule = placementRule;
        this.winCondition = winCondition;
    }

    public void run() {
        Scanner scanner = new Scanner(System.in);
        boolean gameFinished = false;

        System.out.println("INICIANDO " + name.toUpperCase());

        while (!gameFinished) {
            board.printBoard();

            Player curPlayer = turnManager.getCurrentPlayer();
            System.out.println(" - Turno de " + curPlayer.getName() + " ( " + curPlayer.getSymbol() + " )");

            Position target = readMove(scanner);

            Piece piece = new Piece(curPlayer.getSymbol(), curPlayer);
            board.placePiece(target.getRow(), target.getCol(), piece);

            if (winCondition.isGameWon(board, target, piece)) {
                board.printBoard();
                System.out.println("\nPARABÉNS " + curPlayer.getName() + "!");
                System.out.println("Você venceu o jogo!!!");
                gameFinished = true;
            } else if (board.isFull()) {
                board.printBoard();
                System.out.println("Deu velha... (empate)");//por enquanto a base ainda eh so jogo da velha e afins
                gameFinished = true;
            } else {
                turnManager.nextTurn();
            }
        }
    }

    // Loop de leitura até obter uma jogada válida, delegando a validação à PlacementRule
    private Position readMove(Scanner scanner) {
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
