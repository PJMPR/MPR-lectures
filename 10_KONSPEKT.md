# Wykład 10 — Context Engineering

## Informacje organizacyjne

**Temat:** przygotowanie kontekstu i prowadzenie iteracyjnej pracy z agentem AI  
**Materiał na stronie:** `site/lectures/10-context-engineering.html`  
**Kod demonstracyjny:** `examples/10-context-engineering` oraz przykłady z wykładów 06–08  
**Orientacyjny czas:** 90 minut  
**Tryb:** wykład z demonstracją i krótkim ćwiczeniem

## Główna myśl wykładu

Agent nie naprawia niejasnego zadania samą inteligencją modelu. Jakość wyniku zależy od kontekstu: celu, reguł domeny, wskazanych plików, ograniczeń i sposobu weryfikacji. Programista powinien prowadzić agenta krótkimi iteracjami i zatwierdzać każdą zmianę na podstawie diffu oraz testów.

## Co studenci powinni już znać

- podstawy pracy z GitHub Copilotem w IntelliJ IDEA z wykładu 09,
- testy jednostkowe, TDD i podstawy Mockito,
- agregaty, architekturę heksagonalną i Bounded Context,
- pracę z repozytorium Maven oraz przeglądanie diffu Git.

## Przygotowanie przed zajęciami

1. Otwórz `examples/10-context-engineering` i uruchom testy.
2. Przygotuj widok diffu oraz terminal.
3. Otwórz stronę wykładu 10 i sprawdź przycisk **Slajdy**.
4. Przygotuj dwa prompty: jeden celowo ogólny i jeden z ograniczonym zakresem.

## Przebieg i konspekt slajdów

### Slajd 1 — Context Engineering

#### Co powiedzieć

Context Engineering to projektowanie materiału, który agent dostaje przed wykonaniem zadania. Nie chodzi o napisanie najdłuższego promptu, ale o zmniejszenie liczby możliwych interpretacji.

#### Pytanie otwierające

Co może pójść źle, jeśli agent dostanie polecenie „popraw obsługę wydarzeń”, ale nie pozna reguły konfliktu sal?

### Slajd 2 — Plan spotkania

#### Co powiedzieć

Zapowiedz przejście od kontekstu i plików do promptu, iteracyjnej rozmowy oraz demonstracji. Podkreśl, że najważniejszym rezultatem nie jest gotowy fragment kodu, lecz kontrolowany proces.

### Slajd 3 — Cele wykładu

#### Co powiedzieć

Student ma po wykładzie umieć zawęzić zadanie, wskazać pliki, zdefiniować kryteria akceptacji i zatrzymać agenta, gdy ten wychodzi poza zakres.

### Slajd 4 — Kontekst to materiał do decyzji

#### Co powiedzieć

Pokaż trzy elementy: cel, kontekst i dowód. Kontekst nie jest kopią całego repozytorium. To wybrane informacje potrzebne do podjęcia konkretnej decyzji.

#### Minićwiczenie

Poproś studentów o przeredagowanie polecenia „dodaj obsługę wydarzeń” na zadanie z jedną regułą biznesową i jednym testem.

### Slajd 5 — Cztery warstwy kontekstu

#### Co powiedzieć

Omów kolejno:

- zadanie — co ma się zmienić,
- repozytorium — gdzie mieszka reguła i jakie wzorce już istnieją,
- ograniczenia — czego nie wolno ruszać,
- weryfikacja — po czym rozpoznamy sukces.

Zwróć uwagę, że kryteria akceptacji są częścią kontekstu, a nie dopiskiem po implementacji.

### Slajd 6 — Wskazuj pliki, nie tylko temat

#### Co powiedzieć

Porównaj „zmień harmonogram” z listą plików domeny i testów. Wskazanie plików nie odbiera agentowi możliwości analizy; wyznacza miejsce, od którego ma zacząć i zakres, którego ma pilnować.

#### Reguła IN / OUT / ASK FIRST

- **IN:** pliki, które mogą się zmienić,
- **OUT:** pliki, których nie dotykamy,
- **ASK FIRST:** zmiany wymagające decyzji człowieka.

### Slajd 7 — Prompt jako kontrakt pracy

#### Co powiedzieć

Zbuduj prompt z pięciu części: cel, kontekst, reguła, zakres i weryfikacja. Pokaż, że przypadek brzegowy „koniec jednego przedziału jest początkiem następnego” usuwa ważną niejednoznaczność.

#### Pytanie do studentów

Który element promptu chroni przed zmianą adapterów REST, mimo że agent mógłby uznać je za potrzebne?

### Slajd 8 — Ograniczanie zakresu zmian

#### Co powiedzieć

Zakres powinien odpowiadać skali decyzji: metoda, moduł albo kilka kontekstów. Im szerszy zakres, tym wcześniej potrzebne są mapa zależności, plan i potwierdzenie.

Wyjaśnij warunek zatrzymania: jeżeli potrzebny jest plik spoza listy, agent opisuje powód, ryzyko i alternatywę, ale nie edytuje go samodzielnie.

### Slajd 9 — Rozmowa iteracyjna zamiast monologu

#### Co powiedzieć

Przedstaw pętlę:

1. Ask — rozpoznaj właściciela reguły.
2. Plan — uzgodnij pliki, kolejność i ryzyka.
3. Edit / Agent — wykonaj małą zmianę.
4. Test — sprawdź zachowanie.
5. Review — oceń diff i zdecyduj o kolejnej iteracji.

Każda iteracja ma własny rezultat i punkt, w którym człowiek może skorygować kierunek.

### Slajd 10 — Plan → implementacja → dowód

#### Co powiedzieć

Plan nie jest dokumentacją po fakcie. Jest punktem kontrolnym przed edycją. Diff pokazuje zakres, testy pokazują zachowanie, a review sprawdza zgodność z domeną i architekturą.

#### Ważne zdanie

Kompilacja jest warunkiem technicznym, ale nie dowodem poprawności biznesowej.

### Slajd 11 — Laboratorium: Bounded Context

#### Demonstracja

Pracuj na `examples/10-context-engineering`.

1. Poproś agenta o wskazanie granicy między Registration i Program — bez zmian.
2. Poproś o plan walidacji pustego `displayName` po stronie Program.
3. Ogranicz zakres do modelu Program i jego testów.
4. Zabroń zmiany kontraktu Registration oraz zdarzenia zewnętrznego.
5. Po akceptacji planu wykonaj minimalną implementację.

### Slajd 12 — Weryfikacja zmiany

#### Co powiedzieć

Przejdź przez checklistę:

- czy zmieniły się tylko uzgodnione pliki,
- czy każda linia diffu ma uzasadnienie,
- czy reguła pozostała po właściwej stronie granicy,
- czy test dla pustej nazwy chroni decyzję,
- czy istniejące testy nadal przechodzą.

### Slajd 13 — Typowe błędy

#### Omówienie

- „Przeanalizuj cały projekt” — za dużo szumu i założeń,
- brak kryteriów akceptacji — brak jasnego końca zadania,
- edycja przed planem — trudniej odróżnić decyzję od przypadkowej zmiany,
- zakres „na wszelki wypadek” — ukryty refaktor,
- jedna długa rozmowa — stare założenia przeciekają do nowego tematu,
- sekret w kontekście — niepotrzebne ryzyko ujawnienia danych.

### Slajd 14 — Checklista dobrego promptu

#### Co powiedzieć

Przed wysłaniem zadania sprawdź:

- Czy cel jest obserwowalny?
- Czy wskazałem właściciela reguły lub pliki startowe?
- Czy opisałem przypadki brzegowe?
- Czy wymieniłem zakres IN / OUT / ASK FIRST?
- Czy powiedziałem agentowi, od czego ma zacząć?
- Czy wiem, jak zweryfikuję wynik?

### Slajd 15 — Podsumowanie

#### Główne tezy

- Dobry kontekst redukuje niepewność.
- Precyzyjny prompt opisuje regułę, granice i dowód.
- Mały zakres oznacza mniejszy diff i łatwiejszy review.
- Iteracyjna rozmowa pozwala korygować agenta przed kosztowną zmianą.
- Odpowiedzialność za kod, testy i decyzję końcową pozostaje po stronie programisty.

## Rezultat

Student potrafi przygotować kontekst dla agenta, sformułować ograniczone zadanie, przeprowadzić pracę etapami oraz zweryfikować wynik przez diff, testy i zgodność z granicami domeny.

## Zadanie po wykładzie

Wybierz małą zmianę w jednym z przykładów DDD. Przygotuj dwa prompty: pierwszy do analizy bez edycji, drugi do implementacji po zaakceptowaniu planu. Dołącz listę plików IN / OUT / ASK FIRST oraz kryteria akceptacji.
