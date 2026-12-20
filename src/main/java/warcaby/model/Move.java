package warcaby.model; //pakiet z logika gry

import java.util.List; //lista pozycji

// Jeden caly ruch gracza (zwykly ruch albo bicie, takze wielokrotne)
public class Move { //poczatek klasy

    private List<Position> path; //kolejne pola, na ktorych staje pionek (pierwsze to pole startowe)
    private List<Position> captured; //pola zbitych pionkow; pusta lista oznacza zwykly ruch

    public Move(List<Position> path, List<Position> captured) { //konstruktor: zapisuje droge i zbite pionki
        this.path = path; //zapisujemy droge
        this.captured = captured; //zapisujemy zbite pionki
    } //koniec konstruktora

    public List<Position> getPath() { //getter drogi
        return path; //zwracamy wszystkie pola ruchu
    } //koniec metody getPath

    public List<Position> getCaptured() { //getter zbitych pionkow
        return captured; //zwracamy pola zbitych pionkow
    } //koniec metody getCaptured

    public Position getStart() { //pole, z ktorego pionek rusza
        return path.get(0); //pierwsze pole drogi
    } //koniec metody getStart

    public Position getEnd() { //pole, na ktorym pionek konczy ruch
        return path.get(path.size() - 1); //ostatnie pole drogi
    } //koniec metody getEnd

    public boolean isCapture() { //pytanie czy ten ruch jest biciem
        return !captured.isEmpty(); //bicie, gdy zbito chociaz jeden pionek
    } //koniec metody isCapture

    //zamienia ruch na tekst, np. "A3-C5-E7"
    @Override //nadpisujemy metode z klasy Object
    public String toString() { //ten sam format, ktory przyjmuje makeMove
        StringBuilder result = new StringBuilder(); //tu skladamy tekst

        for (int i = 0; i < path.size(); i++) { //przechodzimy po polach drogi
            if (i > 0) { //przed kazdym polem oprocz pierwszego
                result.append("-"); //dodajemy myslnik
            } //koniec sprawdzania
            result.append(path.get(i)); //dodajemy pole, np. "A3"
        } //koniec petli

        return result.toString(); //zwracamy gotowy tekst
    } //koniec metody toString
} //koniec klasy move