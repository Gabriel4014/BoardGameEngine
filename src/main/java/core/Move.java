package core;

import java.util.List;
import java.util.Objects;

/**
 * Jogada já validada e resolvida por uma regra: descreve, por meio de uma
 * lista de {@link BoardAction}, tudo o que deve mudar no tabuleiro.
 * É o único objeto autorizado a alterar o {@link Board} em nome de um jogador.
 */
public final class Move {

    private final Player player;
    private final List<BoardAction> actions;
    private final Position destination;

    public Move(Player player, List<BoardAction> actions, Position destination) {
        this.player = Objects.requireNonNull(player, "O jogador da jogada não pode ser nulo.");
        Objects.requireNonNull(actions, "A lista de ações não pode ser nula.");
        if (actions.isEmpty()) {
            throw new IllegalArgumentException("Uma jogada deve conter ao menos uma ação.");
        }
        this.actions = List.copyOf(actions);
        this.destination = Objects.requireNonNull(destination, "O destino da jogada não pode ser nulo.");
    }

    public void apply(Board board) {
        Objects.requireNonNull(board, "O tabuleiro não pode ser nulo.");
        for (BoardAction action : actions) {
            action.applyTo(board);
        }
    }

    public Player getPlayer() {
        return player;
    }

    public Position getDestination() {
        return destination;
    }

    public List<BoardAction> getActions() {
        return actions;
    }
}