
package warcaby.model; // pakiet z logiką gry

// Główna logika gry: pilnuje tury i sprawdza, czy ruch jest zgodny z zasadami.
// Klasa nie wie nic o sieci ani o konsoli.
public class Game { // początek klasy

    private Board board; // plansza z pionkami
    private PieceColor currentTurn; // kolor gracza, który ma teraz wykonać ruch
    private boolean gameOver; // czy gra się skończyła (przygotowane na kolejne iteracje)
    private PieceColor winner; // zwycięzca (przygotowane na kolejne iteracje)

    // Konstruktor: tworzy nową grę
    public Game() { // wywoływany przez new Game()
        board = new Board(); // nowa plansza z ustawionymi pionkami
        currentTurn = PieceColor.WHITE; // zaczynają białe
        gameOver = false; // gra trwa
        winner = null; // nie ma jeszcze zwycięzcy
    } // koniec konstruktora

    // Próbuje wykonać ruch zapisany jako tekst, np. "A3-B4".
    // Zwraca true, gdy ruch jest poprawny i został wykonany,
    // a false, gdy jest błędny (wtedy plansza się nie zmienia).
    public boolean makeMove(String move) { // move - tekst ruchu
        if (gameOver || move == null) { // gra skończona albo brak tekstu
            return false; // ruch odrzucony
        } // koniec sprawdzania

        String[] positions = move.split("-"); // dzielimy "A3-B4" na "A3" i "B4"

        if (positions.length != 2) { // muszą być dokładnie dwa pola
            return false; // zły format ruchu
        } // koniec sprawdzania formatu

        Position from = parsePosition(positions[0]); // pole początkowe
        Position to = parsePosition(positions[1]); // pole końcowe

        if (from == null || to == null) { // zły zapis albo pole poza planszą
            return false; // ruch odrzucony
        } // koniec sprawdzania pozycji

        Field fromField = board.getField(from.getRow(), from.getColumn()); // pole, z którego ruszamy
        Field toField = board.getField(to.getRow(), to.getColumn()); // pole, na które idziemy

        if (fromField == null || toField == null) { // dodatkowe zabezpieczenie: pole nie istnieje
            return false; // ruch odrzucony
        } // koniec sprawdzania pól

        if (fromField.isEmpty() || !toField.isEmpty()) { // na początku musi stać pionek, a pole końcowe musi być wolne
            return false; // ruch odrzucony
        } // koniec sprawdzania zajętości pól

        Piece piece = fromField.getPiece(); // pionek, którym ruszamy

        if (piece.getColor() != currentTurn) { // to nie jest pionek gracza, który ma turę
            return false; // ruch odrzucony
        } // koniec sprawdzania właściciela pionka

        if (!fromField.isDark() || !toField.isDark()) { // gra toczy się tylko na ciemnych polach
            return false; // ruch odrzucony
        } // koniec sprawdzania koloru pól

        int rowDifference = to.getRow() - from.getRow(); // różnica wierszy ze znakiem, bo ważny jest kierunek (przód/tył)
        int columnDifference = Math.abs(to.getColumn() - from.getColumn()); // różnica kolumn bez znaku, bo lewo/prawo nie ma znaczenia

        if (columnDifference != 1 && columnDifference != 2) { // 1 = zwykły ruch, 2 = bicie, reszta niedozwolona
            return false; // ruch odrzucony
        } // koniec sprawdzania odległości

        if (columnDifference == 1) { // zwykły ruch o jedno pole
            if (piece.getColor() == PieceColor.WHITE && rowDifference != 1) { // białe mogą iść tylko o wiersz w górę numeracji (+1)
                return false; // ruch odrzucony
            } // koniec sprawdzania białych

            if (piece.getColor() == PieceColor.BLACK && rowDifference != -1) { // czarne mogą iść tylko o wiersz w dół numeracji (-1)
                return false; // ruch odrzucony
            } // koniec sprawdzania czarnych
        } // koniec zwykłego ruchu

        if (columnDifference == 2) { // bicie pojedyncze: skok o dwa pola
            if (Math.abs(rowDifference) != 2) { // skok musi być po przekątnej (do przodu lub do tyłu)
                return false; // ruch odrzucony
            } // koniec sprawdzania przekątnej

            int middleRow = (from.getRow() + to.getRow()) / 2; // wiersz pola w środku skoku
            int middleColumn = (from.getColumn() + to.getColumn()) / 2; // kolumna pola w środku skoku

            Field middleField = board.getField(middleRow, middleColumn); // pole, nad którym przeskakujemy

            if (middleField.isEmpty()) { // w środku nie ma pionka
                return false; // nie ma czego zbić
            } // koniec sprawdzania pustego środka

            if (middleField.getPiece().getColor() == currentTurn) { // w środku stoi własny pionek
                return false; // własnego pionka nie można zbić
            } // koniec sprawdzania koloru zbijanego pionka

            middleField.setPiece(null); // usuwamy zbity pionek z planszy
        } // koniec bicia

        fromField.setPiece(null); // zabieramy pionek ze starego pola
        toField.setPiece(piece); // stawiamy go na nowym polu

        if (currentTurn == PieceColor.WHITE) { // ruch wykonały białe
            currentTurn = PieceColor.BLACK; // teraz kolej czarnych
        } else { // ruch wykonały czarne
            currentTurn = PieceColor.WHITE; // teraz kolej białych
        } // koniec zmiany tury

        return true; // ruch został wykonany
    } // koniec metody makeMove

    // Zamienia tekst, np. "A3", na pozycję (wiersz 2, kolumna 0)
    private Position parsePosition(String text) { // metoda pomocnicza, używana tylko w tej klasie
        if (text == null || text.length() != 2) { // zapis pola ma dokładnie dwa znaki
            return null; // zły zapis
        } // koniec sprawdzania długości

        char column = Character.toUpperCase(text.charAt(0)); // pierwszy znak to kolumna; mała litera też działa
        char row = text.charAt(1); // drugi znak to wiersz

        if (column < 'A' || column > 'H' || row < '1' || row > '8') { // pole poza planszą
            return null; // zły zapis
        } // koniec sprawdzania zakresu

        return new Position(row - '1', column - 'A'); // zamieniamy znaki na indeksy od 0: '3'-'1'=2, 'A'-'A'=0
    } // koniec metody parsePosition

    public Board getBoard() { // getter planszy
        return board; // zwracamy planszę
    } // koniec metody getBoard

    public PieceColor getCurrentTurn() { // getter aktualnej tury
        return currentTurn; // zwracamy kolor gracza, który ma ruch
    } // koniec metody getCurrentTurn

    public boolean isGameOver() { // pytanie: czy gra się skończyła?
        return gameOver; // w Iteracji 1 zawsze false
    } // koniec metody isGameOver

    public PieceColor getWinner() { // getter zwycięzcy
        return winner; // w Iteracji 1 zawsze null
    } // koniec metody getWinner

    // Zwraca planszę jako tekst: W - biały, B - czarny, kropka - puste ciemne pole
    public String getBoardAsString() { // używane przez serwer do wysłania planszy
        StringBuilder result = new StringBuilder(); // tu składamy cały tekst

        for (int row = 0; row < 8; row++) { // przechodzimy po wierszach
            result.append(row + 1).append(" "); // numer wiersza na początku linii

            for (int column = 0; column < 8; column++) { // przechodzimy po kolumnach
                Field field = board.getField(row, column); // aktualne pole

                if (field.isEmpty()) { // pole bez pionka
                    result.append(field.isDark() ? ". " : "  "); // ciemne pole to kropka, jasne to spacja
                } else if (field.getPiece().getColor() == PieceColor.WHITE) { // stoi biały pionek
                    result.append("W "); // W = white
                } else { // stoi czarny pionek
                    result.append("B "); // B = black
                } // koniec wyboru znaku
            } // koniec pętli po kolumnach

            result.append("\n"); // koniec wiersza, przechodzimy do nowej linii
        } // koniec pętli po wierszach

        result.append("  A B C D E F G H"); // litery kolumn pod planszą

        return result.toString(); // zwracamy gotowy tekst
    } // koniec metody getBoardAsString
} // koniec klasy Game
