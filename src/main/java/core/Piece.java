package core;

public class Piece {

    private final char symbol;
    private final Player owner; // pode ser null em caso de peça neutra

    public Piece(char symbol, Player owner) {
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

}
