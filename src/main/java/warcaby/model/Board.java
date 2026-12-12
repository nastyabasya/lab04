
package warcaby.model;

// Plansza do gry w warcaby
public class Board {

    private Field[][] fields;

    public Board() {
        fields = new Field[8][8];
        createFields();
        placePieces();
    }

    private void createFields() {
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                Position position = new Position(row, column);
                boolean dark = (row + column) % 2 == 0;

                fields[row][column] = new Field(position, dark);
            }
        }
    }

    private void placePieces() {
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 8; column++) {
                if (fields[row][column].isDark()) {
                    fields[row][column].setPiece(
                        new Piece(PieceColor.WHITE)
                    );
                }
            }
        }

        for (int row = 5; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                if (fields[row][column].isDark()) {
                    fields[row][column].setPiece(
                        new Piece(PieceColor.BLACK)
                    );
                }
            }
        }
    }

    public Field getField(int row, int column) {
        if (row < 0 || row >= 8 || column < 0 || column >= 8) {
            return null;
        }

        return fields[row][column];
    }
}
