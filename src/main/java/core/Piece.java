package core;

import java.util.Objects;

/**
 * Representa uma peça no tabuleiro, identificada por um símbolo visual, um
 * tipo ({@link Kind}) e opcionalmente vinculada a um {@link Player} dono
 * (pode ser {@code null} quando se tratar de uma peça neutra ou bloqueio).
 * Imutável: promover uma peça produz uma nova instância.
 */
public class Piece {

    /** Tipo da peça. Jogos sem promoção usam apenas {@code MAN}. */
    public enum Kind { MAN, KING }

    private final char symbol;
    private final Player owner;
    private final Kind kind;

    public Piece(char symbol, Player owner) {
        this(symbol, owner, Kind.MAN);
    }

    public Piece(char symbol, Player owner, Kind kind) {
        if (Character.isWhitespace(symbol) || symbol == '\0') {
            throw new IllegalArgumentException("O símbolo da peça é inválido.");
        }
        this.symbol = symbol;
        this.owner = owner;
        this.kind = Objects.requireNonNull(kind, "O tipo da peça não pode ser nulo.");
    }

    /** Símbolo base da peça, igual para todas as peças do mesmo jogador. */
    public char getSymbol() {
        return this.symbol;
    }

    public Player getOwner() {
        return this.owner;
    }

    public Kind getKind() {
        return this.kind;
    }

    public boolean isKing() {
        return kind == Kind.KING;
    }

    /** Símbolo exibido no tabuleiro: as damas aparecem em maiúscula. */
    public char getDisplaySymbol() {
        return isKing() ? Character.toUpperCase(symbol) : symbol;
    }

    /** Devolve uma nova peça, do mesmo jogador e símbolo, promovida a dama. */
    public Piece promoted() {
        return new Piece(symbol, owner, Kind.KING);
    }

    @Override
    public String toString() {
        return String.valueOf(getDisplaySymbol());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Piece piece)) return false;
        return symbol == piece.symbol && kind == piece.kind && Objects.equals(owner, piece.owner);
    }

    @Override
    public int hashCode() {
        return Objects.hash(symbol, owner, kind);
    }
}