# Warcaby (Gra sieciowa)

Konsolowa gra w warcaby 8×8 napisana w Javie (Java 17, Maven, JUnit 5) w architekturze klient–serwer (`ServerSocket` / `Socket`). Logika i walidacja ruchów działają po stronie serwera.

## Podział pakietów

- `warcaby.model` — logika gry, plansza, piony oraz testy jednostkowe (`GameTest`).
- `warcaby.server` — serwer gry (`GameServer`) i obsługa połączeń klientów (`ClientHandler`).
- `warcaby.client` — aplikacja klienta (`GameClient`) i wyświetlanie planszy w konsoli (`ConsoleBoardRenderer`).
- `warcaby.NetworkExchangeTest` — testy komunikacji klient–serwer.

## Zasady gry

1. **Plansza:** Gra toczy się na planszy 8×8, wykorzystywane są wyłącznie 32 ciemne pola.
2. **Rozstawienie i tury:** Każdy gracz zaczyna z 12 pionami (białe i czarne) w pierwszych trzech rzędach po swojej stronie. Zaczynają białe, ruchy wykonywane są na przemian.
3. **Ruch piona:** Zwykły pion porusza się o jedno wolne ciemne pole po przekątnej do przodu.
4. **Bicie pojedyncze:** Pion zbija pion przeciwnika, przeskakując nad nim po przekątnej (do przodu lub do tyłu) na wolne pole bezpośrednio za nim. Zbity pion jest usuwany z planszy 
5. **Bicie wielokrotne:** Obowiązek kontynuowania kolejnych skoków tym samym pionem w jednej turze; zbite piony są zdejmowane po zakończeniu całej sekwencji.
6. **Przymus bicia:** Bicie jest obowiązkowe; przy kilku możliwych ścieżkach gracz musi wybrać tę z największą liczbą bić.
7. **Promocja na damkę:** Zakończenie ruchu na ostatnim rzędzie po stronie przeciwnika awansuje zwykłego piona na damkę.
8. **Damka:** Porusza się i bije po przekątnej o dowolną liczbę wolnych pól (do przodu lub do tyłu), lądując na dowolnym wolnym polu za zbitym pionem.
9. **Koniec gry:** Przegrana następuje po utracie wszystkich pionów, braku legalnych ruchów lub poddaniu się. Remis następuje po 15 kolejnych ruchach damek bez bicia i ruchu pionem lub przy trzykrotnym powtórzeniu pozycji.

## Kompilacja i uruchomienie

Kompilacja i uruchomienie testów:

    mvn test

Uruchomienie gry (w 3 osobnych terminalach, po wcześniejszym `mvn compile`):

1. **Serwer** (domyślny port `8888`):

       java -cp target/classes warcaby.server.GameServer

2. **Gracz 1 (WHITE):**

       java -cp target/classes warcaby.client.GameClient

3. **Gracz 2 (BLACK):**

       java -cp target/classes warcaby.client.GameClient

Ruchy wpisuje się w konsoli w formacie `A3-B4`, gdzie `A3` to początkowa pozycja, `B4` to docelowa.
Wpisanie `QUIT` kończy grę.