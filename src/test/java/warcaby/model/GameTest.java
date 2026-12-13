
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

    @Test
    void pieceCannotMoveBackwards() {
        Game game = new Game();

        assertFalse(game.makeMove("A3-B2"));
    }

    @Test
    void pieceCannotCaptureEmptyField() {
        Game game = new Game();

        assertFalse(game.makeMove("A3-C5"));
    }

    @Test
    void pieceCannotMoveOutsideBoard() {
        Game game = new Game();

        assertFalse(game.makeMove("A3-I4"));
    }

    @Test
    void boardHas12WhitePieces() {
        Game game = new Game();
        int count = 0;

        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                Field field = game.getBoard().getField(row, column);

                if (!field.isEmpty()
                        && field.getPiece().getColor() == PieceColor.WHITE) {
                    count++;
                }
            }
        }

        assertEquals(12, count);
    }

    @Test
    void boardHas12BlackPieces() {
        Game game = new Game();
        int count = 0;

        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                Field field = game.getBoard().getField(row, column);

                if (!field.isEmpty()
                        && field.getPiece().getColor() == PieceColor.BLACK) {
                    count++;
                }
            }
        }

        assertEquals(12, count);
    }

    @Test
    void pieceCanCaptureBackwards() {
        Game game = new Game();

        Board board = game.getBoard();

        board.getField(3, 1).setPiece(new Piece(PieceColor.BLACK));

        assertTrue(game.makeMove("A3-C5"));
        assertTrue(game.makeMove("B6-A5"));
        assertTrue(game.makeMove("C3-D4"));

        board.getField(3, 1).setPiece(new Piece(PieceColor.WHITE));

        assertTrue(game.makeMove("A5-C3"));

        assertTrue(board.getField(3, 1).isEmpty());
    }
}
