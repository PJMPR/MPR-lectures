# Prompty do demonstracji SDD z GitHub Copilotem

## Prompt 1 — tryb: Ask

```text
Będziemy tworzyć od zera aplikację Scheduling w procesie Specification-Driven
Development. Nie zaczynaj implementacji i nie twórz plików.

Zasady:
- najpierw analizujemy domenę i zatwierdzamy decyzje biznesowe;
- potem tworzymy specyfikację, kryteria akceptacji i projekt;
- kod powstaje dopiero po review i zatwierdzeniu specyfikacji;
- przed każdą edycją pokaż plan plików i zmian, a potem czekaj na zgodę;
- odróżniaj fakty, założenia, propozycje i pytania;
- nie podejmuj sam nowych decyzji domenowych;
- każdą regułę oznacz ID SCH-* i połącz z testem;
- po przyroście uruchom testy i podaj rzeczywisty wynik;
- przy sprzeczności lub brakującej decyzji zatrzymaj pracę.

Powtórz krótko proces, punkty kontrolne i warunki zatrzymania.
Nie twórz plików.
```

## Prompt 2 — tryb: Ask

```text
Analizujemy subdomenę planowania programu konwentu.

Koordynator przypisuje zatwierdzone punkty programu do sal i czasu, sprawdza
plan dnia i publikuje harmonogram. Program Management jest właścicielem treści
i zatwierdzenia punktów. Venue Operations jest właścicielem sal. Scheduling
jest właścicielem przydziału. Attendee Experience korzysta z publikacji.

Rozważ propozycje SCH-01–SCH-12:
1. Planować można tylko zatwierdzony punkt.
2. Punkt ma najwyżej jeden wpis.
3. Przedział trwa minimum 15 minut i ma poprawne granice.
4. Przedział jest półotwarty [start, end).
5. Wpis mieści się w jednym dniu.
6. Nakładające się wpisy nie używają tej samej sali.
7. Żaden współprowadzący nie prowadzi nakładających się punktów.
8. Sala spełnia wymagania pojemności, projektora i sceny.
9. Konflikt blokuje dodanie wpisu do szkicu.
10. Tylko niepusty szkic można opublikować; publikacja blokuje zmiany.
11. Wpis można usunąć tylko ze szkicu.
12. Rewizja opublikowanego planu jest poza pierwszym zakresem.

Nie twórz plików.
1. Oddziel fakty ode mnie od propozycji i założeń.
2. Zidentyfikuj Bounded Contexts, właścicieli danych i przepływy.
3. Zaproponuj słownik pojęć.
4. Dla każdej reguły pokaż konsekwencję i test Given/When/Then.
5. Zadaj tylko pytania zmieniające granice lub zachowanie domeny.
6. Zakończ tabelą SCH-01–SCH-12 do zatwierdzenia.
```

## Prompt 3 — tryb: Ask

```text
Przyjmij następujące decyzje:
- konflikt dotyczy wszystkich prowadzących porównywanych po SpeakerId;
- stykające się wydarzenia nie kolidują;
- punkt może wystąpić tylko raz w harmonogramie konwentu;
- strefy czasowe, przerwy techniczne i wydarzenia nocne są poza zakresem;
- po publikacji nie wykonujemy edycji w pierwszej wersji.

Zaktualizuj tabelę decyzji bez tworzenia plików.
```

## Prompt 4 — tryb: Plan

```text
Na podstawie zatwierdzonych decyzji zaproponuj plan dokumentacji domenowej.
Nie edytuj plików przed moją akceptacją.

Po akceptacji utwórz wyłącznie:
- docs/domain/scheduling/README.md — cel, zakres i granice subdomeny;
- docs/domain/scheduling/GLOSSARY.md — język domeny i przykłady;
- docs/domain/scheduling/RULES.md — reguły SCH-01–SCH-12;
- docs/domain/scheduling/CONTEXT-MAP.md — relacje kontekstów;
- docs/domain/scheduling/DECISIONS.md — decyzje, uzasadnienia, właściciele
  i pytania otwarte.

Nie opisuj kodu ani frameworków. Nie przedstawiaj propozycji jako wymagań.
Po utworzeniu sprawdź spójność dokumentów i pokaż podsumowanie diffu.
```

## Prompt 5 — tryb: Agent

```text
Utwórz dokumenty i sprawdź ich wzajemną spójność.
Nie twórz jeszcze specyfikacji technicznej ani kodu.
```

## Prompt 6 — tryb: Ask

```text
Przeczytaj docs/domain/scheduling/. Przygotuj analizę do SDD bez edycji.

Pokaż:
- macierz SCH-* -> Given/When/Then -> planowany test;
- przypadki ScheduleProgramEvent, RemoveAgendaEntry, PublishDaySchedule
  i ViewSchedule;
- DaySchedule jako Aggregate Root jednego dnia;
- AgendaEntry, TimeSlot, identyfikatory i RoomSuitabilityPolicy;
- porty wejściowe i wyjściowe;
- adaptery MVC/Thymeleaf, JPA, dostawców danych i zdarzeń;
- przepływ danych między warstwami;
- ryzyka, pytania, zakres poza implementacją i małe przyrosty.

Domena nie zależy od Springa, JPA, MVC ani Thymeleaf. Kontroler nie zawiera
reguł biznesowych. Zatrzymaj się, jeżeli SCH-* nie ma kryterium albo dokumenty
są sprzeczne.
```

## Prompt 7 — tryb: Agent

```text
Utwórz wyłącznie:
- docs/specs/scheduling/00-context.md;
- docs/specs/scheduling/01-requirements.md;
- docs/specs/scheduling/02-acceptance-criteria.md;
- docs/specs/scheduling/03-architecture.md;
- docs/specs/scheduling/04-ui-specification.md;
- docs/specs/scheduling/05-implementation-plan.md.

Wymagania:
- każde kryterium ma ID SCH-* i scenariusz Given/When/Then;
- architektura jest heksagonalna;
- porty wejściowe opisują przypadki użycia;
- porty wyjściowe obejmują repozytorium agregatu, dane zatwierdzonego punktu,
  możliwości sali i publikację zdarzeń;
- MVC i Thymeleaf są adapterem wejściowym;
- JPA i dostawcy danych są adapterami wyjściowymi;
- UI opisuje siatkę czasu i sal, formularz, błędy, statusy, responsywność
  i dostępność;
- plan składa się z małych przyrostów zaczynających się testami;
- poza zakresem są logowanie, solver, powiadomienia, REST i rewizja publikacji.

Nie twórz kodu. Pokaż mapowanie SCH-* na dokumenty oraz diff.
```

## Prompt 8 — tryb: Ask

```text
Wykonaj review docs/domain/scheduling/ i docs/specs/scheduling/ bez zmian.

Sprawdź:
1. Czy SCH-01–SCH-12 mają jednoznaczne kryteria i testy.
2. Czy wymagania, architektura, UI i plan są spójne.
3. Czy własność danych kontekstów nie została pomieszana.
4. Czy DaySchedule chroni wszystkie inwarianty spójności.
5. Czy domena pozostaje niezależna od frameworków.
6. Czy porty i adaptery mają jednoznaczne odpowiedzialności.
7. Czy UI obsługuje sukces, walidację, konflikt i publikację.
8. Czy plan nie zawiera funkcji spoza zakresu.

Raportuj konkretne luki z dokumentem, sekcją i SCH-*. Nie naprawiaj ich.
```

## Prompt 9 — tryb: Plan

```text
Przygotuj minimalny plan korekt tylko dla problemów z review. Nie zmieniaj
reguł biznesowych. Po mojej akceptacji popraw dokumenty i powtórz kontrolę.
```

## Prompt 10 — tryb: Agent

```text
Zrealizuj pierwszy przyrost z
docs/specs/scheduling/05-implementation-plan.md.

Przestrzegaj całej SDD. Nie zmieniaj jej ani zakresu. Przy sprzeczności
zatrzymaj pracę. Uruchom testy i pokaż wynik oraz diff.
```

## Prompt 11 — tryb: Agent

```text
Zrealizuj przyrost modelu domenowego z
docs/specs/scheduling/05-implementation-plan.md dla SCH-03–SCH-05 i SCH-08.

Nie zmieniaj SDD ani zakresu. Przy sprzeczności zatrzymaj pracę.
Uruchom testy i pokaż mapowanie SCH-* na wynik.
```

## Prompt 12 — tryb: Agent

```text
Zrealizuj przyrost agregatu dnia z
docs/specs/scheduling/05-implementation-plan.md dla SCH-02, SCH-06, SCH-07
i SCH-09–SCH-12.

Nie zmieniaj SDD ani zakresu. Przy sprzeczności zatrzymaj pracę.
Uruchom testy i pokaż mapowanie SCH-* na wynik.
```

## Prompt 13 — tryb: Agent

```text
Zrealizuj przyrost przypadków użycia
i portów z docs/specs/scheduling/05-implementation-plan.md.

Przestrzegaj całej SDD. Nie zmieniaj jej ani zakresu. Przy sprzeczności
zatrzymaj pracę. Uruchom testy i pokaż wynik oraz diff.
```

## Prompt 14 — tryb: Agent

```text
Zrealizuj przyrost adapterów wyjściowych
z docs/specs/scheduling/05-implementation-plan.md.

Przestrzegaj kontraktów portów i całej SDD. Nie przenoś reguł do adapterów.
Przy sprzeczności zatrzymaj pracę. Uruchom testy i pokaż wynik.
```

## Prompt 15 — tryb: Agent

```text
Zrealizuj zatwierdzony przyrost UI z
docs/specs/scheduling/05-implementation-plan.md.

Przestrzegaj całej SDD. Nie umieszczaj reguł biznesowych w adapterze webowym.
Uruchom testy i pokaż wynik oraz diff.
```

## Prompt 16 — tryb: Agent

```text
Zrealizuj przyrost weryfikacyjny z
docs/specs/scheduling/05-implementation-plan.md.

Nie duplikuj zbędnych testów. Uruchom pełny zestaw i pokaż macierz:
kryterium akceptacji -> test -> wynik.
```

## Prompt 17 — tryb: Ask

```text
Nie zmieniaj plików. Wykonaj końcowy audyt względem dokumentacji i SDD.

1. Uruchom pełne mvn test i podaj dokładny wynik.
2. Zbuduj macierz SCH-01–SCH-12 -> dokument -> klasa/metoda -> test -> status.
3. Sprawdź granice Bounded Contexts i agregatu.
4. Sprawdź kierunek zależności portów i adapterów.
5. Sprawdź niezależność domeny od Springa, MVC, Thymeleaf i JPA.
6. Sprawdź, czy kontrolery nie mają reguł i nie używają JPA bezpośrednio.
7. Sprawdź UI dla sukcesu, błędu, szkicu i publikacji.
8. Wskaż zmiany spoza zakresu i decyzje niezapisane w SDD.
9. Raportuj problemy z plikiem, symbolem i dowodem.

Nie naprawiaj problemów i nie ogłaszaj zgodności bez dowodów.
```

## Prompt 18 — tryb: Plan

```text
Dla problemu [ID/opis] przygotuj minimalną propozycję zmiany specyfikacji
lub implementacji. Wyjaśnij, czy kod jest niezgodny ze specyfikacją, czy luka
jest w specyfikacji. Nie edytuj plików przed moją decyzją.
```

## Prompt 19 — tryb: Ask

```text
Przygotuj krótkie podsumowanie bez zmiany plików:
- decyzje biznesowe podjęte przez człowieka;
- artefakty SDD powstałe przed kodem;
- przyrosty wynikające ze specyfikacji;
- sposób ochrony domeny przez porty i adaptery;
- testy dowodzące SCH-01–SCH-12;
- elementy poza zakresem;
- punkty, w których Copilot czekał na akceptację.

Nie opisuj testów jako zaliczonych bez wyniku ich uruchomienia.
```


