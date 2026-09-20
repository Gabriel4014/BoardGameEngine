package turns;

import core.Player;

public class Turn {

    private final int turnNumber;
    private final Player activePlayer;

    public Turn(int turnNumber, Player activePlayer) {
        this.turnNumber = turnNumber;
        this.activePlayer = activePlayer;
    }

    public int getTurnNumber() {
        return this.turnNumber;
    }

    public Player getActivePlayer() {
        return this.activePlayer;
    }

    @Override
    public String toString() {
        return "Turno " + turnNumber + ": Vez de " + this.activePlayer.getName();
    }

}
