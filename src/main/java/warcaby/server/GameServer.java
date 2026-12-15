package warcaby.server; // pakiet z kodem serwera

import warcaby.model.Game; // logika gry
import warcaby.model.PieceColor; // kolory graczy

import java.io.IOException; // wyjątek błędu wejścia/wyjścia
import java.net.ServerSocket; // gniazdo serwera, które czeka na klientów
import java.net.Socket; // połączenie z jednym klientem
import java.util.ArrayList; // lista o zmiennej długości
import java.util.List; // interfejs listy

// Serwer gry obsługujący dwóch graczy przez gniazda sieciowe
public class GameServer {

    private final int port; // pport serwera (0 = dowolny wolny port)
    private final List<ClientHandler> clients = new ArrayList<>(); // lista graczy
    private ServerSocket serverSocket; // gniazdo, które czeka na połączenia
    private int boundPort; // faktyczny numer portu (potrzebny w testach)

    public GameServer(int port) { // konstruktor: zapisuje numer portu, start w start()
        this.port = port;
    }

    // Uruchamia serwer, czeka na dwóch graczy i rozpoczyna grę
    public void start() throws IOException {
        serverSocket = new ServerSocket(port); // otwieramy port
        boundPort = serverSocket.getLocalPort(); // zapamiętujemy prawdziwy numer portu
        System.out.println("Server started on port: " + boundPort);

        Game game = new Game(); // gra wspólna dla obu graczy

        Socket whiteSocket = serverSocket.accept(); // czekanie na 1. gracza (blokuje wątek
        ClientHandler whiteHandler = new ClientHandler(whiteSocket, PieceColor.WHITE, game, this);
        clients.add(whiteHandler);
        whiteHandler.sendMessage("WELCOME WHITE");
        whiteHandler.sendMessage("INFO You are playing as white (WHITE). Waiting for the second player...");
        new Thread(whiteHandler).start(); // uruchamiamy osobny wątek dla białych
        System.out.println("Player 1 (WHITE) connected.");

        Socket blackSocket = serverSocket.accept(); // czekanie na 2. gracza
        ClientHandler blackHandler = new ClientHandler(blackSocket, PieceColor.BLACK, game, this);
        clients.add(blackHandler);
        blackHandler.sendMessage("WELCOME BLACK");
        blackHandler.sendMessage("INFO You are playing as black (BLACK).");
        new Thread(blackHandler).start(); // uruchamiamy osobny wątek dla czarnych
        System.out.println("Player 2 (BLACK) connected.");

        broadcast("INFO Both players are ready. Starting the game!");
        String boardText = game.getBoardAsString().replace("\n", "|"); // plansza w jednej linii, bo wiadomość to jedna
                                                                       // linia
        broadcast("BOARD " + boardText); // wysyłamy planszę startową
        broadcast("TURN " + game.getCurrentTurn()); // informujemy, kto ma ruch
    } // koniec metody start

    // Wysyła wiadomość do wszystkich graczy (synchronized zapobiega kolizji wątków)
    public synchronized void broadcast(String message) {
        for (ClientHandler client : clients) { // przechodzimy po wszystkich graczach
            client.sendMessage(message); // wysyłamy wiadomość do gracza
        }
    }

    public int getBoundPort() { // getter portu (używany w testach)
        return boundPort; // 0, dopóki serwer nie wystartuje
    }

    // Zatrzymuje serwer (używane w testach)
    public void stop() { // zamyka wszystkie połączenia
        for (ClientHandler client : clients) { // przechodzimy po wszystkich graczach
            client.closeConnection(); // zamykamy połączenie z graczem
        } // koniec pętli
        try { // zamykanie może zgłosić wyjątek
            if (serverSocket != null && !serverSocket.isClosed()) { // gniazdo istnieje i jest otwarte
                serverSocket.close(); // zwalniamy port
            } // koniec sprawdzania
        } catch (IOException ignored) { // błąd przy zamykaniu nie ma już znaczenia
        } // koniec obsługi błędu
    } // koniec metody stop

    // Uruchomienie serwera; jako argument można podać numer portu
    public static void main(String[] args) { // args - argumenty z wiersza poleceń
        int port = 8888; // port domyślny
        if (args.length > 0) { // podano argument
            port = Integer.parseInt(args[0]); // zamieniamy tekst na liczbę
        } // koniec sprawdzania argumentu

        GameServer server = new GameServer(port); // tworzymy serwer
        try { // start może zgłosić wyjątek
            server.start(); // uruchamiamy serwer
        } catch (IOException e) { // np. port jest już zajęty
            System.out.println("Server error: " + e.getMessage()); // wypisujemy opis błędu
        }
    }
}
