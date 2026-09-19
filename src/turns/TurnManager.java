package turns;

import java.util.List;

import core.Player;

public class TurnManager {

    private final List<Player> players;
    private int curPlayerIndex;
    private int turnCount;
    private Turn curTurn;

    public TurnManager(List<Player> players) {
        if (players == null || players.isEmpty()) {
            throw new IllegalArgumentException("A lista de jogadores nao pode estar vazia");
        }

        this.players = players;
        this.curPlayerIndex = 0;
        this.turnCount = 1;
        this.curTurn = new Turn(this.turnCount, this.players.get(this.curPlayerIndex));
    }

    public Turn getCurTurn() {
        return this.curTurn;
    }

    public Player getCurrentPlayer() {
        return this.curTurn.getActivePlayer();
    }

    public Turn nextTurn() {
        this.turnCount++;
        this.curPlayerIndex = (this.curPlayerIndex + 1) % players.size();
        this.curTurn = new Turn(this.turnCount, players.get(this.curPlayerIndex));
        return this.curTurn;
    }

    public int getTurnCount() {
        return this.turnCount;
    }

}
