
package warcaby.model;

// Glowna logika gry
public class Game {

    private Board board;
    private PieceColor currentTurn;
    private boolean gameOver;
    private PieceColor winner;

    public Game() {
        board = new Board();
        currentTurn = PieceColor.WHITE;
        gameOver = false;
        winner = null;
    }

    public boolean makeMove(String move) {
        if (gameOver || move == null) {
            return false;
        }

        String[] positions = move.split("-");

        if (positions.length != 2) {
            return false;
        }

        Position from = parsePosition(positions[0]);
        Position to = parsePosition(positions[1]);

        if (from == null || to == null) {
            return false;
        }

        Field fromField = board.getField(from.getRow(), from.getColumn());
        Field toField = board.getField(to.getRow(), to.getColumn());

        if (fromField == null || toField == null) {
            return false;
        }

        if (fromField.isEmpty() || !toField.isEmpty()) {
            return false;
        }

        Piece piece = fromField.getPiece();

        if (piece.getColor() != currentTurn) {
            return false;
        }

        if (!fromField.isDark() || !toField.isDark()) {
            return false;
        }

        int rowDifference = to.getRow() - from.getRow();
        int columnDifference = Math.abs(to.getColumn() - from.getColumn());

        if (columnDifference != 1 && columnDifference != 2) {
            return false;
        }

        if (columnDifference == 1) {
            if (piece.getColor() == PieceColor.WHITE && rowDifference != 1) {
                return false;
            }

            if (piece.getColor() == PieceColor.BLACK && rowDifference != -1) {
                return false;
            }
        }

        if (columnDifference == 2) {
            if (Math.abs(rowDifference) != 2) {
                return false;
            }

            int middleRow = (from.getRow() + to.getRow()) / 2;
            int middleColumn = (from.getColumn() + to.getColumn()) / 2;

            Field middleField = board.getField(middleRow, middleColumn);

            if (middleField.isEmpty()) {
                return false;
            }

            if (middleField.getPiece().getColor() == currentTurn) {
                return false;
            }

            middleField.setPiece(null);
        }

        fromField.setPiece(null);
        toField.setPiece(piece);

        if (currentTurn == PieceColor.WHITE) {
            currentTurn = PieceColor.BLACK;
        } else {
            currentTurn = PieceColor.WHITE;
        }

        return true;
    }

    private Position parsePosition(String text) {
        if (text == null || text.length() != 2) {
            return null;
        }

        char column = Character.toUpperCase(text.charAt(0));
        char row = text.charAt(1);

        if (column < 'A' || column > 'H' || row < '1' || row > '8') {
            return null;
        }

        return new Position(row - '1', column - 'A');
    }

    public Board getBoard() {
        return board;
    }

    public PieceColor getCurrentTurn() {
        return currentTurn;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public PieceColor getWinner() {
        return winner;
    }

    public String getBoardAsString() {
        StringBuilder result = new StringBuilder();

        for (int row = 0; row < 8; row++) {
            result.append(row + 1).append(" ");

            for (int column = 0; column < 8; column++) {
                Field field = board.getField(row, column);

                if (field.isEmpty()) {
                    result.append(field.isDark() ? ". " : "  ");
                } else if (field.getPiece().getColor() == PieceColor.WHITE) {
                    result.append("W ");
                } else {
                    result.append("B ");
                }
            }

            result.append("\n");
        }

        result.append("  A B C D E F G H");

        return result.toString();
    }
}
