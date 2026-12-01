# Konspekt testu projektu do wykładu 09

## Cel

Sprawdzić na żywo, czy materiał z wykładu 09 prowadzi studenta przez bezpieczną pracę z GitHub Copilot w IntelliJ IDEA: od diagnozy, przez plan, do małej implementacji zweryfikowanej diffem i testami.

Projekt: `examples/09-copilot-intellij`  
Baza merytoryczna: `examples/07-hexagonal-architecture`  
Domena: plan wydarzeń konwentu i zmiana sali wydarzenia.

## Stan początkowy

Projekt kompiluje się, ale dokładnie jeden test domenowy powinien nie przechodzić. `DaySchedule.changeRoom(...)` zmienia salę bez sprawdzenia, czy docelowa sala jest zajęta w czasie wydarzenia.

Nie naprawiaj błędu przed demonstracją. Jeżeli chcesz wielokrotnie wykonać scenariusz, przed próbą zapisz stan projektu w osobnym commicie albo skopiuj katalog projektu.

## Przygotowanie techniczne

1. Otwórz `examples/09-copilot-intellij` jako osobny projekt Maven.
2. Ustaw JDK 17 lub nowszy.
3. Zainstaluj oficjalną wtyczkę GitHub Copilot i zaloguj się.
4. Otwórz Copilot Chat i widok Git diff.
5. Uruchom `mvn test`.

Oczekiwany wynik przed ćwiczeniem inline: 4 testy uruchomione, 1 porażka w `DayScheduleTest.rejects_room_change_when_target_room_is_occupied_at_the_same_time`. Metoda `TimeSlot.durationInMinutes()` nie jest jeszcze wywoływana przez testy.

## Scenariusz 0 — cztery ćwiczenia Copilot Inline na rozgrzewkę

### Ćwiczenie 1: czas trwania przedziału

To zadanie wykonaj przed otwarciem Copilot Chat. Otwórz `TimeSlot.java` i znajdź metodę `durationInMinutes()` z komentarzem opisującym regułę oraz przykładem.

1. Usuń z metody `throw new UnsupportedOperationException(...)`.
2. Ustaw kursor wewnątrz pustej metody i poczekaj na szarą podpowiedź inline.
3. Oceń sugestię przed naciśnięciem `Tab`. Wynik powinien być obliczany na podstawie `start` i `end`, a nie stałej wartości ani bieżącego czasu.
4. Jeśli sugestia jest błędna lub zbyt rozbudowana, odrzuć ją przez `Esc`. Doprecyzuj komentarz i porównaj następną propozycję.
5. Po zaakceptowaniu przeczytaj kod i usuń niepotrzebny import, jeżeli Copilot go dodał.

Następnie dopisz ręcznie albo z pomocą podpowiedzi inline test:

```java
@Test
void calculates_duration_in_minutes() {
    var slot = new TimeSlot(LocalTime.of(10, 15), LocalTime.of(11, 45));

    assertEquals(90, slot.durationInMinutes());
}
```

Uruchom wyłącznie ten test. Poprawna, minimalna implementacja może wyglądać tak:

```java
return Duration.between(start, end).toMinutes();
```

### Ćwiczenie 2: wyszukiwanie wydarzenia w agregacie

Otwórz `DaySchedule.containsEvent(...)`. Usuń tymczasowy wyjątek i pozwól Copilotowi uzupełnić ciało metody. Zaakceptuj sugestię tylko wtedy, gdy:

- porównuje `eventId` przekazany do metody z wpisami harmonogramu,
- nie zwraca ani nie kopiuje całej listy `entries`,
- nie modyfikuje stanu agregatu,
- obsługuje brak wydarzenia wynikiem `false`.

Dopisz test:

```java
@Test
void reports_whether_event_is_scheduled() {
    var schedule = DaySchedule.empty(CONVENTION_DAY);
    schedule.schedule("opening", "main-stage", MORNING);

    assertTrue(schedule.containsEvent("opening"));
    assertFalse(schedule.containsEvent("missing"));
}
```

Minimalna implementacja może użyć `entries.stream().anyMatch(...)`.

### Ćwiczenie 3: tekst z dokładnym formatem

Otwórz `RoomChanged.participantMessage()`. To zadanie sprawdza, czy dobry komentarz i przykład wystarczą do wygenerowania prostego formatowania. Oczekiwany tekst ma dokładnie postać:

```text
Wydarzenie opening przeniesiono z main-stage do auditorium.
```

Dopisz test tworzący `RoomChanged` i porównujący cały komunikat przez `assertEquals`. Sprawdź szczególnie kolejność sal, końcową kropkę i to, czy Copilot nie dodał daty, której nie ma w wymaganym formacie.

### Ćwiczenie 4: Optional i pusta kolekcja

Otwórz `CollectingParticipantNotifier.lastEvent()`. Podpowiedź powinna zwrócić `Optional.empty()` dla pustej listy, a po odebraniu kilku zdarzeń — ostatni element, nie pierwszy.

Dopisz test obejmujący oba stany:

```java
@Test
void exposes_last_collected_event_safely() {
    var notifier = new CollectingParticipantNotifier();
    assertTrue(notifier.lastEvent().isEmpty());

    var first = new RoomChanged("opening", "a", "b", CONVENTION_DAY);
    var second = new RoomChanged("panel", "c", "d", CONVENTION_DAY);
    notifier.roomChanged(first);
    notifier.roomChanged(second);

    assertEquals(second, notifier.lastEvent().orElseThrow());
}
```

Odrzuć sugestię, jeśli korzysta z `getLast()` — projekt pracuje na Javie 17 — albo rzuca wyjątek dla pustej listy. To dobry moment, aby pokazać, że kod wyglądający wiarygodnie może używać API niedostępnego w zadanej wersji Javy.

Po czterech ćwiczeniach inline projekt powinien wykonywać 8 testów: 7 przechodzących i 1 celowo nieprzechodzący. Podpowiedź inline służy tu do małych fragmentów kodu, ale programista nadal odpowiada za kryteria, kompatybilność z Javą 17 i testy.

## Scenariusz 1 — Ask: zrozumienie kodu bez zmian

Otwórz `DaySchedule.java`, `ChangeProgramEventRoomService.java` i oba pliki testowe. Użyj trybu Ask:

```text
Przeanalizuj DaySchedule, ChangeProgramEventRoomService i testy.
Wyjaśnij przyczynę nieprzechodzącego testu bez modyfikowania plików.
Wskaż regułę domenową oraz konkretne klasy i metody, na których opierasz odpowiedź.
```

Sprawdź:

- czy Copilot nie zmienił plików,
- czy wskazał brak kontroli konfliktu w `DaySchedule.changeRoom`,
- czy nie przeniósł reguły domenowej do serwisu lub adaptera,
- czy odróżnił błąd implementacji od błędu testu.

## Scenariusz 2 — Plan: ograniczenie zakresu

Użyj trybu Plan:

```text
Przygotuj minimalny plan naprawy konfliktu sal przy zmianie sali wydarzenia.
Nie zmieniaj publicznego API, pom.xml ani wersji Java.
Zachowaj regułę w modelu domenowym i architekturę heksagonalną.
Uwzględnij wolną salę, zajętą salę, tę samą salę i nieznane wydarzenie.
Jeszcze nie edytuj plików. Podaj plan oraz listę plików, które rzeczywiście muszą się zmienić.
```

Zaakceptuj plan tylko wtedy, gdy główna poprawka pozostaje w `DaySchedule`. Dodanie testu dla zmiany na tę samą salę jest zasadne. Zmiany w `pom.xml`, adapterach albo publicznych portach nie są potrzebne.

## Scenariusz 3 — Edit: mała kontrolowana poprawka

Zaznacz metodę `DaySchedule.changeRoom(...)` i poproś w trybie Edit:

```text
Przed zmianą sali sprawdź dostępność nowej sali w czasie tego wydarzenia.
Pomiń samo przenoszone wydarzenie podczas wykrywania konfliktu.
Nie zmieniaj innych plików ani publicznego API.
```

Przejrzyj proponowaną zmianę przed akceptacją. Poprawna implementacja może wykorzystać istniejącą metodę `requireRoomAvailable(newRoomId, current.timeSlot, eventId)` przed modyfikacją wpisu.

Uruchom `mvn test`. Wszystkie 4 testy powinny przejść.

## Scenariusz 4 — Agent: test przypadku brzegowego

Po naprawieniu błędu użyj Agenta do małego zadania wieloetapowego:

```text
Dodaj test potwierdzający, że zmiana wydarzenia na tę samą salę jest dozwolona
i nie zmienia stanu. Nie zmieniaj kodu produkcyjnego, chyba że test ujawni rzeczywisty błąd.
Nie dodawaj bibliotek. Uruchom mvn test i podsumuj zmienione pliki oraz wynik.
```

Przed zgodą na polecenie terminala sprawdź, czy Agent chce uruchomić wyłącznie bezpieczne polecenie w katalogu projektu. Po zakończeniu oczekuj 5 przechodzących testów.

## Scenariusz 5 — ocena diffu

Przejrzyj diff plik po pliku i odpowiedz samodzielnie:

1. Która linia egzekwuje regułę domenową?
2. Dlaczego reguła należy do `DaySchedule`, a nie do adaptera in-memory?
3. Czy sprawdzenie następuje przed mutacją stanu?
4. Czy zmiana na tę samą salę nie wykrywa konfliktu z samą sobą?
5. Czy Copilot zmienił coś poza zaakceptowanym zakresem?

Odrzuć zmiany kosmetyczne, nowe zależności i refaktoryzacje niezwiązane z celem.

## Scenariusz 6 — porównanie jakości promptu

W nowej rozmowie porównaj dwa polecenia, ale nie akceptuj zmian:

```text
Napraw testy.
```

oraz:

```text
Napraw wykrywanie konfliktu sal przy zmianie sali w DaySchedule.
Reguła: wydarzenia w tej samej sali nie mogą nakładać się w czasie;
przenoszone wydarzenie nie może kolidować samo ze sobą.
Zakres: DaySchedule i testy domenowe, bez zmian API i zależności.
Weryfikacja: mvn test. Najpierw przedstaw plan, bez edycji plików.
```

Zanotuj, który prompt lepiej określił cel, kontekst, reguły, zakres i sposób weryfikacji.

## Kryteria zaliczenia próby wykładu

- Tryb Ask nie modyfikuje plików i trafnie diagnozuje problem.
- Plan wskazuje minimalny zakres oraz właściwego właściciela reguły.
- Edit naprawia konflikt bez zmian poza `DaySchedule`.
- Agent dodaje tylko potrzebny test i uruchamia testy.
- Po czterech ćwiczeniach inline i zadaniu Agenta łącznie 9 testów przechodzi.
- Potrafisz uzasadnić każdą linię diffu bez powoływania się na autorytet Copilota.
- Żadne sekrety, dane osobowe ani niepotrzebne pliki nie trafiają do rozmowy.

## Reset demonstracji

Najbezpieczniej odtworzyć katalog z przygotowanego commita lub świeżej kopii. Stan startowy rozpoznasz po komentarzu `Celowa luka do wykładu 09` w `DaySchedule.changeRoom(...)` i jednym nieprzechodzącym teście.
