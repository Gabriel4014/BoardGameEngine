package core;

public class Board {

    private final int rows;
    private final int cols;

    // Encapsulado: só a própria Board pode mexer na grade diretamente.
    // Qualquer alteração externa passa por placePiece(), que respeita as regras.
    private final Piece[][] grid;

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

    // Verifica se a posição está vazia
    public boolean isPositionEmpty(int row, int col) {
        if (!isValidPosition(row, col))
            return false;
        return (grid[row][col] == null);
    }

    // Verifica se a posição é válida dentro dos limites do tabuleiro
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

    // Verifica se consegue posicionar e depois adiciona peça a determinada posição
    public boolean placePiece(int row, int col, Piece piece) {
        if (!isPositionEmpty(row, col)) return false;

        grid[row][col] = piece;
        return true;
    }

    // Retorna peça na posição (row, col)
    public Piece getPositionPiece(int row, int col) {
        if (!isValidPosition(row, col)) {
            return null;
        }
        return grid[row][col];
    }

    // Imprime o tabuleiro no terminal
    public void printBoard() {
        printColumnHeader();

        for (int r = 0; r < rows; r++) {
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
                System.out.println("  " + "-".repeat(cols * 4 - 1));
            }
        }

        System.out.println();
    }
    //a numeracao das colunas :)
    private void printColumnHeader() {
        System.out.print("  ");
        for (int c = 0; c < cols; c++) {
            System.out.print(c + 1);
            if (c < cols - 1) {
                System.out.print("   ");
            }
        }
        System.out.println();
    }

}
