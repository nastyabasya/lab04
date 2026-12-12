# lab04
Gra w warcaby

## Zasady gry

### Zaimplementowane w Iteracji 1 (zasady 1–4)
1. **Plansza:** Gra toczy się na planszy 8×8, wykorzystywane są wyłącznie 32 ciemne pola.
2. **Rozstawienie i tury:** Każdy gracz zaczyna z 12 pionami (białe i czarne) w pierwszych trzech rzędach po swojej stronie. Zaczynają białe, ruchy wykonywane są na przemian.
3. **Ruch piona:** Zwykły pion porusza się o jedno wolne ciemne pole po przekątnej do przodu.
4. **Bicie pojedyncze:** Pion zbija pion przeciwnika, przeskakując nad nim po przekątnej (do przodu lub do tyłu) na wolne pole bezpośrednio za nim. Zbity pion jest usuwany z planszy *(w Iteracji 1 nie obowiązuje przymus bicia)*.

### Pozostałe zasady (planowane w kolejnych iteracjach)
5. **Bicie wielokrotne:** Obowiązek kontynuowania kolejnych skoków tym samym pionem w jednej turze; zbite piony są zdejmowane po zakończeniu całej sekwencji.
6. **Przymus bicia:** Bicie jest obowiązkowe; przy kilku możliwych ścieżkach gracz musi wybrać tę z największą liczbą bić.
7. **Promocja na damkę:** Zakończenie ruchu na ostatnim rzędzie po stronie przeciwnika awansuje zwykłego piona na damkę.
8. **Damka:** Porusza się i bije po przekątnej o dowolną liczbę wolnych pól (do przodu i do tyłu), lądując na dowolnym wolnym polu za zbitym pionem.
9. **Koniec gry:** Przegrana następuje po utracie wszystkich pionów, braku legalnych ruchów lub poddaniu się. Remis następuje po 15 kolejnych ruchach damek bez bicia i ruchu pionem lub przy trzykrotnym powtórzeniu pozycji.