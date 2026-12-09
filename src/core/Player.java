package core;

import java.util.Objects;

/**
 * Representa um participante da partida com identificador, nome e símbolo.
 * Seus atributos são imutáveis após a criação para preservar a identidade do jogador.
 */
public class Player {

    private final String name;
    private final int id;
    private final char symbol;

    public Player(String name, int id, char symbol) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("O nome do jogador não pode ser vazio.");
        }
        if (id <= 0) {
            throw new IllegalArgumentException("O id do jogador deve ser maior que zero.");
        }
        if (Character.isWhitespace(symbol) || symbol == '\0') {
            throw new IllegalArgumentException("O símbolo do jogador é inválido.");
        }

        this.name = name.trim();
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Player player)) return false;
        return id == player.id && symbol == player.symbol && Objects.equals(name, player.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, id, symbol);
    }
}package core;

public class Player {

    private final String name;
    private final int id;

    public Player(String name, int id) {
        this.name = name;
        this.id = id;
    }

    public int getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

}
