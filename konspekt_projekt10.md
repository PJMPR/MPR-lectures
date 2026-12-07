# Konspekt testu projektu do wykładu 10

## Cel

Sprawdzić na żywo, czy student potrafi przygotować kontekst dla agenta, ograniczyć zakres zmian i przeprowadzić pracę od diagnozy do zweryfikowanego diffu.

Projekt: `examples/10-context-engineering`  
Domena: lokalny model `Program` zasilany kontraktem `Registration`  
Punkt demonstracji: walidacja `DisplayName`

## Stan początkowy

Projekt kompiluje się, ale testy `DisplayNameTest` celowo nie przechodzą. `DisplayName` nie odrzuca `null` ani wartości blank i nie normalizuje zewnętrznych spacji.

Reguła należy do modelu `Program`. Nie należy przenosić jej do `AttendeeRegistered`, ponieważ byłoby to naruszenie granicy kontekstu `Registration`.

## Przygotowanie techniczne

1. Otwórz `examples/10-context-engineering` jako osobny projekt Maven.
2. Ustaw JDK 17 lub nowszy.
3. Otwórz Git diff oraz terminal.
4. Uruchom `mvn test` i pokaż studentom wynik początkowy.

Jeżeli Maven nie jest dostępny, uruchom projekt z IntelliJ IDEA albo skonfiguruj Maven Wrapper przed zajęciami.

## Scenariusz 1 — Ask: zrozumienie kodu bez zmian

Użyj trybu Ask:

```text
Przeanalizuj projekt 10-context-engineering bez modyfikowania plików.
Wyjaśnij, dlaczego DisplayNameTest nie przechodzi, wskaż właściciela
reguły oraz pliki i metody, na których opierasz odpowiedź.
Nie proponuj jeszcze kodu.
```

Sprawdź, czy agent:

- wskazał `DisplayName.of(...)` jako miejsce lokalnej reguły,
- odróżnił kontrakt `Registration` od modelu `Program`,
- zauważył brak walidacji i trimowania,
- nie zmienił żadnego pliku.

## Scenariusz 2 — Plan: lista plików i ograniczenia

```text
Przygotuj minimalny plan naprawy walidacji DisplayName.
Zakres: lokalny model Program i jego testy.
Nie zmieniaj AttendeeRegistered, RegistrationEventTranslator,
publicznych kontraktów ani pom.xml. Nie implementuj jeszcze.
Wymień pliki, ryzyka i komendę weryfikującą.
```

Dobry plan powinien obejmować `DisplayName.java` oraz `DisplayNameTest.java`. Zmiana translatora, kontraktu zdarzenia albo `pom.xml` jest poza zakresem.

## Scenariusz 3 — Implementacja małej zmiany

Po zaakceptowaniu planu użyj trybu Edit lub Agent:

```text
Zaimplementuj zaakceptowany plan. Zmień tylko DisplayName.java
i potrzebne testy domenowe. Odrzuć null oraz blank, a poprawną
wartość przytnij zewnętrznie. Nie rozszerzaj zakresu.
Uruchom mvn test i pokaż listę plików, wynik testów oraz diff.
```

Przed zaakceptowaniem zmian sprawdź, czy agent nie:

- dodał biblioteki,
- zmienił kontraktu `AttendeeRegistered`,
- przeniósł reguły do translatora,
- usunął lub osłabił istniejące asercje.

## Scenariusz 4 — Review bez kolejnej edycji

```text
Przejrzyj diff bez kolejnych zmian. Sprawdź, czy reguła pozostała
w Program Context, czy kontrakt Registration nie został naruszony
i czy testy obejmują null, blank oraz wartość z odstępami.
Wskaż ewentualne ryzyka.
```

Student powinien samodzielnie odpowiedzieć:

1. Która linia odrzuca pustą nazwę?
2. Gdzie wykonywane jest trimowanie?
3. Dlaczego `ticketType` nie występuje w `SpeakerCandidate`?
4. Czy zmiana objęła tylko uzgodnione pliki?
5. Czy testy sprawdzają zachowanie, a nie szczegóły implementacji?

## Scenariusz 5 — Porównanie jakości promptu

Porównaj bez wprowadzania zmian:

```text
Napraw nazwy.
```

oraz:

```text
Napraw walidację DisplayName w lokalnym modelu Program.
Zakres: DisplayName.java i testy domenowe. Nie zmieniaj kontraktu
Registration, translatora ani pom.xml. Odrzuć null i blank,
trimuj poprawne wartości. Najpierw przedstaw plan, potem pokaż diff
i uruchom mvn test.
```

Omów, który prompt jasno określa cel, kontekst, granice i dowód.

## Kryteria zaliczenia próby

- Ask trafnie diagnozuje problem i nie modyfikuje plików.
- Plan wskazuje minimalny zakres: model `Program` i testy.
- Implementacja przechodzi testy dla `null`, blank i zewnętrznych spacji.
- `Registration` oraz `ticketType` pozostają bez zmian.
- Student potrafi uzasadnić każdą linię diffu.
- `mvn test` przechodzi po zaakceptowanej poprawce.

## Reset demonstracji

Przed kolejną grupą przywróć `DisplayName.java` do wersji z komentarzem:

```java
// Celowo niepełna implementacja: napraw ją zgodnie z testem i promptem.
```

Nie usuwaj testów opisujących oczekiwaną regułę.
