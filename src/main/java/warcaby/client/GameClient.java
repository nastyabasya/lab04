package warcaby.client; // pakiet z kodem klienta

import java.io.BufferedReader; // czytanie tekstu linia po linii
import java.io.IOException; // wyjątek błędu wejścia/wyjścia (np. brak połączenia)
import java.io.InputStreamReader; // zamiana bajtów z sieci na znaki
import java.io.PrintWriter; // wysyłanie tekstu
import java.net.Socket; // gniazdo, czyli połączenie z serwerem
import java.util.Scanner; // czytanie z klawiatury

//Klient gry łączący się z serwerem (nie sprawdza zasad, tylko wysyła ruchy)
public class GameClient {

    private final ConsoleBoardRenderer renderer = new ConsoleBoardRenderer(); // obiekt, który rysuje planszę w konsoli
    private String myColor = ""; // kolor gracza (WHITE albo BLACK), otrzymany od serwera

    // Łączy się z serwerem i wysyła to, co wpisze gracz
    public void start(String host, int port) {
        try ( // try-with-resources: wszystko w nawiasie zamknie się automatycznie
                Socket socket = new Socket(host, port);
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true); // wysyłanie do serwera; true =
                                                                                   // wyślij od razu po println()
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream())); // odbieranie
                                                                                                        // wiadomości z
                                                                                                        // serwera
                Scanner scanner = new Scanner(System.in)) {
            Thread listenerThread = new Thread(() -> listenToServer(in)); // wątek, który odbiera wiadomości z serwera
            listenerThread.setDaemon(true); // wątek daemon nie blokuje zakończenia programu
            listenerThread.start(); // uruchamiamy wątek

            while (scanner.hasNextLine()) { // // główny wątek czyta wpisy z klawiatury
                String input = scanner.nextLine().trim(); // czytamy linię i usuwamy spacje z brzegów

                if (input.isEmpty()) { // gracz nacisnął tylko Enter
                    continue;
                }

                if (input.equalsIgnoreCase("QUIT")) { // gracz chce wyjść (wielkość liter nie ma znaczenia)
                    out.println("QUIT");
                    break;
                }

                out.println("MOVE " + input); // wysłanie ruchu, np. "MOVE A3-B4"
            }
        } catch (IOException e) { // nie udało się połączyć albo połączenie zostało przerwane
            System.out.println("Connection error: " + e.getMessage());
        }
    } // koniec metody start

    // Odbiera i interpretuje komunikaty z serwera
    private void listenToServer(BufferedReader in) { // in - strumień wiadomości z serwera
        try { // odczyt z sieci może zgłosić wyjątek
            String message; // ostatnio odebrana wiadomość
            while ((message = in.readLine()) != null) {
                if (message.startsWith("WELCOME ")) {
                    myColor = message.substring(8).trim();// zapisanie przydzielonego koloru
                } else if (message.startsWith("BOARD ")) {
                    renderer.render(message.substring(6)); // rysujemy planszę (tekst po słowie "BOARD ")
                } else if (message.startsWith("TURN ")) {
                    String currentTurn = message.substring(5).trim(); // kolor gracza, który ma ruch
                    if (currentTurn.equals(myColor)) {
                        System.out.print("Your turn (" + myColor + "). Enter move (e.g., A3-B4): "); // prosimy o
                                                                                                     // wpisanie ruchu
                    } else {
                        System.out.println("Opponent's turn (" + currentTurn + "). Please wait..."); // prosimy o
                                                                                                     // czekanie
                    } // koniec sprawdzania tury
                } else if (message.startsWith("INFO ")) { // zwykły komunikat dla gracza
                    System.out.println("[INFO] " + message.substring(5));
                } else if (message.startsWith("ERROR ")) { // serwer odrzucił ruch albo polecenie
                    System.out.println("[ERROR] " + message.substring(6));
                    System.out.print("Try again: "); // prosimy o ponowną próbę
                } else if (message.startsWith("GAME_OVER ")) { // koniec gry (przygotowane na kolejne iteracje)
                    System.out.println("GAME OVER! " + message.substring(10)); // wypisujemy wynik
                    System.exit(0); // kończymy program
                }
            }
            System.out.println("Server closed the connection."); // serwer zamknął połączenie
            System.exit(0);
        } catch (IOException e) { // połączenie zostało przerwane
            System.out.println("Lost connection with the server.");
            System.exit(0); // kończymy program
        }
    }

    // Uruchomienie klienta; argumenty są opcjonalne: host i port
    public static void main(String[] args) {
        String host = "localhost";
        int port = 8888; // domyślny port serwera

        if (args.length > 0) { // podano pierwszy argument
            host = args[0]; // używamy go jako adresu serwera
        }
        if (args.length > 1) { // podano drugi argument
            port = Integer.parseInt(args[1]); // zamieniamy tekst na liczbę - to numer portu
        }

        GameClient client = new GameClient(); // tworzymy klienta
        client.start(host, port); // łączymy się i zaczynamy grę
    }
}
