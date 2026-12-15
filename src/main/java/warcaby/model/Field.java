
package warcaby.model; //pakiet z logika gry

// Jedno pole planszy
public class Field { //poczatek klasy

    private Position position; //polozenie pola na planszy
    private boolean dark; //true-pole ciemne ( mozna na nim grac) , false- pole jasne
    private Piece piece; //pionek stojacy na polu; null pznacza puste pole

    //konstruktor: nowe pole jest na poczatek puste
    public Field(Position position, boolean dark) { //dostajemy polozenie i kolor pola
        this.position = position; //zapisujemy polozenie
        this.dark = dark; //zapisujemy czy pole jest ciemne
        this.piece = null; //na razie nie ma pionka
    } //koniec konsttruktora

    public Position getPosition() { //getter polozenia
        return position; //zwracamy polozenie pola
    } //koniec metody

    public boolean isDark() { //pytanie czy pole jest ciemne
        return dark; //true albo false
    } //koniec metody

    public Piece getPiece() { //getter pionka
        return piece; //zwracamy pionek albo null
    } //koniec metody

    public void setPiece(Piece piece) { //ustawia pionek na polu
        this.piece = piece; //wartosc null usuwa pionek z pola
    }

    public boolean isEmpty() { //pytanie czy pole jest puste
        return piece == null; //puste gdy nie ma pionka
    } //koniec metody
} //koniec klasy field
