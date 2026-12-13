package warcaby.client;

// Klasa odpowiedzialna za wyświetlanie planszy w konsoli
public class ConsoleBoardRenderer {

    // Metoda wypisuje planszę na ekranie gracza
    public void render(String boardData) {
        // Sprawdzamy, czy tekst planszy nie jest pusty
        if (boardData == null || boardData.isEmpty()) {
            System.out.println("No board data available.");
            return;
        }

        // Zamieniamy znak '|' z powrotem na nową linię
        String formattedBoard = boardData.replace("|", "\n");

        // Wyświetlamy ramkę i aktualną planszę
        System.out.println("-------------------------");
        System.out.println(formattedBoard);
        System.out.println("-------------------------");
    }
}