package warcaby.model; // ten sam pakiet co testowane klasy

import org.junit.jupiter.api.Test; // adnotacja @Test z biblioteki JUnit 5

import static org.junit.jupiter.api.Assertions.*; // metody sprawdzajace: assertTrue, assertFalse, assertEquals

// Testy jednostkowe zasad gry (bez sieci).
// Uwaga: w getField() indeksy liczymy od 0, np. getField(3, 1) to pole B4.
class GameTest { // poczatek klasy z testami

    // Metoda pomocnicza: stawia pionek na pustej planszy i go zwraca
    private Piece place(Board board, int row, int column, PieceColor color) { // row i column liczone od 0
        Piece piece = new Piece(color); // nowy pionek w podanym kolorze
        board.getField(row, column).setPiece(piece); // stawiamy go na polu
        return piece; // zwracamy pionek, zeby mozna bylo go sprawdzic
    } // koniec metody place

    // Metoda pomocnicza: stawia damke na pustej planszy
    private Piece placeKing(Board board, int row, int column, PieceColor color) { // row i column liczone od 0
        Piece piece = place(board, row, column, color); // najpierw zwykly pionek
        piece.promote(); // potem robimy z niego damke
        return piece; // zwracamy damke
    } // koniec metody placeKing

    // ===== Testy z Iteracji 1 =====

    // Gre zaczynaja biale
    @Test
    void whiteStartsFirst() { // nazwa mowi co sprawdzamy
        Game game = new Game(); // nowa gra

        assertEquals(PieceColor.WHITE, game.getCurrentTurn()); // pierwsza tura nalezy do bialych
    } // koniec testu

    // Biale moga wykonac poprawny ruch
    @Test
    void whiteCanMakeMove() { // zwykly ruch do przodu
        Game game = new Game(); // nowa gra

        assertTrue(game.makeMove("A3-B4")); // biale wykonuja ruch
    } // koniec testu

    // Po poprawnym ruchu tura przechodzi na czarne
    @Test
    void turnChangesAfterMove() { // tura zmienia sie po ruchu
        Game game = new Game(); // nowa gra

        game.makeMove("A3-B4"); // biale wykonuja ruch

        assertEquals(PieceColor.BLACK, game.getCurrentTurn()); // teraz kolej czarnych
    } // koniec testu

    // Czarne nie moga zaczac gry
    @Test
    void wrongPlayerCannotMove() { // nie mozna grac poza swoja tura
        Game game = new Game(); // nowa gra, tura bialych

        assertFalse(game.makeMove("B6-A5")); // ruch czarnych jest odrzucony
    } // koniec testu

    // Ruch prosto do przodu (nie po przekatnej) jest odrzucany
    @Test
    void invalidMoveIsRejected() { // bledny ruch jest odrzucany
        Game game = new Game(); // nowa gra

        assertFalse(game.makeMove("A3-A4")); // A4 to jasne pole w tej samej kolumnie
    } // koniec testu

    // Bicie pojedyncze: bialy z A3 bije czarnego na B4 i staje na C5
    @Test
    void playerCanCaptureOpponentPiece() { // mozna zbic pionek przeciwnika
        Game game = new Game(); // nowa gra

        Board board = game.getBoard(); // pobieramy plansze, zeby ja przygotowac

        board.getField(3, 1).setPiece(new Piece(PieceColor.BLACK)); // stawiamy czarny pionek na B4

        assertTrue(game.makeMove("A3-C5")); // bialy przeskakuje nad B4

        assertTrue(board.getField(3, 1).isEmpty()); // zbity pionek zniknal z B4
    } // koniec testu

    // Ruch do tylu jest odrzucany
    @Test
    void pieceCannotMoveBackwards() { // zwykly pionek nie moze isc do tylu
        Board board = new Board(true); // pusta plansza
        place(board, 3, 3, PieceColor.WHITE); // bialy pionek na D4
        place(board, 7, 7, PieceColor.BLACK); // czarny pionek na H8, zeby gra trwala
        Game game = new Game(board, PieceColor.WHITE); // tura bialych

        assertFalse(game.makeMove("D4-C3")); // ruch z wiersza 4 do wiersza 3 jest odrzucony
    } // koniec testu

    // Nie mozna przeskoczyc nad pustym polem
    @Test
    void pieceCannotCaptureEmptyField() { // bicie wymaga pionka przeciwnika
        Game game = new Game(); // nowa gra, pole B4 jest puste

        assertFalse(game.makeMove("A3-C5")); // nie ma czego zbic, wiec ruch jest odrzucony
    } // koniec testu

    // Kolumna I nie istnieje, wiec ruch jest odrzucany
    @Test
    void pieceCannotMoveOutsideBoard() { // nie mozna wyjsc poza plansze
        Game game = new Game(); // nowa gra

        assertFalse(game.makeMove("A3-I4")); // sa tylko kolumny od A do H
    } // koniec testu

    // Na poczatku gry jest 12 bialych pionkow
    @Test
    void boardHas12WhitePieces() { // sprawdzamy liczbe bialych
        Game game = new Game(); // nowa gra
        int count = 0; // licznik bialych pionkow

        for (int row = 0; row < 8; row++) { // przechodzimy po wierszach
            for (int column = 0; column < 8; column++) { // przechodzimy po kolumnach
                Field field = game.getBoard().getField(row, column); // aktualne pole

                if (!field.isEmpty() // na polu stoi pionek
                        && field.getPiece().getColor() == PieceColor.WHITE) { // i jest bialy
                    count++; // zwiekszamy licznik
                } // koniec sprawdzania pola
            } // koniec petli po kolumnach
        } // koniec petli po wierszach

        assertEquals(12, count); // powinno byc dokladnie 12
    } // koniec testu

    // Na poczatku gry jest 12 czarnych pionkow
    @Test
    void boardHas12BlackPieces() { // sprawdzamy liczbe czarnych
        Game game = new Game(); // nowa gra
        int count = 0; // licznik czarnych pionkow

        for (int row = 0; row < 8; row++) { // przechodzimy po wierszach
            for (int column = 0; column < 8; column++) { // przechodzimy po kolumnach
                Field field = game.getBoard().getField(row, column); // aktualne pole

                if (!field.isEmpty() // na polu stoi pionek
                        && field.getPiece().getColor() == PieceColor.BLACK) { // i jest czarny
                    count++; // zwiekszamy licznik
                } // koniec sprawdzania pola
            } // koniec petli po kolumnach
        } // koniec petli po wierszach

        assertEquals(12, count); // powinno byc dokladnie 12
    } // koniec testu

    // Zwykly pionek moze bic do tylu: bialy z C5 bije czarnego na B4 i staje na A3
    @Test
    void pieceCanCaptureBackwards() { // bicie do tylu jest dozwolone
        Board board = new Board(true); // pusta plansza
        place(board, 4, 2, PieceColor.WHITE); // bialy pionek na C5
        place(board, 3, 1, PieceColor.BLACK); // czarny pionek na B4
        place(board, 7, 7, PieceColor.BLACK); // czarny pionek na H8, zeby gra trwala
        Game game = new Game(board, PieceColor.WHITE); // tura bialych

        assertTrue(game.makeMove("C5-A3")); // bialy bije do tylu

        assertTrue(board.getField(3, 1).isEmpty()); // czarny pionek z B4 zostal zbity
    } // koniec testu

    // ===== Testy z Iteracji 2 =====

    // Zasada 5: bicie wielokrotne w jednym ruchu
    @Test
    void pieceCanCaptureTwoPiecesInOneMove() { // A1 bije B2 i D4, konczy na E5
        Board board = new Board(true); // pusta plansza
        place(board, 0, 0, PieceColor.WHITE); // bialy pionek na A1
        place(board, 1, 1, PieceColor.BLACK); // czarny pionek na B2
        place(board, 3, 3, PieceColor.BLACK); // czarny pionek na D4
        place(board, 7, 7, PieceColor.BLACK); // czarny pionek na H8, zeby gra trwala
        Game game = new Game(board, PieceColor.WHITE); // tura bialych

        assertTrue(game.makeMove("A1-C3-E5")); // dwa skoki w jednej turze

        assertTrue(board.getField(1, 1).isEmpty()); // pionek z B2 zostal zbity
        assertTrue(board.getField(3, 3).isEmpty()); // pionek z D4 zostal zbity
        assertFalse(board.getField(4, 4).isEmpty()); // bialy pionek stoi na E5
        assertEquals(PieceColor.BLACK, game.getCurrentTurn()); // tura zmienila sie dopiero po calym biciu
    } // koniec testu

    // Zasada 5: bicia wielokrotnego nie mozna przerwac w polowie
    @Test
    void multipleCaptureMustBeFinished() { // gracz musi kontynuowac skoki
        Board board = new Board(true); // pusta plansza
        place(board, 0, 0, PieceColor.WHITE); // bialy pionek na A1
        place(board, 1, 1, PieceColor.BLACK); // czarny pionek na B2
        place(board, 3, 3, PieceColor.BLACK); // czarny pionek na D4
        place(board, 7, 7, PieceColor.BLACK); // czarny pionek na H8
        Game game = new Game(board, PieceColor.WHITE); // tura bialych

        assertFalse(game.makeMove("A1-C3")); // samo pierwsze bicie to za malo
    } // koniec testu

    // Zasada 6: gdy mozna bic, zwykly ruch jest odrzucany
    @Test
    void captureIsMandatory() { // przymus bicia
        Board board = new Board(true); // pusta plansza
        place(board, 0, 0, PieceColor.WHITE); // bialy pionek na A1
        place(board, 0, 6, PieceColor.WHITE); // bialy pionek na G1
        place(board, 1, 1, PieceColor.BLACK); // czarny pionek na B2
        place(board, 7, 7, PieceColor.BLACK); // czarny pionek na H8
        Game game = new Game(board, PieceColor.WHITE); // tura bialych

        assertFalse(game.makeMove("G1-H2")); // zwykly ruch jest odrzucony, bo A1 moze bic
        assertTrue(game.makeMove("A1-C3")); // bicie jest przyjete
    } // koniec testu

    // Zasada 6: trzeba wybrac bicie z najwieksza liczba pionkow
    @Test
    void longestCaptureIsMandatory() { // dluzsze bicie ma pierwszenstwo
        Board board = new Board(true); // pusta plansza
        place(board, 0, 0, PieceColor.WHITE); // bialy pionek na A1 (moze zbic dwa pionki)
        place(board, 1, 1, PieceColor.BLACK); // czarny pionek na B2
        place(board, 3, 3, PieceColor.BLACK); // czarny pionek na D4
        place(board, 1, 7, PieceColor.WHITE); // bialy pionek na H2 (moze zbic jeden pionek)
        place(board, 2, 6, PieceColor.BLACK); // czarny pionek na G3
        place(board, 7, 7, PieceColor.BLACK); // czarny pionek na H8
        Game game = new Game(board, PieceColor.WHITE); // tura bialych

        assertFalse(game.makeMove("H2-F4")); // bicie jednego pionka jest odrzucone
        assertTrue(game.makeMove("A1-C3-E5")); // bicie dwoch pionkow jest przyjete
    } // koniec testu

    // Zasada 7: pionek, ktory konczy ruch w ostatnim wierszu, staje sie damka
    @Test
    void pieceIsPromotedOnLastRow() { // promocja na damke
        Board board = new Board(true); // pusta plansza
        Piece white = place(board, 6, 0, PieceColor.WHITE); // bialy pionek na A7
        place(board, 7, 7, PieceColor.BLACK); // czarny pionek na H8
        Game game = new Game(board, PieceColor.WHITE); // tura bialych

        assertFalse(white.isKing()); // przed ruchem to zwykly pionek

        assertTrue(game.makeMove("A7-B8")); // bialy wchodzi na ostatni wiersz

        assertTrue(white.isKing()); // po ruchu jest damka
    } // koniec testu

    // Zasada 7: przejscie przez ostatni wiersz w trakcie bicia nie daje promocji
    @Test
    void pieceIsNotPromotedWhenOnlyPassingLastRow() { // pionek konczy ruch na innym polu
        Board board = new Board(true); // pusta plansza
        Piece white = place(board, 5, 3, PieceColor.WHITE); // bialy pionek na D6
        place(board, 6, 4, PieceColor.BLACK); // czarny pionek na E7
        place(board, 6, 6, PieceColor.BLACK); // czarny pionek na G7
        place(board, 6, 0, PieceColor.BLACK); // czarny pionek na A7, zeby gra trwala
        Game game = new Game(board, PieceColor.WHITE); // tura bialych

        assertTrue(game.makeMove("D6-F8-H6")); // przez F8 (ostatni wiersz) tylko przeskakuje

        assertFalse(white.isKing()); // skonczyl na H6, wiec nie jest damka
    } // koniec testu

    // Zasada 8: damka moze isc o kilka pol
    @Test
    void kingCanMoveManyFields() { // ruch damki po przekatnej
        Board board = new Board(true); // pusta plansza
        placeKing(board, 0, 0, PieceColor.WHITE); // biala damka na A1
        place(board, 5, 7, PieceColor.BLACK); // czarny pionek na H6
        Game game = new Game(board, PieceColor.WHITE); // tura bialych

        assertTrue(game.makeMove("A1-E5")); // damka idzie o cztery pola

        assertFalse(board.getField(4, 4).isEmpty()); // damka stoi na E5
    } // koniec testu

    // Zasada 8: damka moze isc takze do tylu
    @Test
    void kingCanMoveBackwards() { // w przeciwienstwie do zwyklego pionka
        Board board = new Board(true); // pusta plansza
        placeKing(board, 4, 4, PieceColor.WHITE); // biala damka na E5
        place(board, 5, 7, PieceColor.BLACK); // czarny pionek na H6
        Game game = new Game(board, PieceColor.WHITE); // tura bialych

        assertTrue(game.makeMove("E5-B2")); // damka cofa sie o trzy pola
    } // koniec testu

    // Zasada 8: damka bije z daleka i laduje na dowolnym wolnym polu za pionkiem
    @Test
    void kingCanCaptureFromDistance() { // dalekosiezne bicie damki
        Board board = new Board(true); // pusta plansza
        placeKing(board, 0, 0, PieceColor.WHITE); // biala damka na A1
        place(board, 3, 3, PieceColor.BLACK); // czarny pionek na D4
        place(board, 6, 0, PieceColor.BLACK); // czarny pionek na A7, zeby gra trwala
        Game game = new Game(board, PieceColor.WHITE); // tura bialych

        assertTrue(game.makeMove("A1-G7")); // damka przeskakuje nad D4 i laduje dopiero na G7

        assertTrue(board.getField(3, 3).isEmpty()); // pionek z D4 zostal zbity
    } // koniec testu

    // Zasada 8: damka nie przeskoczy nad dwoma pionkami stojacymi jeden za drugim
    @Test
    void kingCannotJumpOverTwoPieces() { // drugi pionek blokuje skok
        Board board = new Board(true); // pusta plansza
        placeKing(board, 0, 0, PieceColor.WHITE); // biala damka na A1
        place(board, 3, 3, PieceColor.BLACK); // czarny pionek na D4
        place(board, 4, 4, PieceColor.BLACK); // czarny pionek na E5, tuz za D4
        Game game = new Game(board, PieceColor.WHITE); // tura bialych

        assertFalse(game.makeMove("A1-F6")); // skok nad dwoma pionkami jest odrzucony
    } // koniec testu

    // Zasada 9: gracz wygrywa, gdy przeciwnik straci wszystkie pionki
    @Test
    void playerWinsWhenOpponentHasNoPieces() { // wygrana przez zbicie ostatniego pionka
        Board board = new Board(true); // pusta plansza
        place(board, 0, 0, PieceColor.WHITE); // bialy pionek na A1
        place(board, 1, 1, PieceColor.BLACK); // jedyny czarny pionek na B2
        Game game = new Game(board, PieceColor.WHITE); // tura bialych

        assertTrue(game.makeMove("A1-C3")); // bialy bije ostatni czarny pionek

        assertTrue(game.isGameOver()); // gra sie skonczyla
        assertEquals(PieceColor.WHITE, game.getWinner()); // wygraly biale
        assertFalse(game.isDraw()); // to nie jest remis
    } // koniec testu

    // Zasada 9: gracz wygrywa, gdy przeciwnik nie moze wykonac zadnego ruchu
    @Test
    void playerWinsWhenOpponentIsBlocked() { // wygrana przez zablokowanie
        Board board = new Board(true); // pusta plansza
        place(board, 2, 0, PieceColor.BLACK); // czarny pionek na A3
        place(board, 1, 1, PieceColor.WHITE); // bialy pionek na B2 zajmuje jedyne pole ruchu
        place(board, 0, 2, PieceColor.WHITE); // bialy pionek na C1 zajmuje pole za B2, wiec bicia tez nie ma
        place(board, 1, 7, PieceColor.WHITE); // bialy pionek na H2, ktorym wykonamy ruch
        Game game = new Game(board, PieceColor.WHITE); // tura bialych

        assertTrue(game.makeMove("H2-G3")); // dowolny ruch bialych

        assertTrue(game.isGameOver()); // czarne nie maja ruchu, wiec gra sie skonczyla
        assertEquals(PieceColor.WHITE, game.getWinner()); // wygraly biale
    } // koniec testu

    // Zasada 9: gracz moze sie poddac
    @Test
    void playerCanResign() { // poddanie partii
        Game game = new Game(); // nowa gra

        game.resign(PieceColor.BLACK); // czarne sie poddaja

        assertTrue(game.isGameOver()); // gra sie skonczyla
        assertEquals(PieceColor.WHITE, game.getWinner()); // wygraly biale
        assertFalse(game.makeMove("A3-B4")); // po koncu gry nie mozna wykonac ruchu
    } // koniec testu

    // Zasada 9: remis po 15 ruchach damkami kazdego gracza bez bicia
    @Test
    void gameIsDrawnAfter15KingMoves() { // damki chodza w kolko, ale uklad nie powtarza sie trzy razy
        Board board = new Board(true); // pusta plansza
        placeKing(board, 0, 0, PieceColor.WHITE); // biala damka na A1
        placeKing(board, 2, 4, PieceColor.BLACK); // czarna damka na E3
        Game game = new Game(board, PieceColor.WHITE); // tura bialych

        String[] whiteMoves = { "A1-B2", "B2-C3", "C3-A1" }; // biala damka krazy po trzech polach
        String[] blackMoves = { "E3-F4", "F4-G5", "G5-H6", "H6-E3" }; // czarna damka krazy po czterech polach

        for (int i = 0; i < 15; i++) { // 15 ruchow kazdego gracza
            assertFalse(game.isGameOver()); // przed ruchem gra jeszcze trwa
            assertTrue(game.makeMove(whiteMoves[i % 3])); // ruch bialej damki
            assertTrue(game.makeMove(blackMoves[i % 4])); // ruch czarnej damki
        } // koniec petli

        assertTrue(game.isGameOver()); // po 30 ruchach gra sie skonczyla
        assertTrue(game.isDraw()); // remisem
        assertNull(game.getWinner()); // nikt nie wygral
    } // koniec testu

    // Zasada 9: remis, gdy ten sam uklad powtorzy sie trzy razy
    @Test
    void gameIsDrawnAfterThreefoldRepetition() { // damki chodza tam i z powrotem
        Board board = new Board(true); // pusta plansza
        placeKing(board, 0, 0, PieceColor.WHITE); // biala damka na A1
        placeKing(board, 2, 4, PieceColor.BLACK); // czarna damka na E3
        Game game = new Game(board, PieceColor.WHITE); // tura bialych (uklad poczatkowy - pierwszy raz)

        assertTrue(game.makeMove("A1-B2")); // biala damka idzie
        assertTrue(game.makeMove("E3-F4")); // czarna damka idzie
        assertTrue(game.makeMove("B2-A1")); // biala damka wraca
        assertTrue(game.makeMove("F4-E3")); // czarna damka wraca (uklad poczatkowy - drugi raz)

        assertFalse(game.isGameOver()); // dwa powtorzenia to jeszcze nie remis

        assertTrue(game.makeMove("A1-B2")); // biala damka idzie
        assertTrue(game.makeMove("E3-F4")); // czarna damka idzie
        assertTrue(game.makeMove("B2-A1")); // biala damka wraca
        assertTrue(game.makeMove("F4-E3")); // czarna damka wraca (uklad poczatkowy - trzeci raz)

        assertTrue(game.isGameOver()); // gra sie skonczyla
        assertTrue(game.isDraw()); // remisem
    } // koniec testu

    // Lista dozwolonych ruchow na poczatku gry (z niej korzysta GUI i bot)
    @Test
    void thereAre7LegalMovesAtStart() { // biale maja 7 mozliwych ruchow
        Game game = new Game(); // nowa gra

        assertEquals(7, game.getLegalMoves().size()); // 4 pionki w wierszu 3, skrajny ma tylko jeden ruch
    } // koniec testu

    // Damka jest oznaczona na planszy inna litera niz zwykly pionek
    @Test
    void kingIsShownWithDifferentLetter() { // Q - biala damka, K - czarna damka
        Board board = new Board(true); // pusta plansza
        placeKing(board, 0, 0, PieceColor.WHITE); // biala damka na A1
        placeKing(board, 7, 7, PieceColor.BLACK); // czarna damka na H8
        Game game = new Game(board, PieceColor.WHITE); // tura bialych

        assertTrue(game.getBoardAsString().contains("Q")); // jest biala damka
        assertTrue(game.getBoardAsString().contains("K")); // jest czarna damka
    } // koniec testu
} // koniec klasy GameTest