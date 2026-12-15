
package warcaby.model; // ten sam pakiet co testowane klasy

import org.junit.jupiter.api.Test; // adnotacja @Test z biblioteki JUnit 5

import static org.junit.jupiter.api.Assertions.*; // metody sprawdzające: assertTrue, assertFalse, assertEquals

// Testy jednostkowe zasad gry (bez sieci).
// Uwaga: w getField() indeksy liczymy od 0, np. getField(3, 1) to pole B4.
class GameTest { //pocztek klasy z testami

    // Grę zaczynają białe
    @Test
    void whiteStartsFirst() { //nazwa mowi co sprawdzamy
        Game game = new Game(); //nowa gra

        assertEquals(PieceColor.WHITE, game.getCurrentTurn()); //pierwsza tura nalezy do bialych
    } //koniec testu

    // Po poprawnym ruchu tura przechodzi na czarne
    @Test
    void whiteCanMakeMove() { //tura zmienia sie po ruchu
        Game game = new Game(); //nowa gra

        assertTrue(game.makeMove("A3-B4")); //biale wykonuja ruch
    }//koniec testu

    // Po poprawnym ruchu tura przechodzi na czarne
    @Test
    void turnChangesAfterMove() { // tura zmienia się po ruchu
        Game game = new Game(); // nowa gra

        game.makeMove("A3-B4");// białe wykonują ruch

        assertEquals(PieceColor.BLACK, game.getCurrentTurn()); //teraz kolej czarnych
    }

    // Czarne nie mogą zacząć gry
    @Test
    void wrongPlayerCannotMove() {// nie można grać poza swoją turą
        Game game = new Game();// nowa gra, tura białych

        assertFalse(game.makeMove("B6-A5"));// ruch czarnych jest odrzucony
    }

    // Ruch prosto do przodu (nie po przekątnej) jest odrzucany
    @Test
    void invalidMoveIsRejected() {// błędny ruch jest odrzucany
        Game game = new Game();// nowa gra

        assertFalse(game.makeMove("A3-A4"));// A4 to jasne pole w tej samej kolumnie
    }

    // Bicie pojedyncze: biały z A3 bije czarnego na B4 i staje na C5
    @Test
    void playerCanCaptureOpponentPiece() {// można zbić pionek przeciwnika
        Game game = new Game();// nowa gra

        Board board = game.getBoard();// pobieramy planszę, żeby ją przygotować

        board.getField(3, 1).setPiece(new Piece(PieceColor.BLACK));// stawiamy czarny pionek na B4

        assertTrue(game.makeMove("A3-C5"));// biały przeskakuje nad B4

        assertTrue(board.getField(3, 1).isEmpty());// zbity pionek zniknął z B4
    }

    // Ruch do tyłu jest odrzucany (uwaga: pole B2 jest tu dodatkowo zajęte)
    @Test
    void pieceCannotMoveBackwards() {// pionek nie może iść do tyłu
        Game game = new Game();// nowa gra

        assertFalse(game.makeMove("A3-B2"));// ruch z wiersza 3 do wiersza 2 jest odrzucony
    }

    // Nie można przeskoczyć nad pustym polem
    @Test
    void pieceCannotCaptureEmptyField() {// bicie wymaga pionka przeciwnika
        Game game = new Game();// nowa gra, pole B4 jest puste

        assertFalse(game.makeMove("A3-C5"));// nie ma czego zbić, więc ruch jest odrzucony
    }

    // Kolumna I nie istnieje, więc ruch jest odrzucany
    @Test
    void pieceCannotMoveOutsideBoard() {// nie można wyjść poza planszę
        Game game = new Game();// nowa gra

        assertFalse(game.makeMove("A3-I4"));// są tylko kolumny od A do H
    }

    // Na początku gry jest 12 białych pionków
    @Test
    void boardHas12WhitePieces() {// sprawdzamy liczbę białych
        Game game = new Game();// nowa gra
        int count = 0;// licznik białych pionków

        for (int row = 0; row < 8; row++) {// przechodzimy po wierszach
            for (int column = 0; column < 8; column++) {// przechodzimy po kolumnach
                Field field = game.getBoard().getField(row, column);// aktualne pole

                if (!field.isEmpty()// na polu stoi pionek
                        && field.getPiece().getColor() == PieceColor.WHITE) {// i jest biały
                    count++;// zwiększamy licznik
                }// koniec sprawdzania pola
            }// koniec pętli po kolumnach
        }// koniec pętli po wierszach

        assertEquals(12, count);// powinno być dokładnie 12
    }

    // Na początku gry jest 12 czarnych pionków
    @Test
    void boardHas12BlackPieces() {// sprawdzamy liczbę czarnych
        Game game = new Game(); // nowa gra
        int count = 0;// licznik czarnych pionków

        for (int row = 0; row < 8; row++) {// przechodzimy po wierszach
            for (int column = 0; column < 8; column++) {// przechodzimy po kolumnach
                Field field = game.getBoard().getField(row, column);// aktualne pole

                if (!field.isEmpty()// na polu stoi pionek
                        && field.getPiece().getColor() == PieceColor.BLACK) {// i jest czarny
                    count++;// zwiększamy licznik
                }// koniec sprawdzania pola
            }// koniec pętli po kolumnach
        }// koniec pętli po wierszach

        assertEquals(12, count);// powinno być dokładnie 12
    }

     // Kilka ruchów po kolei, na końcu czarny z A5 bije białego na B4 i staje na C3
    @Test
    void pieceCanCaptureBackwards() {// uwaga: dla czarnych A5-C3 to bicie w ich kierunku ruchu
        Game game = new Game();// nowa gra

        Board board = game.getBoard();// pobieramy planszę, żeby ją przygotować

        board.getField(3, 1).setPiece(new Piece(PieceColor.BLACK));// stawiamy czarny pionek na B4

        assertTrue(game.makeMove("A3-C5")); // biały bije czarnego na B4
        assertTrue(game.makeMove("B6-A5"));// zwykły ruch czarnych
        assertTrue(game.makeMove("C3-D4"));// ruch białych, który zwalnia pole C3

        board.getField(3, 1).setPiece(new Piece(PieceColor.WHITE));// stawiamy biały pionek na B4

        assertTrue(game.makeMove("A5-C3"));// czarny przeskakuje nad B4

        assertTrue(board.getField(3, 1).isEmpty());// biały pionek z B4 został zbity
    }// koniec testu
}// koniec klasy GameTest
