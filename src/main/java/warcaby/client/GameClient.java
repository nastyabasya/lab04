package warcaby.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

// Klient gry łączący się z serwerem przez gniazdo (Socket)
public class GameClient {

    private final ConsoleBoardRenderer renderer = new ConsoleBoardRenderer();
    private String myColor = "";

    public void start(String host, int port) {
        try (
                Socket socket = new Socket(host, port);
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                Scanner scanner = new Scanner(System.in)) {
            Thread listenerThread = new Thread(() -> listenToServer(in));
            listenerThread.setDaemon(true);
            listenerThread.start();

            while (scanner.hasNextLine()) {
                String input = scanner.nextLine().trim();

                if (input.isEmpty()) {
                    continue;
                }

                if (input.equalsIgnoreCase("QUIT")) {
                    out.println("QUIT");
                    break;
                }

                out.println("MOVE " + input);
            }
        } catch (IOException e) {
            System.out.println("Connection error: " + e.getMessage());
        }
    }

    private void listenToServer(BufferedReader in) {
        try {
            String message;
            while ((message = in.readLine()) != null) {
                if (message.startsWith("WELCOME ")) {
                    myColor = message.substring(8).trim();
                } else if (message.startsWith("BOARD ")) {
                    renderer.render(message.substring(6));
                } else if (message.startsWith("TURN ")) {
                    String currentTurn = message.substring(5).trim();
                    if (currentTurn.equals(myColor)) {
                        System.out.print("Your turn (" + myColor + "). Enter move (e.g., A3-B4): ");
                    } else {
                        System.out.println("Opponent's turn (" + currentTurn + "). Please wait...");
                    }
                } else if (message.startsWith("INFO ")) {
                    System.out.println("[INFO] " + message.substring(5));
                } else if (message.startsWith("ERROR ")) {
                    System.out.println("[ERROR] " + message.substring(6));
                    System.out.print("Try again: ");
                } else if (message.startsWith("GAME_OVER ")) {
                    System.out.println("GAME OVER! " + message.substring(10));
                    System.exit(0);
                }
            }
            System.out.println("Server closed the connection.");
            System.exit(0);
        } catch (IOException e) {
            System.out.println("Lost connection with the server.");
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        String host = "localhost";
        int port = 8888;

        if (args.length > 0) {
            host = args[0];
        }
        if (args.length > 1) {
            port = Integer.parseInt(args[1]);
        }

        GameClient client = new GameClient();
        client.start(host, port);
    }
}