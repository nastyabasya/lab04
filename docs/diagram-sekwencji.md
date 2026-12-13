
# Diagram sekwencji - Gra w warcaby

```mermaid
sequenceDiagram
    actor White as Gracz WHITE
    actor Black as Gracz BLACK
    participant CW as GameClient WHITE
    participant CB as GameClient BLACK
    participant S as GameServer
    participant HW as ClientHandler WHITE
    participant HB as ClientHandler BLACK
    participant G as Game

    S->>G: Utworzenie nowej gry

    White->>CW: Uruchomienie klienta
    CW->>S: Polaczenie Socket
    S->>HW: Utworzenie ClientHandler
    S-->>CW: WELCOME WHITE

    Black->>CB: Uruchomienie klienta
    CB->>S: Polaczenie Socket
    S->>HB: Utworzenie ClientHandler
    S-->>CB: WELCOME BLACK

    S->>S: Oczekiwanie na dwoch graczy
    S-->>CW: BOARD i TURN WHITE
    S-->>CB: BOARD i TURN WHITE

    White->>CW: Wpisanie A3-B4
    CW->>HW: MOVE A3-B4
    HW->>HW: Sprawdzenie aktualnej tury
    HW->>G: makeMove("A3-B4")

    alt Ruch jest poprawny
        G-->>HW: true
        HW->>S: broadcast(BOARD)
        S-->>CW: Aktualna plansza
        S-->>CB: Aktualna plansza
        HW->>S: broadcast(TURN BLACK)
        S-->>CW: TURN BLACK
        S-->>CB: TURN BLACK
    else Ruch jest niepoprawny
        G-->>HW: false
        HW-->>CW: ERROR Invalid move
    end

    Black->>CB: Wpisanie ruchu
    CB->>HB: MOVE
    HB->>G: makeMove(move)
    G-->>HB: Wynik sprawdzenia
    HB->>S: broadcast aktualizacji gry
    S-->>CW: Aktualizacja
    S-->>CB: Aktualizacja
```
