package core;

import java.util.Objects;

/**
 * Representa uma peça no tabuleiro, identificada por um símbolo visual
 * e opcionalmente vinculada a um {@link Player} dono (pode ser {@code null}
 * quando se tratar de uma peça neutra ou bloqueio).
 */
public class Piece {

    private final char symbol;
    private final Player owner;

    public Piece(char symbol, Player owner) {
        if (Character.isWhitespace(symbol) || symbol == '\0') {
            throw new IllegalArgumentException("O símbolo da peça é inválido.");
        }
        this.symbol = symbol;
        this.owner = owner;
    }

    public char getSymbol() {
        return this.symbol;
    }

    public Player getOwner() {
        return this.owner;
    }

    @Override
    public String toString() {
        return String.valueOf(this.symbol);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Piece piece)) return false;
        return symbol == piece.symbol && Objects.equals(owner, piece.owner);
    }

    @Override
    public int hashCode() {
        return Objects.hash(symbol, owner);
    }
}