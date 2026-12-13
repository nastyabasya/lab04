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
        System.out.println("Server started on port: " + boundPort);

        Game game = new Game();

        Socket whiteSocket = serverSocket.accept();
        ClientHandler whiteHandler = new ClientHandler(whiteSocket, PieceColor.WHITE, game, this);
        clients.add(whiteHandler);
        whiteHandler.sendMessage("WELCOME WHITE");
        whiteHandler.sendMessage("INFO You are playing as white (WHITE). Waiting for the second player...");
        new Thread(whiteHandler).start();
        System.out.println("Player 1 (WHITE) connected.");

        Socket blackSocket = serverSocket.accept();
        ClientHandler blackHandler = new ClientHandler(blackSocket, PieceColor.BLACK, game, this);
        clients.add(blackHandler);
        blackHandler.sendMessage("WELCOME BLACK");
        blackHandler.sendMessage("INFO You are playing as black (BLACK).");
        new Thread(blackHandler).start();
        System.out.println("Player 2 (BLACK) connected.");

        broadcast("INFO Both players are ready. Starting the game!");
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
            System.out.println("Server error: " + e.getMessage());
        }
    }
}