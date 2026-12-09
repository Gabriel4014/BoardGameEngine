package core;

import exceptions.InvalidMoveException;
import exceptions.InvalidPositionException;

/**
 * Representa o tabuleiro bidimensional da partida.
 *
 * O estado interno da grade ({@code grid}) fica encapsulado para impedir
 * manipulações diretas que burlem as regras da Engine; alterações passam
 * por operações explícitas e validadas.
 */
public class Board {

    private final int rows;
    private final int cols;

    // Encapsulado: só a própria Board pode mexer na grade diretamente.
    // Qualquer alteração externa passa por placePiece(), que respeita as regras.
    private final Piece[][] grid;

    /**
     * Cria um tabuleiro com dimensões estritamente positivas.
     *
     * @param rows quantidade de linhas (>= 1)
     * @param cols quantidade de colunas (>= 1)
     */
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

    /**
     * Verifica se a posição está dentro dos limites do tabuleiro e sem peça.
     */
    public boolean isPositionEmpty(int row, int col) {
        if (!isValidPosition(row, col)) {
            return false;
        }
        return grid[row][col] == null;
    }

    /**
     * Verifica se os índices (base 0) pertencem aos limites válidos do tabuleiro.
     */
    public boolean isValidPosition(int row, int col) {
        return row >= 0 && row < this.rows && col >= 0 && col < this.cols;
    }

    /**
     * Verifica se todas as posições da grade contêm alguma peça.
     */
    public boolean isFull() {

        for (int r = 0; r < this.rows; r++) {
            for (int c = 0; c < this.cols; c++) {
                if (grid[r][c] == null) return false;
            }
        }

        return true;

    }

    /**
     * Posiciona uma peça em {@code (row, col)} garantindo que a coordenada
     * seja válida e que o espaço esteja livre.
     *
     * @throws InvalidMoveException se a posição for inválida ou já estiver ocupada
     */
    public void placePiece(int row, int col, Piece piece) throws InvalidMoveException {
        if (piece == null) {
            throw new IllegalArgumentException("A peça a ser posicionada não pode ser nula.");
        }
        if (!isValidPosition(row, col)) {
            throw new InvalidPositionException("Posição (" + (row + 1) + ", " + (col + 1) + ") está fora do tabuleiro.");
        }
        if (grid[row][col] != null) {
            throw new InvalidMoveException("A posição (" + (row + 1) + ", " + (col + 1) + ") já está ocupada.");
        }

        grid[row][col] = piece;
        return true;
    }

    /**
     * Retorna a peça presente em {@code (row, col)}, ou {@code null} se estiver vazia
     * ou fora dos limites.
     */
    public Piece getPositionPiece(int row, int col) {
        if (!isValidPosition(row, col)) {
            return null;
        }
        return grid[row][col];
    }

    /**
     * Exibe o estado atual do tabuleiro formatado no terminal.
     */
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

    // Imprime o cabeçalho numérico das colunas (base 1 para o jogador)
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