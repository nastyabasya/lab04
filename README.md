# Gra w warcaby

Projekt przedstawia konsolową grę w warcaby dla dwóch graczy. Gra działa w architekturze klient-serwer i wykorzystuje gniazda sieciowe (`ServerSocket` i `Socket`).

## Wymagania

- Java 17 lub nowsza
- Apache Maven
- JUnit 5

## Podział pakietów

- `warcaby.model` — logika gry, plansza, pola, piony i pozycje.
- `warcaby.server` — serwer gry (`GameServer`) i obsługa połączeń klientów (`ClientHandler`).
- `warcaby.client` — klient gry (`GameClient`) i wyświetlanie planszy w konsoli (`ConsoleBoardRenderer`).

## Zasady gry

### Zaimplementowane w Iteracji 1

1. **Plansza:** Gra odbywa się na planszy 8x8. Wykorzystywane są tylko ciemne pola.
2. **Rozstawienie i tury:** Każdy gracz zaczyna z 12 pionami. Zaczynają białe, a gracze wykonują ruchy na przemian.
3. **Ruch piona:** Zwykły pion porusza się o jedno wolne ciemne pole po przekątnej do przodu.
4. **Bicie pojedyncze:** Pion może zbić pion przeciwnika, przeskakując nad nim po przekątnej do przodu lub do tyłu na wolne pole. Zbity pion jest usuwany z planszy. W Iteracji 1 bicie nie jest obowiązkowe.

### Zasady planowane w kolejnych iteracjach

5. Bicie wielokrotne.
6. Przymus bicia.
7. Promocja piona na damkę.
8. Ruchy i bicie damką.
9. Zakończenie gry i remis.

## Kompilacja i uruchomienie

### 1. Kompilacja i testy

W katalogu głównym projektu wykonaj:

```bash
mvn clean test
```

### 2. Uruchomienie serwera

Otwórz pierwszy terminal i wpisz:

```bash
java -cp target/classes warcaby.server.GameServer
```

Serwer domyślnie działa na porcie 8888.

### 3. Uruchomienie pierwszego klienta

Otwórz drugi terminal i wpisz:

```bash
java -cp target/classes warcaby.client.GameClient
```

Pierwszy klient otrzymuje białe piony (WHITE).

### 4. Uruchomienie drugiego klienta

Otwórz trzeci terminal i wpisz:

```bash
java -cp target/classes warcaby.client.GameClient
```

Drugi klient otrzymuje czarne piony (BLACK).

### 5. Wykonywanie ruchów

Ruch należy wpisywać w formacie:

```text
A3-B4
```

Przykład oznacza ruch z pola A3 na pole B4.

Serwer sprawdza poprawność ruchu i wysyła aktualny stan planszy do obu klientów.

Aby opuścić grę, wpisz:

```text
QUIT
```

## Testy

Testy jednostkowe i test komunikacji sieciowej można uruchomić poleceniem:

```bash
mvn clean test
```

## Diagramy UML

Diagram klas: [Diagram klas](docs/diagram-klas.md)

Diagram sekwencji: [Diagram sekwencji](docs/diagram-sekwencji.md)