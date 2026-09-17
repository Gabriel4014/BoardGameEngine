public class Board {

    public final int rows;
    public final int cols;

    public Piece[][] grid;

    public Board(int rows, int cols) {

        this.rows = rows;
        this.cols = cols;

        this.grid = new Piece[rows][cols];

    }

    // Verifica se a existe algo em determinada posicao do tabuleiro
    public boolean isPositionEmpty(int row, int col) {
        if (!isValidPosition(row, col))
            return false;
        return (grid[row][col] == null);
    }

    // Verifica se a posicao é valida dentro dos limites do tabuleiro
    public boolean isValidPosition(int row, int col) {
        return (row >= 0 && row < this.rows && col >= 0 && col < this.cols);
    }

    // Verifica se consegue posicionar e depois adiciona peça a determinada posicao
    public boolean placePiece(int row, int col, Piece piece) {
        if (!isPositionEmpty(row, col)) return false;

        grid[row][col] = piece;
        return true;
    }

    // Printa o tabuleiro no terminal
    public void printBoard() {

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
                System.out.println("  ---------");
            }
        }

        System.out.println();

    }

}