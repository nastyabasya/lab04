package warcaby; // pakiet główny projektu

import org.junit.jupiter.api.AfterEach; // adnotacja: wykonaj po każdym teście
import org.junit.jupiter.api.Test; // adnotacja: to jest test
import warcaby.server.GameServer; // serwer, który testujemy

import java.io.BufferedReader; // czytanie tekstu linia po linii
import java.io.InputStreamReader; // zamiana bajtów na znaki
import java.io.PrintWriter; // wysyłanie tekstu
import java.net.Socket; // połączenie z serwerem

import static org.junit.jupiter.api.Assertions.assertEquals; // sprawdza, czy dwie wartości są równe
import static org.junit.jupiter.api.Assertions.assertTrue; // sprawdza, czy warunek jest prawdziwy

// Testy wymiany sieciowej między serwerem a graczami
public class NetworkExchangeTest {
    private GameServer server;

    @AfterEach
    public void tearDown() {
        if (server != null) {
            server.stop(); // zatrzymanie serwera i zwolnienie portu po teście
        }
    }

    // Uruchamia prawdziwy serwer i symuluje połączenie oraz wymianę ruchów dwóch
    // graczy
    @Test // JUnit
    public void testNetworkGame() throws Exception {
        server = new GameServer(0); // port 0 - system sam wybiera wolny port
        Thread serverThread = new Thread(() -> {
            try {
                server.start(); // działa w osobnym wątku, bo accept() blokuje wykonanie
            } catch (Exception ignored) { // wyjątek może się pojawić przy zatrzymaniu serwera
            }
        });
        serverThread.setDaemon(true); // wątek nie blokuje zakończenia testów
        serverThread.start(); // startujemy wątek serwera

        while (server.getBoundPort() == 0) {
            Thread.sleep(10); // czekamy 10 milisekund na otwarcie portu przez serwer
        }
        int port = server.getBoundPort(); // prawdziwy numer portu

        try (
                // Podłączenie dwóch graczy (pierwszy dostaje WHITE, drugi BLACK)
                Socket whiteSocket = new Socket("localhost", port);
                PrintWriter whiteOut = new PrintWriter(whiteSocket.getOutputStream(), true);
                BufferedReader whiteIn = new BufferedReader(new InputStreamReader(whiteSocket.getInputStream()));

                Socket blackSocket = new Socket("localhost", port);
                PrintWriter blackOut = new PrintWriter(blackSocket.getOutputStream(), true);
                BufferedReader blackIn = new BufferedReader(new InputStreamReader(blackSocket.getInputStream()))) {

            // Powitanie i przydzielenie kolorów
            assertEquals("WELCOME WHITE", whiteIn.readLine());
            assertTrue(whiteIn.readLine().startsWith("INFO "));

            assertEquals("WELCOME BLACK", blackIn.readLine());
            assertTrue(blackIn.readLine().startsWith("INFO "));

            // Plansza startowa i pierwsza tura (WHITE)
            assertTrue(whiteIn.readLine().startsWith("INFO "));
            assertTrue(whiteIn.readLine().startsWith("BOARD "));
            assertEquals("TURN WHITE", whiteIn.readLine());

            assertTrue(blackIn.readLine().startsWith("INFO ")); // czarny: komunikat o starcie gry
            assertTrue(blackIn.readLine().startsWith("BOARD "));
            assertEquals("TURN WHITE", blackIn.readLine());

            // Próba ruchu czarnych nie w swojej turze
            blackOut.println("MOVE B6-A5"); // czarny wysyła ruch za wcześnie
            assertTrue(blackIn.readLine().startsWith("ERROR ")); // serwer odpowiada błędem

            // Próba niepoprawnego ruchu białych
            whiteOut.println("MOVE A3-A4"); // ruch prosto, nie po przekątnej
            assertTrue(whiteIn.readLine().startsWith("ERROR ")); // serwer odpowiada błędem

            // Poprawny ruch białych A3-B4
            whiteOut.println("MOVE A3-B4"); // biały wysyła dobry ruch
            assertTrue(whiteIn.readLine().startsWith("BOARD ")); // biały dostał nową planszę
            assertEquals("TURN BLACK", whiteIn.readLine()); // biały wie, że teraz kolej czarnych

            assertTrue(blackIn.readLine().startsWith("BOARD ")); // czarny też dostał nową planszę
            assertEquals("TURN BLACK", blackIn.readLine()); // czarny wie, że to jego tura
        }
    }
}
