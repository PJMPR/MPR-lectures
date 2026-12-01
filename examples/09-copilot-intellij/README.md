# Laboratorium 09: GitHub Copilot i program konwentu

Projekt jest rozwinięciem przykładu z wykładu 07. Zachowuje architekturę heksagonalną i przypadek użycia planowania wydarzeń konwentu, a dodaje zmianę sali zaplanowanego wydarzenia.

W `DaySchedule.changeRoom(...)` znajduje się **celowy błąd domenowy**: implementacja nie sprawdza, czy nowa sala jest już zajęta. Jeden test ma z tego powodu nie przechodzić. To punkt startowy demonstracji kontrolowanego workflow Ask → Plan → Edit/Agent → weryfikacja.

## Przygotowanie

1. Otwórz katalog jako projekt Maven w IntelliJ IDEA.
2. Ustaw JDK 17 lub nowszy.
3. Uruchom `mvn test` albo testy z guttera IntelliJ.
4. Otwórz okno GitHub Copilot Chat.

## Prompty do demonstracji

### Inline — cztery małe zadania na rozgrzewkę

1. Otwórz `domain/TimeSlot.java` i znajdź `durationInMinutes()`.
2. Usuń `throw new UnsupportedOperationException(...)`, ustaw kursor w pustej metodzie i poczekaj na szarą podpowiedź.
3. Zaakceptuj ją klawiszem `Tab` tylko wtedy, gdy oblicza różnicę między `start` i `end` w minutach, najlepiej przez `Duration.between(...)`.
4. Dodaj do `DayScheduleTest` test dla przedziału 10:15–11:45 i oczekiwanej wartości 90.
5. Uruchom ten test, przeczytaj zaakceptowany kod i dopiero wtedy przejdź do Chat.

Jeżeli pierwsza sugestia jest niepoprawna lub nadmiernie rozbudowana, odrzuć ją klawiszem `Esc`. Zmień komentarz albo nazwę metody i porównaj kolejną sugestię.

W ten sam sposób wykonaj jeszcze trzy niezależne zadania:

| Plik | Metoda | Co ćwiczy |
|---|---|---|
| `domain/DaySchedule.java` | `containsEvent(...)` | wyszukiwanie w kolekcji bez ujawniania jej na zewnątrz |
| `domain/RoomChanged.java` | `participantMessage()` | generowanie tekstu według dokładnego formatu |
| `adapters/out/CollectingParticipantNotifier.java` | `lastEvent()` | przypadek pustej kolekcji i użycie `Optional` |

Do każdej metody dopisz test przed przejściem do głównego zadania Ask → Plan → Agent. Konkretne przypadki testowe znajdują się w `../../konspekt_projekt09.md`.

### Ask — diagnoza bez edycji

```text
Przeanalizuj DaySchedule, ChangeProgramEventRoomService i testy. Wyjaśnij przyczynę nieprzechodzącego testu bez modyfikowania plików. Wskaż konkretną regułę domenową i podaj pliki oraz metody, na których opierasz odpowiedź.
```

### Plan

```text
Przygotuj minimalny plan naprawy konfliktu sal przy zmianie sali wydarzenia. Nie zmieniaj publicznego API, pom.xml ani wersji Java. Zachowaj architekturę heksagonalną. Uwzględnij: wolną salę, zajętą salę, tę samą salę i nieznane wydarzenie. Jeszcze nie edytuj plików.
```

### Agent

```text
Zaimplementuj zaakceptowany plan. Ogranicz zmiany do modelu domenowego i potrzebnych testów; nie dodawaj bibliotek ani adapterów REST/JPA. Uruchom mvn test, a na końcu pokaż listę zmienionych plików, wynik testów i krótkie uzasadnienie każdej zmiany.
```

Pełny scenariusz prowadzącego znajduje się w `../../konspekt_projekt09.md`.
