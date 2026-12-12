
package warcaby.model;

// Jedno pole planszy
public class Field {

    private Position position;
    private boolean dark;
    private Piece piece;

    public Field(Position position, boolean dark) {
        this.position = position;
        this.dark = dark;
        this.piece = null;
    }

    public Position getPosition() {
        return position;
    }

    public boolean isDark() {
        return dark;
    }

    public Piece getPiece() {
        return piece;
    }

    public void setPiece(Piece piece) {
        this.piece = piece;
    }

    public boolean isEmpty() {
        return piece == null;
    }
}
