
package warcaby.model; //pakiet z logika gry

// Pojedynczy pionek
public class Piece { //poczatek klasy

    private PieceColor color; //kolor pionka czyli do ktorego gracza nalezy

    public Piece(PieceColor color) { //konstruktor: tworzy pionek w podanym kolorze
        this.color = color; //zapisujemy kolor
    } //koniec konstruktora

    public PieceColor getColor() { //getter koloru
        return color; //zwracamy kolor pionka
    } //koniec metody getcolor
} //koniec klasy piece
