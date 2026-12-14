
package warcaby.model; //pakiet z logika gry

// Pozycja na planszy (wiersz i kolumna liczone od 0 do 7 )
public class Position { //poczatek klasy

    private int row; //wiersz: 0 to wiersz "1" na planszy
    private int column; //kolumn: 0 to kolumna "A" na planszy

    public Position(int row, int column) { //konstruktor: zapisuje wspolrzedne
        this.row = row;//zapisujemy wiersz
        this.column = column; //zapisujemy kolumne 
    }//koniec komsturkora

    public int getRow() { //getter wiersza
        return row;//zwracamy numer wiersza
    } //kniec metody

    public int getColumn() { //getter kolumny
        return column; //zwracamy numer kolumny
    } //koniec metody getColumn
} //koniec klasy position
