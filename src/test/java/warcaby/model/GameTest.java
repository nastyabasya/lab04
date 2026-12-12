package warcaby.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    @Test
    void whiteStartsFirst() {
        Game game = new Game();

        assertEquals(PieceColor.WHITE, game.getCurrentTurn());
    }

    @Test
    void whiteCanMakeMove() {
        Game game = new Game();

        assertTrue(game.makeMove("A3-B4"));
    }

    @Test
    void turnChangesAfterMove() {
        Game game = new Game();

        game.makeMove("A3-B4");

        assertEquals(PieceColor.BLACK, game.getCurrentTurn());
    }

    @Test
    void wrongPlayerCannotMove() {
        Game game = new Game();

        assertFalse(game.makeMove("B6-A5"));
    }

    @Test
    void invalidMoveIsRejected() {
        Game game = new Game();

        assertFalse(game.makeMove("A3-A4"));
    }

    @Test
    void playerCanCaptureOpponentPiece() {
        Game game = new Game();

        Board board = game.getBoard();

        board.getField(3, 1).setPiece(new Piece(PieceColor.BLACK));

        assertTrue(game.makeMove("A3-C5"));

        assertTrue(board.getField(3, 1).isEmpty());
    }
}