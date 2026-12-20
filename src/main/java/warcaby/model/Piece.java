package warcaby.model; //pakiet z logika gry

// Pojedynczy pionek
public class Piece { //poczatek klasy

    private PieceColor color; //kolor pionka czyli do ktorego gracza nalezy
    private boolean king; //true - damka, false - zwykly pionek

    public Piece(PieceColor color) { //konstruktor: tworzy pionek w podanym kolorze
        this.color = color; //zapisujemy kolor
        this.king = false; //nowy pionek nie jest damka
    } //koniec konstruktora

    public PieceColor getColor() { //getter koloru
        return color; //zwracamy kolor pionka
    } //koniec metody getcolor

    public boolean isKing() { //pytanie czy pionek jest damka
        return king; //true albo false
    } //koniec metody isKing

    public void promote() { //promocja: zwykly pionek staje sie damka
        king = true; //od teraz to damka
    } //koniec metody promote
} //koniec klasy piece