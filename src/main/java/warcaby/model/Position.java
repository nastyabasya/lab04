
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


    //// dodalam
    //dwie pozycje sa rowne, gdy maja ten sam wiersz i te sama kolumne
    @Override //nadpisujemy metode z klasy Object
    public boolean equals(Object other) { //potrzebne do porownywania list pozycji
        if (!(other instanceof Position)) { //to nie jest pozycja
            return false; //wiec nie sa rowne
        } //koniec sprawdzania typu

        Position position = (Position) other; //rzutujemy na Position

        return row == position.row && column == position.column; //porownujemy wspolrzedne
    } //koniec metody equals

    //rowne pozycje musza miec ten sam hashCode
    @Override //nadpisujemy metode z klasy Object
    public int hashCode() { //uzywane np. przez HashMap
        return row * 8 + column; //kazde pole planszy ma inny numer od 0 do 63
    } //koniec metody hashCode

    //zamienia pozycje na tekst, np. wiersz 2 i kolumna 0 to "A3"
    @Override //nadpisujemy metode z klasy Object
    public String toString() { //uzywane przy wypisywaniu ruchu
        char columnLetter = (char) ('A' + column); //0 -> A, 1 -> B, ...
        return "" + columnLetter + (row + 1); //litera kolumny i numer wiersza
    } //koniec metody toString
} //koniec klasy position
