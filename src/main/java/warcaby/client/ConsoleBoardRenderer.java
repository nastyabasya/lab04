package warcaby.client; // pakiet z kodem klienta

// Wyświetla planszę w konsoli (oddzielone od GameClient pod przyszłe GUI)
public class ConsoleBoardRenderer { // początek klasy

    // Metoda wypisuje planszę na ekranie gracza
    public void render(String boardData) { // boardData to plansza zapisana w jednej linii
        if (boardData == null || boardData.isEmpty()) { // sprawdzamy, czy tekst planszy nie jest pusty
            System.out.println("No board data available."); // informujemy, że nie ma czego wyświetlić
            return;
        }

        String formattedBoard = boardData.replace("|", "\n"); // zamieniamy znak '|' z powrotem na nową linię

        System.out.println("-------------------------"); // górna ramka
        System.out.println(formattedBoard); // aktualna plansza
        System.out.println("-------------------------"); // dolna ramka
    }
}
