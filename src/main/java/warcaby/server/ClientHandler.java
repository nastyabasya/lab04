package warcaby.server; // pakiet z kodem serwera

import warcaby.model.Game; // logika gry
import warcaby.model.PieceColor; // kolory graczy

import java.io.BufferedReader; // czytanie tekstu linia po linii
import java.io.IOException; // wyjątek błędu wejścia/wyjścia
import java.io.InputStreamReader; // zamiana bajtów z sieci na znaki
import java.io.PrintWriter; // wysyłanie tekstu
import java.net.Socket; // gniazdo, czyli połączenie z graczem

//Obsługuje połączenie jednego gracza w osobnym wątku (Runnable)
public class ClientHandler implements Runnable {

    private final Socket socket; // połączenie z tym graczem
    private final PieceColor playerColor;
    private final Game game; // wspólna gra - ten sam obiekt dla obu graczy
    private final GameServer server;
    private final PrintWriter out; // wysyłanie wiadomości
    private final BufferedReader in; // odbieranie wiadomości

    public ClientHandler(Socket socket, PieceColor playerColor, Game game, GameServer server) throws IOException {
        this.socket = socket;
        this.playerColor = playerColor;
        this.game = game;
        this.server = server; // zapisujemy serwer
        this.out = new PrintWriter(socket.getOutputStream(), true); // true = wiadomość jest wysyłana od razu po
                                                                    // println()
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream())); // odczyt tekstu od gracza
    }

    public void sendMessage(String message) { // wysyła wiadomość tylko do tego gracza
        out.println(message); // jedna wiadomość = jedna linia
    }

    // Kod wątku: w pętli odbiera polecenia od gracza
    @Override // nadpisujemy metodę z interfejsu Runnable
    public void run() { // wywoływana po uruchomieniu wątku (start)
        try { // odczyt z sieci może zgłosić wyjątek
            String line; // ostatnio odebrana linia
            while ((line = in.readLine()) != null) { // czytamy linie, aż klient zamknie połączenie (null)
                String trimmed = line.trim(); // usuwamy spacje z brzegów

                if (trimmed.equalsIgnoreCase("QUIT")) { // gracz opuszcza grę
                    server.broadcast("INFO Player " + playerColor + " left the game."); // informujemy graczy
                    break; // kończymy pętlę
                } // koniec obsługi QUIT

                if (trimmed.toUpperCase().startsWith("MOVE ")) { // polecenie ruchu, np. "MOVE A3-B4"
                    String move = trimmed.substring(5).trim(); // odcinamy "MOVE " (5 znaków), zostaje "A3-B4"
                    handleMove(move); // sprawdzamy i wykonujemy ruch
                } else { // nieznane polecenie
                    sendMessage("ERROR Unknown command. Enter move (e.g., A3-B4) or QUIT."); // wysyłamy błąd tylko temu
                                                                                             // graczowi
                } // koniec rozpoznawania polecenia
            } // koniec pętli odbierania
        } catch (IOException e) { // połączenie zostało nagle przerwane
            server.broadcast("INFO Player " + playerColor + " disconnected."); // informujemy graczy
        } finally { // wykona się zawsze, także po błędzie
            closeConnection(); // zamykamy połączenie
        } // koniec bloku try
    } // koniec metody run

    // Sprawdza ruch gracza i wysyła wynik
    private void handleMove(String move) { // move - tekst ruchu, np. "A3-B4"
        synchronized (game) { // tylko jeden wątek naraz może używać gry
            if (game.isGameOver()) { // gra już się skończyła
                sendMessage("ERROR Game is already over."); // wysyłamy błąd
                return; // kończymy metodę
            } // koniec sprawdzania końca gry

            if (game.getCurrentTurn() != playerColor) { // to nie jest tura tego gracza
                sendMessage("ERROR It's not your turn."); // wysyłamy błąd
                return; // kończymy metodę
            } // koniec sprawdzania tury

            boolean isValid = game.makeMove(move); // klasa Game sprawdza zasady i wykonuje ruch
            if (!isValid) { // ruch jest niezgodny z zasadami
                sendMessage("ERROR Invalid move: " + move); // błąd dostaje tylko ten gracz
                return; // kończymy metodę
            } // koniec obsługi błędnego ruchu

            String boardText = game.getBoardAsString().replace("\n", "|"); // plansza w jednej linii, bo wiadomość to
                                                                           // jedna linia
            server.broadcast("BOARD " + boardText); // nową planszę dostają obaj gracze

            if (game.isGameOver()) { // w Iteracji 1 zawsze false (koniec gry będzie później)
                PieceColor winner = game.getWinner(); // pobieramy zwycięzcę
                server.broadcast("GAME_OVER Winner: " + winner); // wysyłamy wynik obu graczom
            } else { // gra trwa dalej
                server.broadcast("TURN " + game.getCurrentTurn()); // informujemy, czyja jest teraz tura
            } // koniec sprawdzania końca gry
        } // koniec bloku synchronized
    } // koniec metody handleMove

    public void closeConnection() { // zamyka połączenie z graczem
        try { // zamykanie może zgłosić wyjątek
            socket.close(); // zamykamy gniazdo
        } catch (IOException ignored) { // błąd przy zamykaniu nie ma już znaczenia
        } // koniec obsługi błędu
    }
}
