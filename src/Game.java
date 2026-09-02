import java.util.List;

public class Game {

    // Parametros do Jogo
    public String gameName;

    public String winCondition;

    public String turnRules;

    public String piecesType;

    public int boardWidth;
    public int boardHeight;

    public int numPlayers;

    // Dependencias do jogo
    public Board board;
    public TurnManager turnManager;
    public List<Player> players;
    public WinningRules winningRules;

    public Game(
            String _gameName,
            String _winCondition,
            String _turnRules,
            String _piecesType,
            int _boardWidth,
            int _boardHeight,
            int _numPlayers
            ) {

        this.gameName = _gameName;
        this.winCondition = _winCondition;
        this.turnRules = _turnRules;
        this.piecesType = _piecesType;

        this.boardWidth = _boardWidth;
        this.boardHeight = _boardHeight;

        this.numPlayers = _numPlayers;

    }

    public void initialize() {

        this.board = new Board(this.boardWidth, this.boardHeight);

    }

}
