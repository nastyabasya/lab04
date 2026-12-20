
package warcaby.model; //pakiet z logika gry

// Plansza do gry w warcaby 8x8 pol
public class Board { //klasa board

    private Field[][] fields; //tablica dwuwymiarowa pol wiersz kolumna

    //konstruktor: tworzy plansze i ustawia pionki na pozycjach startowych
    public Board() { //wywolamy przez new board()
        this(false); //false = plansza nie jest pusta, ustawiamy pionki
    } //koniec konstruktora

    //konstruktor: empty = true tworzy plansze bez pionkow (przydatne w testach)
    public Board(boolean empty) { //wywolamy przez new board(true)
        fields = new Field[8][8]; //tworzymy tablice na 64 pola
        createFields(); //wypelniamy tablice polami

        if (!empty) { //plansza ma byc startowa
            placePieces(); //ustawiamy pionki
        } //koniec sprawdzania
    } //koniec konstruktora

    //tworzy wszystkie 64 pola planszy
    private void createFields() { //metoda pomocnicza uzywana tylko w tej klasie
        for (int row = 0; row < 8; row++) { //przechodzimy po wszystkich wierszach
            for (int column = 0; column < 8; column++) { //przechodzimy po wszystkich kolumnach
                Position position = new Position(row, column); //wspolrzedne tego pola
                boolean dark = (row + column) % 2 == 0; //pole jest ciemne, gdy suma wiersza i kolumny jest parzysta(np a1)

                fields[row][column] = new Field(position, dark); //zapisujemy nowe pole w tablicy
            }//koniec petli po kolumnach
        }//koniec petli po wierszach
    }// koniec metody createFields

    //ustawia po 12 pionkow kazdego gracza, tylko na ciemnych polach
    private void placePieces() { //metoda pomocznicza uzywana tylko w tej klasie
        for (int row = 0; row < 3; row++) {//biale wiersze 1-3(indeksy 0-2)
            for (int column = 0; column < 8; column++) { //wszyskie kolumny
                if (fields[row][column].isDark()) { //pionki stoja tylko na ciemnych polach
                    fields[row][column].setPiece( //stawiamy na tym polu
                        new Piece(PieceColor.WHITE) //nowy bialy pionek
                    ); //koniec wywolania setPice
                } //koniec sprawdzania koloru pola
            }//koniec petli po kolumnach
        }//koniec petli po wierszach bialych

        for (int row = 5; row < 8; row++) { //czarne: wiersze 6-8 (indeksy 5-7)
            for (int column = 0; column < 8; column++) { //wszystkie kolumny
                if (fields[row][column].isDark()) { //pionki stoja tylko na ciemnych polach
                    fields[row][column].setPiece( //stawiamy na tym polu
                        new Piece(PieceColor.BLACK) //nowy czarny pionek
                    ); //koniec wywolania setpiece
                } //koniec sprawdzania koloru pola
            } //koniec petli po kolumnach
        } //koniec petli po wierszach czarnych
    } //koniec metody placepieces

    //zwraca pole o podanych wspolrzednych
    public Field getField(int row, int column) { //indeksy od o do 7
        if (row < 0 || row >= 8 || column < 0 || column >= 8) { //wspolrzedne sa poza plansza
            return null; //takiego pola nie ma
        } //koniec sprawdzania granic

        return fields[row][column]; //zwracamy pole tablicy
    } //koniec metody getField
}//koniec klasy board
