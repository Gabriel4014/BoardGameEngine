package core;

import java.util.Objects;

/**
 * Representa uma coordenada imutável (linha, coluna) no tabuleiro.
 * Internamente armazena índices na base 0, mas exibe coordenadas na base 1
 * no {@link #toString()} para facilitar a leitura na interface de terminal.
 */
public final class Position {

    private final int row;
    private final int col;

    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Position position)) return false;
        return row == position.row && col == position.col;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }

    @Override
    public String toString() {
        return "(" + (row + 1) + ", " + (col + 1) + ")";
    }
}