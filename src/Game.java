import core.Board;
import core.Piece;
import core.Player;
import rules.PlacementRules;
import rules.WinningRules;
import turns.Turn;
import turns.TurnManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class Game {

    // Parametros do Jogo
    public String gameName;
    public String winCondition;
    public String turnRules;
    public String piecesType;

    public int boardRows;
    public int boardCols;

    public int numPlayers;

    // Dependencias do jogo
    public Board board;
    public TurnManager turnManager;
    public List<Player> players;
    public PlacementRules placementRules;
    public WinningRules winningRules;

    public Game(
            String gameName,
            String winCondition,
            String turnRules,
            String piecesType,
            int boardWidth,
            int boardHeight,
            int numPlayers
            ) {

        this.gameName = gameName;
        this.winCondition = winCondition;
        this.turnRules = turnRules;
        this.piecesType = piecesType;

        this.boardRows = boardWidth;
        this.boardCols = boardHeight;

        this.numPlayers = numPlayers;
        this.players = new ArrayList<>();

        // instancia o tabuleiro
        this.board = new Board(this.boardRows, this.boardCols);

        // cria os jogadores
        for (int i = 1; i <= numPlayers; i ++) {
            this.players.add(new Player("Jogador " + i, i));
        }

        // instancia o gerenciador de turnos
        this.turnManager = new TurnManager(this.players);

        // Validadores de regra
        this.placementRules = new PlacementRules(this.board);
        this.winningRules = new WinningRules(this.board);

    }

    public void run() {

        Scanner scanner = new Scanner(System.in);
        boolean gameFinished = false;

        System.out.println("INICIANDO " + gameName.toUpperCase());

        char[] playerSymbols = {'X', 'O'};

        while (!gameFinished) {
            board.printBoard();

            // mapeamento de simbolos dos jogadores
            Player curPlayer = turnManager.getCurrentPlayer();
            char curSymbol = playerSymbols[(curPlayer.getId() - 1) % playerSymbols.length];

            System.out.println(" - Turno de " + curPlayer.getName() + " ( " + curSymbol + " )");

            int row = -1;
            int col = -1;
            boolean validMove = false;

            // Loop de leitura até o jogador digitar coordenadas válidas
            while (!validMove) {
                try {
                    System.out.print("Informe a linha (1 a " + boardRows + "): ");
                    row = scanner.nextInt() - 1;

                    System.out.print("Informe a coluna (1 a " + boardCols + "): ");
                    col = scanner.nextInt() - 1;

                    if (placementRules.isValidMove(row, col)) {
                        validMove = true;
                    }
                } catch (Exception e) {
                    System.out.println("-> Entrada inválida! Digite apenas números inteiros.");
                    scanner.nextLine(); // Limpa o buffer do scanner em caso de entrada não numéricas
                }
            }

            // posicionamento da peca
            Piece piece = new Piece(curSymbol, curPlayer);
            board.placePiece(row, col, piece);

            // verificacao de vitoria
            if (winningRules.checkWin(row, col)) {
                board.printBoard();
                System.out.println("\n\nPARABENS " + curPlayer.getName() + "!");
                System.out.println("Voce venceu o jogo!!!");
                gameFinished = true;
            } else if (winningRules.checkDraw()) {
                board.printBoard();
                System.out.println("Deu velha...");
                gameFinished = true;
            } else turnManager.nextTurn();

        }

    }

}
