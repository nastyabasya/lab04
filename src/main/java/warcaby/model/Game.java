package warcaby.model; // pakiet z logika gry

import java.util.ArrayList; // lista o zmiennej dlugosci
import java.util.HashMap; // mapa: klucz -> wartosc
import java.util.List; // interfejs listy
import java.util.Map; // interfejs mapy

// Glowna logika gry: pilnuje tury i sprawdza, czy ruch jest zgodny z zasadami.
// Klasa nie wie nic o sieci ani o konsoli.
public class Game { // poczatek klasy

    // remis po 15 ruchach damkami kazdego gracza, czyli po 30 ruchach lacznie
    private static final int KING_MOVES_LIMIT = 30;

    // cztery kierunki po przekatnej: {zmiana wiersza, zmiana kolumny}
    private static final int[][] DIRECTIONS = { { 1, 1 }, { 1, -1 }, { -1, 1 }, { -1, -1 } };

    private Board board; // plansza z pionkami
    private PieceColor currentTurn; // kolor gracza, ktory ma teraz wykonac ruch
    private boolean gameOver; // czy gra sie skonczyla
    private PieceColor winner; // zwyciezca; null, gdy gra trwa albo jest remis
    private boolean draw; // czy gra skonczyla sie remisem
    private int kingMovesCounter; // ile ruchow damkami z rzedu bez bicia i bez ruchu pionkiem
    private Map<String, Integer> positionsCounter; // ile razy wystapil kazdy uklad planszy

    // Konstruktor: tworzy nowa gre z plansza startowa
    public Game() { // wywolywany przez new Game()
        this(new Board(), PieceColor.WHITE); // plansza startowa, zaczynaja biale
    } // koniec konstruktora

    // Konstruktor: gra z podana plansza i tura (przydatne w testach)
    public Game(Board board, PieceColor currentTurn) { // np. new Game(new Board(true), PieceColor.WHITE)
        this.board = board; // zapisujemy plansze
        this.currentTurn = currentTurn; // zapisujemy, kto zaczyna
        this.gameOver = false; // gra trwa
        this.winner = null; // nie ma jeszcze zwyciezcy
        this.draw = false; // nie ma remisu
        this.kingMovesCounter = 0; // nie bylo jeszcze ruchow damkami
        this.positionsCounter = new HashMap<>(); // pusta mapa ukladow
        rememberPosition(); // uklad poczatkowy tez sie liczy
    } // koniec konstruktora

    // Probuje wykonac ruch zapisany jako tekst, np. "A3-B4" albo "A3-C5-E7" (bicie wielokrotne).
    // Zwraca true, gdy ruch jest poprawny i zostal wykonany,
    // a false, gdy jest bledny (wtedy plansza sie nie zmienia).
    public boolean makeMove(String moveText) { // moveText - tekst ruchu
        if (gameOver || moveText == null) { // gra skonczona albo brak tekstu
            return false; // ruch odrzucony
        } // koniec sprawdzania

        String[] parts = moveText.split("-"); // dzielimy "A3-C5-E7" na "A3", "C5", "E7"

        if (parts.length < 2) { // musza byc co najmniej dwa pola
            return false; // zly format ruchu
        } // koniec sprawdzania formatu

        List<Position> path = new ArrayList<>(); // droga ruchu jako lista pozycji

        for (String part : parts) { // przechodzimy po kolejnych polach
            Position position = parsePosition(part.trim()); // zamieniamy tekst na pozycje

            if (position == null) { // zly zapis albo pole poza plansza
                return false; // ruch odrzucony
            } // koniec sprawdzania pozycji

            path.add(position); // dodajemy pole do drogi
        } // koniec petli

        Move move = findLegalMove(path); // szukamy takiego ruchu wsrod dozwolonych

        if (move == null) { // nie ma takiego ruchu
            return false; // ruch odrzucony
        } // koniec sprawdzania

        executeMove(move); // wykonujemy ruch na planszy

        return true; // ruch zostal wykonany
    } // koniec metody makeMove

    // Zwraca wszystkie dozwolone ruchy gracza, ktory ma teraz ture.
    // Z tej metody korzysta makeMove, a takze GUI (podswietlanie) i bot.
    public List<Move> getLegalMoves() { // lista dozwolonych ruchow
        List<Move> captures = new ArrayList<>(); // wszystkie mozliwe bicia
        List<Move> simpleMoves = new ArrayList<>(); // wszystkie zwykle ruchy

        if (gameOver) { // po koncu gry nie ma ruchow
            return simpleMoves; // pusta lista
        } // koniec sprawdzania

        for (int row = 0; row < 8; row++) { // przechodzimy po wierszach
            for (int column = 0; column < 8; column++) { // przechodzimy po kolumnach
                Field field = board.getField(row, column); // aktualne pole

                if (field.isEmpty() || field.getPiece().getColor() != currentTurn) { // puste pole albo pionek przeciwnika
                    continue; // idziemy do nastepnego pola
                } // koniec sprawdzania

                Piece piece = field.getPiece(); // pionek gracza, ktory ma ture
                Position start = new Position(row, column); // pole, na ktorym stoi

                List<Position> path = new ArrayList<>(); // droga bicia
                path.add(start); // zaczyna sie od pola startowego

                field.setPiece(null); // na czas szukania zdejmujemy pionek, zeby sam sobie nie przeszkadzal
                findCaptures(piece, start, path, new ArrayList<>(), captures); // szukamy bic tym pionkiem
                field.setPiece(piece); // stawiamy pionek z powrotem

                addSimpleMoves(piece, start, simpleMoves); // szukamy zwyklych ruchow tym pionkiem
            } // koniec petli po kolumnach
        } // koniec petli po wierszach

        if (captures.isEmpty()) { // nie ma zadnego bicia
            return simpleMoves; // wolno wykonac zwykly ruch
        } // koniec sprawdzania

        int max = 0; // najwieksza liczba zbitych pionkow

        for (Move move : captures) { // przechodzimy po biciach
            if (move.getCaptured().size() > max) { // to bicie zbija wiecej
                max = move.getCaptured().size(); // zapamietujemy nowa najwieksza liczbe
            } // koniec sprawdzania
        } // koniec petli

        List<Move> bestCaptures = new ArrayList<>(); // tylko bicia z najwieksza liczba pionkow

        for (Move move : captures) { // przechodzimy po biciach jeszcze raz
            if (move.getCaptured().size() == max) { // to jest jedno z najlepszych bic
                bestCaptures.add(move); // dodajemy je do wyniku
            } // koniec sprawdzania
        } // koniec petli

        return bestCaptures; // bicie jest obowiazkowe, wiec zwracamy tylko bicia
    } // koniec metody getLegalMoves

    // Gracz o podanym kolorze poddaje partie
    public void resign(PieceColor color) { // color - kolor gracza, ktory sie poddaje
        if (gameOver) { // gra juz sie skonczyla
            return; // nic nie robimy
        } // koniec sprawdzania

        gameOver = true; // koniec gry
        winner = opposite(color); // wygrywa przeciwnik
    } // koniec metody resign

    // Szuka wsrod dozwolonych ruchow takiego, ktory ma podana droge
    private Move findLegalMove(List<Position> path) { // metoda pomocnicza
        for (Move move : getLegalMoves()) { // przechodzimy po dozwolonych ruchach
            if (move.getPath().equals(path)) { // droga jest taka sama
                return move; // znalezlismy ruch
            } // koniec sprawdzania
        } // koniec petli

        return null; // takiego ruchu nie ma
    } // koniec metody findLegalMove

    // Dodaje do listy zwykle ruchy (bez bicia) jednego pionka
    private void addSimpleMoves(Piece piece, Position from, List<Move> result) { // metoda pomocnicza
        int forward = piece.getColor() == PieceColor.WHITE ? 1 : -1; // biale ida w gore numeracji, czarne w dol

        for (int[] direction : DIRECTIONS) { // sprawdzamy cztery kierunki
            if (!piece.isKing() && direction[0] != forward) { // zwykly pionek nie moze isc do tylu
                continue; // pomijamy ten kierunek
            } // koniec sprawdzania kierunku

            int row = from.getRow() + direction[0]; // wiersz sasiedniego pola
            int column = from.getColumn() + direction[1]; // kolumna sasiedniego pola

            while (isEmptyField(row, column)) { // idziemy, dopoki pola sa wolne
                List<Position> path = new ArrayList<>(); // droga zwyklego ruchu
                path.add(from); // pole startowe
                path.add(new Position(row, column)); // pole koncowe
                result.add(new Move(path, new ArrayList<>())); // zwykly ruch nic nie zbija

                if (!piece.isKing()) { // zwykly pionek idzie tylko o jedno pole
                    break; // konczymy ten kierunek
                } // koniec sprawdzania

                row += direction[0]; // damka idzie dalej: nastepny wiersz
                column += direction[1]; // nastepna kolumna
            } // koniec petli
        } // koniec petli po kierunkach
    } // koniec metody addSimpleMoves

    // Szuka wszystkich bic jednego pionka (rekurencja).
    // current - pole, na ktorym pionek teraz stoi
    // path - pola, przez ktore pionek juz przeszedl
    // captured - pionki zbite do tej pory (stoja na planszy az do konca ruchu)
    // result - lista, do ktorej dodajemy gotowe bicia
    private void findCaptures(Piece piece, Position current, List<Position> path,
            List<Position> captured, List<Move> result) { // metoda pomocnicza
        boolean found = false; // czy z tego pola da sie bic dalej

        for (int[] direction : DIRECTIONS) { // bic mozna we wszystkich czterech kierunkach
            int row = current.getRow() + direction[0]; // wiersz sasiedniego pola
            int column = current.getColumn() + direction[1]; // kolumna sasiedniego pola

            if (piece.isKing()) { // damka bije z dowolnej odleglosci
                while (isEmptyField(row, column)) { // przechodzimy przez wolne pola
                    row += direction[0]; // nastepny wiersz
                    column += direction[1]; // nastepna kolumna
                } // koniec petli
            } // koniec sprawdzania damki

            Field enemyField = board.getField(row, column); // pole, na ktorym moze stac przeciwnik

            if (enemyField == null || enemyField.isEmpty()) { // koniec planszy albo puste pole
                continue; // w tym kierunku nie ma czego bic
            } // koniec sprawdzania

            if (enemyField.getPiece().getColor() == piece.getColor()) { // stoi tam wlasny pionek
                continue; // wlasnego pionka nie mozna zbic
            } // koniec sprawdzania koloru

            Position enemy = new Position(row, column); // pozycja pionka przeciwnika

            if (captured.contains(enemy)) { // ten pionek zostal juz zbity w tym ruchu
                continue; // nie mozna przeskoczyc dwa razy nad tym samym pionkiem
            } // koniec sprawdzania

            int landingRow = row + direction[0]; // wiersz pola za zbijanym pionkiem
            int landingColumn = column + direction[1]; // kolumna pola za zbijanym pionkiem

            while (isEmptyField(landingRow, landingColumn)) { // pole za pionkiem musi byc wolne
                found = true; // znalezlismy bicie
                Position landing = new Position(landingRow, landingColumn); // pole, na ktorym ladujemy

                path.add(landing); // dopisujemy pole do drogi
                captured.add(enemy); // dopisujemy zbity pionek
                findCaptures(piece, landing, path, captured, result); // szukamy dalszych bic z nowego pola
                path.remove(path.size() - 1); // cofamy sie: usuwamy ostatnie pole
                captured.remove(captured.size() - 1); // i ostatni zbity pionek

                if (!piece.isKing()) { // zwykly pionek laduje tylko tuz za zbitym pionkiem
                    break; // konczymy ten kierunek
                } // koniec sprawdzania

                landingRow += direction[0]; // damka moze wyladowac dalej: nastepny wiersz
                landingColumn += direction[1]; // nastepna kolumna
            } // koniec petli
        } // koniec petli po kierunkach

        if (!found && !captured.isEmpty()) { // nie da sie bic dalej, a cos juz zbilismy
            result.add(new Move(new ArrayList<>(path), new ArrayList<>(captured))); // zapisujemy kopie gotowego bicia
        } // koniec sprawdzania
    } // koniec metody findCaptures

    // Wykonuje sprawdzony ruch na planszy i sprawdza koniec gry
    private void executeMove(Move move) { // metoda pomocnicza
        Position from = move.getStart(); // pole poczatkowe
        Position to = move.getEnd(); // pole koncowe

        Field fromField = board.getField(from.getRow(), from.getColumn()); // pole, z ktorego ruszamy
        Piece piece = fromField.getPiece(); // pionek, ktorym ruszamy
        boolean kingMove = piece.isKing(); // czy ruch wykonuje damka (sprawdzamy przed promocja)

        fromField.setPiece(null); // zabieramy pionek ze starego pola

        for (Position position : move.getCaptured()) { // przechodzimy po zbitych pionkach
            board.getField(position.getRow(), position.getColumn()).setPiece(null); // zdejmujemy je dopiero po calym ruchu
        } // koniec petli

        board.getField(to.getRow(), to.getColumn()).setPiece(piece); // stawiamy pionek na nowym polu

        if (!piece.isKing()) { // promocja dotyczy tylko zwyklego pionka
            if (piece.getColor() == PieceColor.WHITE && to.getRow() == 7) { // bialy skonczyl ruch w ostatnim wierszu
                piece.promote(); // staje sie damka
            } // koniec sprawdzania bialych

            if (piece.getColor() == PieceColor.BLACK && to.getRow() == 0) { // czarny skonczyl ruch w pierwszym wierszu
                piece.promote(); // staje sie damka
            } // koniec sprawdzania czarnych
        } // koniec promocji

        if (kingMove && !move.isCapture()) { // ruch damka bez bicia
            kingMovesCounter++; // zwiekszamy licznik
        } else { // bylo bicie albo ruch zwyklym pionkiem
            kingMovesCounter = 0; // liczymy od nowa
        } // koniec licznika

        currentTurn = opposite(currentTurn); // zmiana tury

        if (getLegalMoves().isEmpty()) { // przeciwnik nie ma pionkow albo nie moze sie ruszyc
            gameOver = true; // koniec gry
            winner = opposite(currentTurn); // wygrywa gracz, ktory wlasnie wykonal ruch
            return; // konczymy metode
        } // koniec sprawdzania wygranej

        if (kingMovesCounter >= KING_MOVES_LIMIT) { // za duzo ruchow damkami z rzedu
            gameOver = true; // koniec gry
            draw = true; // remis
            return; // konczymy metode
        } // koniec sprawdzania remisu

        if (rememberPosition() >= 3) { // ten sam uklad wystapil trzeci raz
            gameOver = true; // koniec gry
            draw = true; // remis
        } // koniec sprawdzania powtorzen
    } // koniec metody executeMove

    // Zapamietuje aktualny uklad planszy i zwraca, ile razy juz wystapil
    private int rememberPosition() { // metoda pomocnicza
        String key = getBoardAsString() + currentTurn; // uklad = plansza + kto ma ruch
        int count = positionsCounter.getOrDefault(key, 0) + 1; // poprzednia liczba plus jeden

        positionsCounter.put(key, count); // zapisujemy nowa liczbe

        return count; // zwracamy liczbe wystapien
    } // koniec metody rememberPosition

    // Sprawdza, czy pole istnieje i jest wolne
    private boolean isEmptyField(int row, int column) { // metoda pomocnicza
        Field field = board.getField(row, column); // null, gdy pole jest poza plansza

        return field != null && field.isEmpty(); // pole na planszy i bez pionka
    } // koniec metody isEmptyField

    // Zwraca kolor przeciwnika
    private PieceColor opposite(PieceColor color) { // metoda pomocnicza
        if (color == PieceColor.WHITE) { // dla bialych
            return PieceColor.BLACK; // przeciwnikiem sa czarne
        } // koniec sprawdzania

        return PieceColor.WHITE; // dla czarnych przeciwnikiem sa biale
    } // koniec metody opposite

    // Zamienia tekst, np. "A3", na pozycje (wiersz 2, kolumna 0)
    private Position parsePosition(String text) { // metoda pomocnicza, uzywana tylko w tej klasie
        if (text == null || text.length() != 2) { // zapis pola ma dokladnie dwa znaki
            return null; // zly zapis
        } // koniec sprawdzania dlugosci

        char column = Character.toUpperCase(text.charAt(0)); // pierwszy znak to kolumna; mala litera tez dziala
        char row = text.charAt(1); // drugi znak to wiersz

        if (column < 'A' || column > 'H' || row < '1' || row > '8') { // pole poza plansza
            return null; // zly zapis
        } // koniec sprawdzania zakresu

        return new Position(row - '1', column - 'A'); // zamieniamy znaki na indeksy od 0: '3'-'1'=2, 'A'-'A'=0
    } // koniec metody parsePosition

    public Board getBoard() { // getter planszy
        return board; // zwracamy plansze
    } // koniec metody getBoard

    public PieceColor getCurrentTurn() { // getter aktualnej tury
        return currentTurn; // zwracamy kolor gracza, ktory ma ruch
    } // koniec metody getCurrentTurn

    public boolean isGameOver() { // pytanie: czy gra sie skonczyla?
        return gameOver; // true po wygranej, remisie albo poddaniu
    } // koniec metody isGameOver

    public PieceColor getWinner() { // getter zwyciezcy
        return winner; // null, gdy gra trwa albo jest remis
    } // koniec metody getWinner

    public boolean isDraw() { // pytanie: czy gra skonczyla sie remisem?
        return draw; // true albo false
    } // koniec metody isDraw

    // Zwraca plansze jako tekst:
    // W - bialy pionek, B - czarny pionek, Q - biala damka, K - czarna damka, kropka - puste ciemne pole
    public String getBoardAsString() { // uzywane przez serwer do wyslania planszy
        StringBuilder result = new StringBuilder(); // tu skladamy caly tekst

        for (int row = 0; row < 8; row++) { // przechodzimy po wierszach
            result.append(row + 1).append(" "); // numer wiersza na poczatku linii

            for (int column = 0; column < 8; column++) { // przechodzimy po kolumnach
                Field field = board.getField(row, column); // aktualne pole

                if (field.isEmpty()) { // pole bez pionka
                    result.append(field.isDark() ? ". " : "  "); // ciemne pole to kropka, jasne to spacja
                } else if (field.getPiece().getColor() == PieceColor.WHITE) { // stoi bialy pionek
                    result.append(field.getPiece().isKing() ? "Q " : "W "); // Q = biala damka, W = bialy pionek
                } else { // stoi czarny pionek
                    result.append(field.getPiece().isKing() ? "K " : "B "); // K = czarna damka, B = czarny pionek
                } // koniec wyboru znaku
            } // koniec petli po kolumnach

            result.append("\n"); // koniec wiersza, przechodzimy do nowej linii
        } // koniec petli po wierszach

        result.append("  A B C D E F G H"); // litery kolumn pod plansza

        return result.toString(); // zwracamy gotowy tekst
    } // koniec metody getBoardAsString
} // koniec klasy Game