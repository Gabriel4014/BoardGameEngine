package core;

public class Board {

    private final int rows;
    private final int cols;

    public Piece[][] grid;

    public Board(int rows, int cols) {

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

    // Verifica se a existe algo em determinada posicao do tabuleiro
    public boolean isPositionNotEmpty(int row, int col) {
        if (!isValidPosition(row, col))
            return true;
        return (grid[row][col] != null);
    }

    // Verifica se a posicao é valida dentro dos limites do tabuleiro
    public boolean isValidPosition(int row, int col) {
        return (row >= 0 && row < this.rows && col >= 0 && col < this.cols);
    }

    // Verifica se o tabuleiro está completamente preenchido
    public boolean isFull() {

        for (int r = 0; r < this.rows; r++) {
            for (int c = 0; c < this.cols; c++) {
                if (grid[r][c] == null) return false;
            }
        }

        return true;

    }

    // Verifica se consegue posicionar e depois adiciona peça a determinada posicao
    public boolean placePiece(int row, int col, Piece piece) {
        if (isPositionNotEmpty(row, col)) return false;

        grid[row][col] = piece;
        return true;
    }

    // Retorna peca na posicao (row, col)
    public Piece getPositionPiece(int row, int col) {
        if (!isValidPosition(row, col)) {
            return null;
        }
        return grid[row][col];
    }

    // Printa o tabuleiro no terminal
    public void printBoard() {

        System.out.print("  ");
        for (int col = 0; col < cols; col++) {
            System.out.print(col+1);
            if (col < cols - 1) System.out.print(" | ");
        }
        System.out.println();

        for (int r = 0; r < rows; r ++) {
            System.out.print((r + 1) + " ");
            for (int c = 0; c < cols; c++) {
                Piece p = grid[r][c];
                System.out.print(p == null ? " " : p.getSymbol());
                if (c < cols - 1) {
                    System.out.print(" | ");
                }
            }
            System.out.println();
            if (r < rows - 1) {
                System.out.print("  ");
                System.out.println("---".repeat(cols+1));
            }
        }

        System.out.println();

    }

}