package core;

/**
 * Entrada bruta do jogador, ainda sem interpretação pelas regras.
 * Apenas os campos relevantes ao tipo de jogo são preenchidos.
 */
public record MoveRequest(Position from, Position to, Integer column) {

    public static MoveRequest ofColumn(int column) {
        return new MoveRequest(null, null, column);
    }

    public static MoveRequest ofCell(int row, int col) {
        return new MoveRequest(null, new Position(row, col), null);
    }

    public static MoveRequest ofFromTo(Position from, Position to) {
        return new MoveRequest(from, to, null);
    }
}