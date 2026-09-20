package core;

public class Player {

    private final String name;
    private final int id;
    private final char symbol;

    public Player(String name, int id, char symbol) {
        this.name = name;
        this.id = id;
        this.symbol = symbol;
    }

    public int getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public char getSymbol() {
        return this.symbol;
    }

}
