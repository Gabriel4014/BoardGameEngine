package core;

import exceptions.InvalidMoveException;
import rules.DrawCondition;
import rules.MoveRule;
import rules.WinCondition;
import turns.TurnManager;

import java.util.Objects;

/**
 * Orquestra o ciclo de vida de uma partida de tabuleiro.
 *
 * Não conhece regras concretas, nomes de jogos específicos nem a forma de
 * interação com o usuário: a lógica variável é delegada a {@link MoveRule},
 * {@link WinCondition}, {@link DrawCondition} e à política do {@link TurnManager},
 * a entrada e a saída a {@link GameView}, e as alterações no tabuleiro
 * acontecem apenas via {@link Move#apply(Board)}.
 */
public class Game {

    private final String name;
    private final Board board;
    private final TurnManager turnManager;
    private final MoveRule moveRule;
    private final WinCondition winCondition;
    private final DrawCondition drawCondition;
    private final GameView view;

    public Game(String name,
                Board board,
                TurnManager turnManager,
                MoveRule moveRule,
                WinCondition winCondition,
                DrawCondition drawCondition,
                GameView view) {
        this.name = Objects.requireNonNull(name, "O nome do jogo não pode ser nulo.");
        this.board = Objects.requireNonNull(board, "O tabuleiro não pode ser nulo.");
        this.turnManager = Objects.requireNonNull(turnManager, "O gerenciador de turnos não pode ser nulo.");
        this.moveRule = Objects.requireNonNull(moveRule, "A regra de jogada não pode ser nula.");
        this.winCondition = Objects.requireNonNull(winCondition, "A condição de vitória não pode ser nula.");
        this.drawCondition = Objects.requireNonNull(drawCondition, "A condição de empate não pode ser nula.");
        this.view = Objects.requireNonNull(view, "A view não pode ser nula.");
    }

    public void run() {
        boolean gameFinished = false;

        view.showGameStart(name);

        while (!gameFinished) {
            view.showBoard(board);

            Player curPlayer = turnManager.getCurrentPlayer();
            view.showTurn(turnManager.getTurnCount(), curPlayer);

            Move move = readValidMove(curPlayer);
            move.apply(board);

            if (winCondition.isGameWon(board, move)) {
                view.showBoard(board);
                view.showVictory(curPlayer);
                gameFinished = true;
            } else if (drawCondition.isDraw(board, move)) {
                view.showBoard(board);
                view.showDraw();
                gameFinished = true;
            } else {
                turnManager.endTurn(board, move);
            }
        }
    }

    private Move readValidMove(Player player) {
        while (true) {
            try {
                MoveRequest request = view.askMove(board, moveRule.inputType());
                return moveRule.resolve(board, player, request);
            } catch (InvalidMoveException e) {
                view.showError(e.getMessage());
            }
        }
    }
}