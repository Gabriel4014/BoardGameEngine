import java.util.ArrayList;
import java.util.List;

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

    }

    public void initialize() {

        // instancia o tabuleiro
        this.board = new Board(this.boardRows, this.boardCols);

        // cria os jogadores
        this.players.clear();
        for (int i = 1; i <= numPlayers; i ++) {
            this.players.add(new Player("Jogador " + i, i));
        }

        System.out.println(gameName + " inicializado");
        board.printBoard();

    }

    public void run() {
        System.out.println("+++ TESTE +++");

        // teste com simbolos jogo da velha
        char[] testSymbols = {'X', 'O'};

        int row = 0;
        int col = 0;

        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);

            char symbol = testSymbols[i % testSymbols.length];
            Piece piece = new Piece(symbol, player);

            System.out.println();

            System.out.println(player.getName() + " coloca '" + symbol + "' em (" + row + ", " + col + ")");
            board.placePiece(row, col, piece);
            board.printBoard();

            col++;
            if (col >= boardCols) {
                col = 0;
                row++;
                if (row >= boardRows) {
                    row = 0;
                }
            }

        }

    }

}
