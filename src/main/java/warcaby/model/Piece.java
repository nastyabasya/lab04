
package warcaby.model;

// Pojedynczy pionek
public class Piece {

    private PieceColor color;

    public Piece(PieceColor color) {
        this.color = color;
    }

    public PieceColor getColor() {
        return color;
    }
}
