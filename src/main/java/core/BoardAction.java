package core;

import java.util.Objects;

/**
 * Efeito elementar sobre o tabuleiro. Toda jogada, de qualquer jogo,
 * se decompõe em uma sequência destas ações.
 */
public sealed interface BoardAction {

    void applyTo(Board board);

    record PlaceAction(Position at, Piece piece) implements BoardAction {
        public PlaceAction {
            Objects.requireNonNull(at, "A posição não pode ser nula.");
            Objects.requireNonNull(piece, "A peça não pode ser nula.");
        }

        @Override
        public void applyTo(Board board) {
            board.place(at, piece);
        }
    }

    record RemoveAction(Position at) implements BoardAction {
        public RemoveAction {
            Objects.requireNonNull(at, "A posição não pode ser nula.");
        }

        @Override
        public void applyTo(Board board) {
            board.remove(at);
        }
    }

    record RelocateAction(Position from, Position to) implements BoardAction {
        public RelocateAction {
            Objects.requireNonNull(from, "A origem não pode ser nula.");
            Objects.requireNonNull(to, "O destino não pode ser nulo.");
        }

        @Override
        public void applyTo(Board board) {
            board.relocate(from, to);
        }
    }

    /** Promove a peça da posição indicada a dama. */
    record PromoteAction(Position at) implements BoardAction {
        public PromoteAction {
            Objects.requireNonNull(at, "A posição não pode ser nula.");
        }

        @Override
        public void applyTo(Board board) {
            board.promote(at);
        }
    }
}