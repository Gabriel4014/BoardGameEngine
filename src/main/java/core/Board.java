package core;

/**
 * Representa o tabuleiro bidimensional da partida.
 * O estado interno da grade ({@code grid}) fica encapsulado para impedir
 * manipulações diretas que burlem as regras da Engine; alterações passam
 * por operações explícitas e validadas.
 */
public class Board {

    private final int rows;
    private final int cols;
    private final Piece[][] grid;

    public Board(int rows, int cols) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("As dimensões do tabuleiro devem ser maiores que zero.");
        }
        this.rows = rows;
        this.cols = cols;
        this.grid = new Piece[rows][cols];
    }

    public int getCols() {
        return cols;
    }

    public int getRows() {
        return rows;
    }

    public boolean isPositionEmpty(int row, int col) {
        if (!isValidPosition(row, col)) {
            return false;
        }
        return grid[row][col] == null;
    }

    public boolean isValidPosition(int row, int col) {
        return row >= 0 && row < this.rows && col >= 0 && col < this.cols;
    }

    public boolean isFull() {
        for (int r = 0; r < this.rows; r++) {
            for (int c = 0; c < this.cols; c++) {
                if (grid[r][c] == null) {
                    return false;
                }
            }
        }
        return true;
    }

    // Mutadores package-private: só classes de 'core' (as BoardAction) os alcançam.
    // As regras já validaram a jogada, então falhas aqui indicam erro de programação.

    void place(Position at, Piece piece) {
        requireInside(at);
        if (grid[at.getRow()][at.getCol()] != null) {
            throw new IllegalStateException("Posição " + at + " já está ocupada.");
        }
        grid[at.getRow()][at.getCol()] = piece;
    }

    void remove(Position at) {
        requireInside(at);
        if (grid[at.getRow()][at.getCol()] == null) {
            throw new IllegalStateException("Não há peça em " + at + " para remover.");
        }
        grid[at.getRow()][at.getCol()] = null;
    }

    void relocate(Position from, Position to) {
        requireInside(from);
        requireInside(to);
        Piece piece = grid[from.getRow()][from.getCol()];
        if (piece == null) {
            throw new IllegalStateException("Não há peça em " + from + " para mover.");
        }
        if (grid[to.getRow()][to.getCol()] != null) {
            throw new IllegalStateException("Posição " + to + " já está ocupada.");
        }
        grid[from.getRow()][from.getCol()] = null;
        grid[to.getRow()][to.getCol()] = piece;
    }

    private void requireInside(Position p) {
        if (!isValidPosition(p.getRow(), p.getCol())) {
            throw new IllegalStateException("Posição " + p + " fora do tabuleiro.");
        }
    }

    void promote(Position at) {
        requireInside(at);
        Piece piece = grid[at.getRow()][at.getCol()];
        if (piece == null) {
            throw new IllegalStateException("Não há peça em " + at + " para promover.");
        }
        grid[at.getRow()][at.getCol()] = piece.promoted();
    }

    public Piece getPositionPiece(int row, int col) {
        if (!isValidPosition(row, col)) {
            return null;
        }
        return grid[row][col];
    }

}