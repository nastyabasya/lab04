package warcaby.server;

import warcaby.model.Game;
import warcaby.model.PieceColor;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

// Serwer gry obsługujący dwóch graczy przez gniazda sieciowe
public class GameServer {

    private final int port;
    private final List<ClientHandler> clients = new ArrayList<>();
    private ServerSocket serverSocket;
    private int boundPort;

    public GameServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        boundPort = serverSocket.getLocalPort();
        System.out.println("Serwer uruchomiony na porcie: " + boundPort);

        Game game = new Game();

        Socket whiteSocket = serverSocket.accept();
        ClientHandler whiteHandler = new ClientHandler(whiteSocket, PieceColor.WHITE, game, this);
        clients.add(whiteHandler);
        whiteHandler.sendMessage("WELCOME WHITE");
        whiteHandler.sendMessage("INFO Grasz białymi (WHITE). Czekamy na drugiego gracza...");
        new Thread(whiteHandler).start();
        System.out.println("Połączono gracza 1 (WHITE).");

        Socket blackSocket = serverSocket.accept();
        ClientHandler blackHandler = new ClientHandler(blackSocket, PieceColor.BLACK, game, this);
        clients.add(blackHandler);
        blackHandler.sendMessage("WELCOME BLACK");
        blackHandler.sendMessage("INFO Grasz czarnymi (BLACK).");
        new Thread(blackHandler).start();
        System.out.println("Połączono gracza 2 (BLACK).");

        broadcast("INFO Obaj gracze są gotowi. Zaczynamy grę!");
        String boardText = game.getBoardAsString().replace("\n", "|");
        broadcast("BOARD " + boardText);
        broadcast("TURN " + game.getCurrentTurn());
    }

    public synchronized void broadcast(String message) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }

    public int getBoundPort() {
        return boundPort;
    }

    public void stop() {
        for (ClientHandler client : clients) {
            client.closeConnection();
        }
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException ignored) {
        }
    }

    public static void main(String[] args) {
        int port = 8888;
        if (args.length > 0) {
            port = Integer.parseInt(args[0]);
        }

        GameServer server = new GameServer(port);
        try {
            server.start();
        } catch (IOException e) {
            System.out.println("Błąd serwera: " + e.getMessage());
        }
    }
}