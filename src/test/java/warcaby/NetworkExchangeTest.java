package warcaby;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import warcaby.server.GameServer;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Testy wymiany sieciowej między serwerem a graczami
public class NetworkExchangeTest {

    private GameServer server;

    @AfterEach
    public void tearDown() {
        if (server != null) {
            server.stop();
        }
    }

    @Test
    public void testNetworkGame() throws Exception {
        server = new GameServer(0);
        Thread serverThread = new Thread(() -> {
            try {
                server.start();
            } catch (Exception ignored) {
            }
        });
        serverThread.setDaemon(true);
        serverThread.start();

        while (server.getBoundPort() == 0) {
            Thread.sleep(10);
        }
        int port = server.getBoundPort();

        try (
                Socket whiteSocket = new Socket("localhost", port);
                PrintWriter whiteOut = new PrintWriter(whiteSocket.getOutputStream(), true);
                BufferedReader whiteIn = new BufferedReader(new InputStreamReader(whiteSocket.getInputStream()));

                Socket blackSocket = new Socket("localhost", port);
                PrintWriter blackOut = new PrintWriter(blackSocket.getOutputStream(), true);
                BufferedReader blackIn = new BufferedReader(new InputStreamReader(blackSocket.getInputStream()))) {
            assertEquals("WELCOME WHITE", whiteIn.readLine());
            assertTrue(whiteIn.readLine().startsWith("INFO "));

            assertEquals("WELCOME BLACK", blackIn.readLine());
            assertTrue(blackIn.readLine().startsWith("INFO "));

            assertTrue(whiteIn.readLine().startsWith("INFO "));
            assertTrue(whiteIn.readLine().startsWith("BOARD "));
            assertEquals("TURN WHITE", whiteIn.readLine());

            assertTrue(blackIn.readLine().startsWith("INFO "));
            assertTrue(blackIn.readLine().startsWith("BOARD "));
            assertEquals("TURN WHITE", blackIn.readLine());

            // Próba ruchu czarnych nie w swojej turze
            blackOut.println("MOVE B6-A5");
            assertTrue(blackIn.readLine().startsWith("ERROR "));

            // Próba niepoprawnego ruchu białych
            whiteOut.println("MOVE A3-A4");
            assertTrue(whiteIn.readLine().startsWith("ERROR "));

            // Poprawny ruch białych A3-B4
            whiteOut.println("MOVE A3-B4");
            assertTrue(whiteIn.readLine().startsWith("BOARD "));
            assertEquals("TURN BLACK", whiteIn.readLine());

            assertTrue(blackIn.readLine().startsWith("BOARD "));
            assertEquals("TURN BLACK", blackIn.readLine());
        }
    }
}