package turns;

import core.Player;

import java.util.Objects;

/**
 * Representa um turno específico da partida, associando o número do turno
 * ao {@link Player} ativo naquele momento.
 */
public final class Turn {

    private final int turnNumber;
    private final Player activePlayer;

    public Turn(int turnNumber, Player activePlayer) {
        if (turnNumber <= 0) {
            throw new IllegalArgumentException("O número do turno deve ser maior que zero.");
        }
        this.turnNumber = turnNumber;
        this.activePlayer = Objects.requireNonNull(activePlayer, "O jogador ativo não pode ser nulo.");
    }

    public int getTurnNumber() {
        return turnNumber;
    }

    public Player getActivePlayer() {
        return activePlayer;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Turn turn)) return false;
        return turnNumber == turn.turnNumber && Objects.equals(activePlayer, turn.activePlayer);
    }

    @Override
    public int hashCode() {
        return Objects.hash(turnNumber, activePlayer);
    }

    @Override
    public String toString() {
        return "Turno " + turnNumber + " (" + activePlayer.getName() + ")";
    }
}