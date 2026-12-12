package warcaby.server;

import warcaby.model.Game;
import warcaby.model.PieceColor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

// Klasa obsługująca połączenie jednego gracza z serwerem
public class ClientHandler implements Runnable {

    private final Socket socket;
    private final PieceColor playerColor;
    private final Game game;
    private final GameServer server;
    private final PrintWriter out;
    private final BufferedReader in;

    public ClientHandler(Socket socket, PieceColor playerColor, Game game, GameServer server) throws IOException {
        this.socket = socket;
        this.playerColor = playerColor;
        this.game = game;
        this.server = server;
        this.out = new PrintWriter(socket.getOutputStream(), true);
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    }

    public void sendMessage(String message) {
        out.println(message);
    }

    @Override
    public void run() {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                String trimmed = line.trim();

                if (trimmed.equalsIgnoreCase("QUIT")) {
                    server.broadcast("INFO Gracz " + playerColor + " opuścił grę.");
                    break;
                }

                if (trimmed.toUpperCase().startsWith("MOVE ")) {
                    String move = trimmed.substring(5).trim();
                    handleMove(move);
                } else {
                    sendMessage("ERROR Nieznana komenda. Wpisz ruch (np. A3-B4) lub QUIT.");
                }
            }
        } catch (IOException e) {
            server.broadcast("INFO Rozłączono gracza " + playerColor + ".");
        } finally {
            closeConnection();
        }
    }

    private void handleMove(String move) {
        synchronized (game) {
            if (game.isGameOver()) {
                sendMessage("ERROR Gra jest już zakończona.");
                return;
            }

            if (game.getCurrentTurn() != playerColor) {
                sendMessage("ERROR Teraz nie jest Twoja tura.");
                return;
            }

            boolean isValid = game.makeMove(move);
            if (!isValid) {
                sendMessage("ERROR Niepoprawny ruch: " + move);
                return;
            }

            String boardText = game.getBoardAsString().replace("\n", "|");
            server.broadcast("BOARD " + boardText);

            if (game.isGameOver()) {
                PieceColor winner = game.getWinner();
                server.broadcast("GAME_OVER Zwycięzca: " + winner);
            } else {
                server.broadcast("TURN " + game.getCurrentTurn());
            }
        }
    }

    public void closeConnection() {
        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }
}