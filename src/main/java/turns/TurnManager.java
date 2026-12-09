package turns;

import core.Board;
import core.BoardAction;
import core.Move;
import core.Player;

import java.util.List;
import java.util.Objects;

/**
 * Gerencia a ordem de turnos entre os jogadores da partida. A {@link Policy}
 * configurada decide se, depois de uma jogada, o mesmo jogador joga de novo.
 */
public class TurnManager {

    /** Política de passagem de turno. */
    @FunctionalInterface
    public interface Policy {

        /** Retorna {@code true} se o jogador da jogada mantém o turno. */
        boolean keepsTurn(Board board, Move lastMove);

        /** Rodízio simples: o turno sempre passa para o próximo jogador. */
        static Policy roundRobin() {
            return (board, move) -> false;
        }

        /** O jogador joga de novo quando a jogada removeu alguma peça. */
        static Policy extraTurnOnCapture() {
            return (board, move) -> move.getActions().stream()
                    .anyMatch(action -> action instanceof BoardAction.RemoveAction);
        }
    }

    private final List<Player> players;
    private final Policy policy;
    private int currentIndex = 0;
    private int turnCount = 1;

    public TurnManager(List<Player> players, Policy policy) {
        if (players == null || players.isEmpty()) {
            throw new IllegalArgumentException("A lista de jogadores não pode estar vazia.");
        }
        this.players = List.copyOf(players);
        this.policy = Objects.requireNonNull(policy, "A política de turnos não pode ser nula.");
    }

    public Player getCurrentPlayer() {
        return players.get(currentIndex);
    }

    public int getTurnCount() {
        return turnCount;
    }

    /** Encerra o turno atual e avança conforme a política configurada. */
    public void endTurn(Board board, Move lastMove) {
        turnCount++;
        if (!policy.keepsTurn(board, lastMove)) {
            currentIndex = (currentIndex + 1) % players.size();
        }
    }
}