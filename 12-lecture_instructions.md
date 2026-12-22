# Wykład 12 — instrukcje dla prowadzącego

## Od wymagań biznesowych do implementacji

Ten plik jest materiałem prowadzącego: zawiera uzgodniony cel warsztatu, rozwiązanie referencyjne, kryteria oceny oraz prompty do pracy z GitHub Copilotem w IntelliJ IDEA. Nie kopiuj go do projektu roboczego studentów — zawiera rozwiązanie i podpowiedzi.

> **Zakres dostarczanego materiału:** jeden plik Markdown. Przykładowy kod i testy są osadzone w tym pliku; nie są osobnym, uruchamialnym projektem.

---

## 1. Przygotowanie przykładu od zera

### Stan początkowy demonstracji

Prowadzący otwiera w IntelliJ IDEA nowy, pusty katalog jako projekt. Nie używa `examples/11-starter-project` ani żadnego istniejącego kodu jako wejścia dla agenta. Ten przewodnik pozostaje poza workspace'em Copilota — student wkleja kolejno prompty z §6, a agent tworzy artefakty w nowym projekcie.

Docelowy projekt w trakcie demonstracji:

- Java 21, Maven, JUnit 5,
- pakiet bazowy `pl.edu.pjatk.mpr.scheduling`,
- bez Springa, REST, UI, bazy danych i dodatkowych bibliotek,
- domena, testy, dokumentacja, instrukcje Copilota, Skills, agents i SDD powstają iteracyjnie.

Przed zajęciami sprawdź, jaką wersję JDK i wtyczki GitHub Copilot uruchamiasz oraz czy IntelliJ rozpoznaje repository instructions, Agent Skills i custom agents. Obsługa tych formatów zależy od wersji klienta; brak automatycznego wykrycia nie blokuje demonstracji — pliki można jawnie dołączyć do Copilot Chat, o ile interfejs na to pozwala.

### Reguła prowadzenia demonstracji

Każdy prompt jest samodzielnym poleceniem do wklejenia w Chat, ale kolejne etapy zakładają, że agent utworzył pliki wymagane przez poprzednie etapy. Po każdym „pokaż plan i zaczekaj” prowadzący sprawdza wynik i jawnie zatwierdza następny krok. Nie pozwalaj agentowi generować kodu produkcyjnego przed zatwierdzeniem SDD.

Repozytorium MPR służy wyłącznie jako źródło dla prowadzącego do przygotowania lekcji. Tabela w dalszej części opisuje istniejące przykłady; agent pracujący w nowym pustym katalogu nie ma do nich dostępu i nie powinien ich potrzebować.

### Co już istnieje w repozytorium

Przykłady z wykładów 4–8 pokazują różne przyrosty modelu. Nie są jednym, zintegrowanym projektem:

| Źródło | Potwierdzony przykład |
|---|---|
| `examples/04-ddd-domain-discovery` | Konflikt sali i prowadzącego, brak sali jako odrzucenie, pierwsze scenariusze planowania. |
| `examples/05-ddd-building-blocks` | Cykl życia punktu programu, minimalny czas 15 minut, wymagania sali: pojemność, projektor i scena. |
| `examples/06-ddd-aggregates` | `DaySchedule` jako Aggregate Root, brak konfliktu sal, publikacja tylko niepustego planu, brak zmian po publikacji. |
| `examples/07-hexagonal-architecture` | Przypadek użycia oddzielony od domeny i adapterów; konflikt sali chroniony w modelu. |
| `examples/08-bounded-context` | Oddzielne modele kontekstów Programu i Rejestracji. |
| `examples/10-context-engineering` i `examples/11-starter-project` | Java 21, Maven, JUnit 5; półotwarte przedziały `[start, end)`; anulowane wydarzenie nie jest aktywne. |

Źródła nie rozstrzygają wszystkich kwestii jednakowo. Szczególnie opis domeny z wykładu 4 traktuje konflikty szkicu jako pytanie do eksperta, a agregat z wykładu 6 odrzuca konflikt już przy przypisaniu. Poniżej znajduje się **kanoniczny wariant referencyjny dla tego warsztatu** — decyzje te są jawne i można je zmienić przed rozpoczęciem pracy.

---

## 2. Docelowa subdomena i jej granice

### Cel biznesowy

Koordynator układa zaakceptowane punkty programu w salach i przedziałach czasu. Plan ma być wykonalny: sala spełnia wymagania wydarzenia, sala nie jest zajęta przez inne wydarzenie, a żaden prowadzący nie musi być jednocześnie w dwóch miejscach. Harmonogram dnia można opublikować dopiero po jego sprawdzeniu.

W języku DDD **subdomena** planowania jest realizowana przez **Bounded Context `Scheduling`**. Nazwa kontekstu nie oznacza, że cała domena konwentu należy do jednego agregatu.

### Właściciele danych i odpowiedzialności

| Obszar | Właściciel | Co udostępnia kontekstowi `Scheduling` |
|---|---|---|
| Treść i akceptacja punktu programu | `Program Management` | Identyfikator, wymagania, przypisanych prowadzących i informację, czy punkt jest zatwierdzony do planowania. |
| Sale i ich możliwości | `Venue Operations` | Identyfikator sali, pojemność i cechy techniczne, np. projektor oraz scena. |
| Przydział czasu i sal | `Scheduling` | Wpisy harmonogramu, konflikty, reguły publikacji oraz zdarzenia `SchedulePublished`. |
| Osobisty plan uczestnika | `Attendee Experience` | Odbiera opublikowany plan lub jego zmiany; nie jest częścią agregatu planowania. |
| Stoiska wystawców | `Exhibitor Management` | Inny proces przydziału; poza zakresem tej implementacji. |

`Scheduling` nie przejmuje własności katalogu wydarzeń ani sal. Aplikacja pobiera zewnętrzne dane przez porty i przekazuje domenie stabilne identyfikatory oraz potrzebny, zweryfikowany zestaw cech.

### Model referencyjny

```text
Program Management ── potwierdzone dane wydarzenia ──┐
                                                     v
Venue Operations ───── dane możliwości sali ───> Scheduling
                                                ├── DaySchedule (Aggregate Root, jeden dzień)
                                                ├── AgendaEntry (wpis wydarzenia)
                                                ├── TimeSlot (Value Object)
                                                └── RoomSuitabilityPolicy (polityka domenowa)
                                                     |
                                                     └── SchedulePublished
                                                           └── Attendee Experience
```

Jeden `DaySchedule` chroni reguły jednego dnia i jest granicą spójności transakcyjnej. Nie twórz jednego agregatu zawierającego cały konwent, wszystkich wydarzeń, uczestników i wystawców. Port repozytorium ładuje oraz zapisuje agregat dnia.

### Słownik docelowy

| Pojęcie | Znaczenie |
|---|---|
| Punkt programu (`ProgramEvent`) | Prelekcja, panel, warsztat lub turniej; jego treść i tożsamość należą do `Program Management`. |
| Wpis planu (`AgendaEntry`) | Przydział zaakceptowanego punktu do sali i przedziału w konkretnym dniu. |
| Prowadzący (`Speaker`) | Osoba przypisana do punktu programu; jeden punkt może mieć kilku prowadzących. |
| Sala (`Room`) | Zasób o stabilnym identyfikatorze, pojemności i możliwościach technicznych. |
| Przedział (`TimeSlot`) | Półotwarty przedział `[start, end)`, którego początek jest wcześniejszy niż koniec. |
| Plan dnia (`DaySchedule`) | Agregat wpisów jednego dnia, w stanie `DRAFT` albo `PUBLISHED`. |
| Konflikt | Nakładanie aktywnych wpisów w tej samej sali albo z tym samym prowadzącym. |
| Zdarzenie domenowe | Fakt, który już zaszedł, np. `SchedulePublished`; nie mylić z punktem programu. |

---

## 3. Kanoniczne decyzje biznesowe na potrzeby warsztatu

Poniższe reguły definiują **oczekiwany wynik tego ćwiczenia**. Jeśli prowadzący chce inną wersję, należy zmienić ten kontrakt i testy przed generowaniem SDD.

| ID | Reguła referencyjna | Dlaczego jest jawna |
|---|---|---|
| SCH-01 | Planować można wyłącznie punkt zatwierdzony w `Program Management`. `Scheduling` nie zmienia jego tytułu ani cyklu życia. | Wykład 5 rozdziela propozycję, potwierdzenie, planowanie, publikację i wycofanie. |
| SCH-02 | Każdy punkt ma dokładnie jeden wpis w jednym dniu. Ponowne przypisanie tego samego ID jako nowego wpisu jest odrzucane; przeniesienie wymaga osobnego przypadku użycia. | Tożsamość wydarzenia nie zależy od sali ani godziny. |
| SCH-03 | `TimeSlot` musi trwać co najmniej 15 minut, a jego początek musi być wcześniejszy od końca. | Minimalny czas 15 minut występuje w przykładzie wykładu 5. |
| SCH-04 | Przedział jest półotwarty: `[start, end)`. Wydarzenia 10:00–11:00 i 11:00–12:00 nie kolidują. | Semantyka jest zgodna z `TimeSlot.overlaps()` w przykładach 10–11. |
| SCH-05 | Wszystkie wpisy w `DaySchedule` muszą zaczynać się i kończyć w dacie tego agregatu. Wydarzenie przechodzące przez północ wymaga osobnej decyzji i nie jest obsługiwane. | Każdy plan dnia chroni lokalne niezmienniki pojedynczej daty. |
| SCH-06 | Dwa wpisy z tym samym `RoomId` nie mogą mieć nakładających się przedziałów. | Sala jest zasobem wyłącznym w danym czasie. |
| SCH-07 | Żaden `SpeakerId` nie może znajdować się w nakładających się wpisach — także w różnych salach. Sprawdzani są wszyscy prowadzący punktu, nie tylko pierwszy; porównanie odbywa się po stabilnym ID, nie nazwie wyświetlanej. | Reguła z opisu domeny wykładu 4; model z wykładu 10 dopuszcza wielu prowadzących. |
| SCH-08 | Sala jest odpowiednia, gdy jej pojemność spełnia minimalną pojemność punktu, a wymagany projektor i scena są dostępne. | Te trzy cechy istnieją w przykładzie polityki sali z wykładu 5. |
| SCH-09 | Konflikty są odrzucane już podczas przypisywania do szkicu. Szkic również musi być wewnętrznie wykonalny. | To wybrany wariant ćwiczenia; rozstrzyga różnicę między otwartym pytaniem z wykładu 4 a agregatem z wykładu 6. |
| SCH-10 | `DaySchedule` zaczyna w stanie `DRAFT`. Niepusty plan można opublikować; `PUBLISHED` jest niezmienny. | Zgodne z przykładem agregatu z wykładu 6. |
| SCH-11 | Koordynator może usunąć przypisanie ze szkicu, jeśli punkt został wycofany w `Program Management`; wycofany punkt nie blokuje zasobów. | Nie usuwaj po cichu historii punktu z innego kontekstu. |
| SCH-12 | Po publikacji zmiana sali lub odwołanie wymaga nowego, jawnego przypadku użycia rewizji/zmiany harmonogramu. Nie modyfikuj opublikowanego agregatu w miejscu. | Rewizjonowanie i dostarczanie powiadomień to następny przyrost, nie ukryty wyjątek od SCH-10. |

### Jawnie poza zakresem

- Automatyczny solver, optymalizacja wielu kryteriów i „najlepszy” harmonogram.
- Zapisy uczestników, limity miejsc na warsztatach i osobiste plany.
- Stoiska wystawców, logistyka budynku i zasoby techniczne wypożyczane niezależnie od sali.
- REST API, UI, JPA, migracje bazy, autoryzacja, powiadomienia i wdrożenie.
- Równoległe edycje kilku instancji planu dnia. W systemie produkcyjnym repozytorium musi zapewnić transakcję lub kontrolę wersji, aby dwa równoczesne polecenia nie ominęły SCH-06/SCH-07.
- Zmiana już opublikowanego planu. Wymaga odrębnej specyfikacji i modelu rewizji.

---

## 4. Rozwiązanie referencyjne

### Odpowiedzialności

| Element | Odpowiedzialność |
|---|---|
| `DaySchedule` | Pilnuje dnia, statusu szkic/opublikowany, unikalności wydarzenia, konfliktów sal i prowadzących, publikacji oraz dopuszczalnych modyfikacji. |
| `DaySchedule.assign(candidate, room)` | Jedyna operacja dodająca wpis; przekazuje wymagania do czystej `RoomSuitabilityPolicy`, a następnie chroni wszystkie niezmienniki przed zmianą kolekcji. |
| `AgendaEntry` | Przechowuje ID punktu, `RoomId`, `TimeSlot` i niezmienną kopię zbioru `SpeakerId`. Nie ma własnego repozytorium. |
| `TimeSlot` | Waliduje długość i porządek czasu; odpowiada za `overlaps()`. |
| `RoomSuitabilityPolicy` | Porównuje wymagania wydarzenia z możliwościami sali. Jest czystą polityką bez dostępu do repozytorium. |
| `ScheduleProgramEventHandler` | Orkiestruje pobranie zatwierdzonego snapshotu wydarzenia, danych sali i agregatu dnia, wywołuje domenę i zapisuje wynik. Nie zawiera reguł konfliktów. |
| `DayScheduleRepository` | Port odtwarzania i zapisu korzenia agregatu. |
| Porty wejściowe | Wyrażają możliwości aplikacji, np. `ScheduleProgramEvent` i `PublishDaySchedule`. |
| Porty wyjściowe | Dostarczają dane zewnętrzne i zapisują wynik, np. `ConfirmedProgramEventProvider`, `RoomCapabilitiesProvider`, `DayScheduleRepository`, `DomainEventPublisher`. |

### Proponowany układ pakietów

```text
src/main/java/pl/edu/pjatk/mpr/scheduling/
├── domain/
│   ├── model/       ConventionId, ProgramEventId, SpeakerId, RoomId,
│   │                TimeSlot, RoomRequirements, RoomCapabilities,
│   │                SchedulingCandidate, AgendaEntry, DaySchedule
│   ├── policy/      RoomSuitabilityPolicy
│   ├── event/       SchedulePublished
│   └── exception/   DomainRuleViolation
├── application/
│   ├── port/in/     ScheduleProgramEvent, PublishDaySchedule
│   ├── port/out/    ConfirmedProgramEventProvider,
│   │                RoomCapabilitiesProvider, DayScheduleRepository,
│   │                DomainEventPublisher
│   └── service/     ScheduleProgramEventHandler
└── adapter/
    └── memory/      adapter in-memory dla portów wyjściowych
```

W testach zachowaj analogiczne pakiety pod `src/test/java`. Nie twórz adaptera REST, UI ani JPA w tym ćwiczeniu.

### Przebieg polecenia

1. Handler dostaje `ScheduleProgramEventCommand` z `ProgramEventId`, `RoomId`, datą i `TimeSlot`.
2. Pobiera zatwierdzony snapshot wydarzenia z `Program Management`. Brak lub status inny niż zatwierdzony kończy się czytelnym odrzuceniem.
3. Pobiera możliwości wskazanej sali z `Venue Operations`. Nieznana sala jest odrzucana.
4. Pobiera `DaySchedule` dla konwentu i daty albo tworzy pusty agregat w stanie `DRAFT`.
5. Handler przekazuje kandydata oraz snapshot sali do `DaySchedule.assign`.
6. Agregat wywołuje czystą `RoomSuitabilityPolicy`, sprawdza status, datę, duplikat i oba konflikty; dopiero po powodzeniu dodaje `AgendaEntry`.
7. Handler zapisuje agregat. Konflikt jest błędem domenowym, nie odpowiedzią „sukces” z ostrzeżeniem.
8. Publikacja wywołuje `publish()`, zapisuje zmianę i publikuje `SchedulePublished` przez port. Zdarzenie zawiera identyfikator konwentu, datę i wersję lub identyfikator publikacji.

### Referencyjny fragment `TimeSlot`

Kompletna klasa Java; nazwa pakietu zależy od wybranego przykładu:

```java
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

public record TimeSlot(LocalDateTime start, LocalDateTime end) {
    public TimeSlot {
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(end, "end");
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("Start must be before end");
        }
        if (Duration.between(start, end).toMinutes() < 15) {
            throw new IllegalArgumentException("A program event must last at least 15 minutes");
        }
    }

    public boolean overlaps(TimeSlot other) {
        Objects.requireNonNull(other, "other");
        return start.isBefore(other.end) && other.start.isBefore(end);
    }

    public boolean isOn(LocalDate day) {
        Objects.requireNonNull(day, "day");
        return start.toLocalDate().equals(day) && end.toLocalDate().equals(day);
    }
}
```

### Referencyjny fragment polityki dopasowania sali

Kompletna klasa z typami wejściowymi jako zagnieżdżonymi rekordami:

```java
import java.util.Objects;

public final class RoomSuitabilityPolicy {
    public record Requirements(int minimumCapacity, boolean projectorRequired, boolean stageRequired) {
        public Requirements {
            if (minimumCapacity < 1) {
                throw new IllegalArgumentException("minimumCapacity must be positive");
            }
        }
    }

    public record Capabilities(String roomId, int capacity, boolean projector, boolean stage) {
        public Capabilities {
            if (roomId == null || roomId.isBlank()) {
                throw new IllegalArgumentException("roomId must not be blank");
            }
            if (capacity < 1) {
                throw new IllegalArgumentException("capacity must be positive");
            }
        }
    }

    public boolean isSuitable(Requirements requirements, Capabilities room) {
        Objects.requireNonNull(requirements, "requirements");
        Objects.requireNonNull(room, "room");
        return room.capacity() >= requirements.minimumCapacity()
                && (!requirements.projectorRequired() || room.projector())
                && (!requirements.stageRequired() || room.stage());
    }
}
```

W docelowym modelu `String roomId` zostaje zastąpiony `RoomId`. Dane możliwości sali są snapshotem pobranym przez port, a nie kopią odpowiedzialności `Venue Operations`.

### Wymagania dla `DaySchedule.assign`

To kontrakt metody, nie samodzielny plik. Dopasuj nazwy do aktualnego modelu; nie przenoś orkiestracji portów do agregatu.

```java
public void assign(SchedulingCandidate candidate, RoomCapabilities room) {
    requireDraft();
    requireCandidateForThisDay(candidate);
    requireEventNotAlreadyAssigned(candidate.eventId());
    requireRoomSuitable(candidate.requirements(), room);
    requireNoRoomConflict(candidate.roomId(), candidate.timeSlot());
    requireNoSpeakerConflict(candidate.speakerIds(), candidate.timeSlot());
    entries.add(AgendaEntry.from(candidate));
}
```

`requireNoRoomConflict` porównuje przedział tylko z wpisami o tym samym `RoomId`. `requireNoSpeakerConflict` sprawdza przecięcie zbiorów wszystkich prowadzących. Oba wykorzystują ten sam `TimeSlot.overlaps()`. Agregat nie odpytuje innych agregatów ani zewnętrznych usług.

### Oczekiwane przypadki testowe

| Przypadek | Oczekiwany rezultat |
|---|---|
| Nakładanie w tej samej sali | Odrzucenie jako konflikt sali. |
| To samo `RoomId`, ale inna nazwa sali | Odrzucenie; nazwa wyświetlana nie definiuje tożsamości zasobu. |
| Ten sam czas w różnych salach i z różnymi prowadzącymi | Przyjęcie. |
| Nakładanie w różnych salach z tym samym prowadzącym | Odrzucenie jako konflikt prowadzącego. |
| To samo `SpeakerId`, ale inne imię wyświetlane | Odrzucenie; prowadzący porównywani są po stabilnym ID. |
| Panel z kilkoma prowadzącymi, z których jeden jest już zajęty | Odrzucenie. |
| Przedziały tej samej sali stykają się na granicy | Przyjęcie. |
| Punkt przypisany drugi raz lub do innego dnia | Odrzucenie. |
| Sala ma zbyt małą pojemność albo brakuje wymaganej cechy | Odrzucenie. |
| Przedział ma mniej niż 15 minut, jest pusty lub odwrócony | Odrzucenie przy tworzeniu `TimeSlot`. |
| Plan jest pusty przy publikacji | Odrzucenie. |
| Plan opublikowany przyjmuje zwykłą zmianę | Odrzucenie. |
| Wpis wycofany ze szkicu | Zasoby pozostają dostępne; zdarzenie nie jest fizycznie kasowane z obcego kontekstu. |

Przykładowe, wykonywalne testy JUnit 5 dla modelu ze startera (dopasuj pakiet do repozytorium):

```java
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DayScheduleConflictTest {
    private static final LocalDate DAY = LocalDate.of(2026, 5, 16);
    private static final Speaker ADA = new Speaker("s-1", "Ada Nowak");
    private static final Speaker JAN = new Speaker("s-2", "Jan Kowalski");

    @Test
    void rejects_overlapping_events_in_same_room() {
        var schedule = new DaySchedule(DAY);
        schedule.schedule(event("e-1", "room-a", 10, 0, 11, 0, ADA));

        assertThrows(SchedulingException.class,
                () -> schedule.schedule(event("e-2", "room-a", 10, 30, 11, 30, JAN)));
    }

    @Test
    void rejects_overlapping_events_with_same_speaker_in_different_rooms() {
        var schedule = new DaySchedule(DAY);
        schedule.schedule(event("e-1", "room-a", 10, 0, 11, 0, ADA));

        assertThrows(SchedulingException.class,
                () -> schedule.schedule(event("e-2", "room-b", 10, 30, 11, 30, ADA)));
    }

    @Test
    void allows_adjacent_events_in_same_room() {
        var schedule = new DaySchedule(DAY);
        schedule.schedule(event("e-1", "room-a", 10, 0, 11, 0, ADA));

        assertDoesNotThrow(
                () -> schedule.schedule(event("e-2", "room-a", 11, 0, 12, 0, JAN)));
    }

    private static ScheduledEvent event(
            String id, String roomId, int startHour, int startMinute,
            int endHour, int endMinute, Speaker... speakers) {
        var slot = new TimeSlot(
                LocalDateTime.of(DAY, LocalTime.of(startHour, startMinute)),
                LocalDateTime.of(DAY, LocalTime.of(endHour, endMinute)));
        var room = new Room(roomId, roomId);
        return new ScheduledEvent(
                new EventId(id), "Punkt programu", slot, room, Set.of(speakers));
    }
}
```

W docelowym zestawie dodaj również testy dla wszystkich wierszy SCH-02–SCH-12. Testy `TimeSlot` powinny osobno sprawdzić nakładanie, styk na granicy, rozłączne przedziały, równy początek, równy koniec, `start == end`, odwrócony przedział, 14 minut 59 sekund, dokładnie 15 minut i przejście przez północ.

Nie zastępuj rzeczywistych asercji komentarzami z powyższej listy. To indeks przypadków do zaimplementowania. Odrzucenie powinno sprawdzać typ wyjątku/błąd domenowy i — jeśli projekt je definiuje — stabilny kod reguły, nie kruchy tekst wyjątku.

---

## 5. Runbook demonstracji od pustego projektu

1. W IntelliJ IDEA utwórz i otwórz pusty katalog `convention-scheduling`.
2. Otwórz Copilot Chat w Agent Mode, jeśli jest dostępny. W przeciwnym razie użyj Chat i zatwierdzaj proponowane zmiany ręcznie.
3. Wklej kolejno Prompty 0–11 z §6, zachowując tę samą rozmowę Copilota.
4. Po Promptach 0 i 1 zatrzymaj się na decyzjach domenowych; prowadzący zatwierdza wariant referencyjny z §3.
5. Po każdym promptcie tworzącym pliki sprawdź listę zmian i zatwierdź wyłącznie oczekiwany zakres.
6. SDD zatwierdź przed pierwszą implementacją.
7. Po Promptach 8–10 uruchom `mvn test`; nie przechodź dalej po czerwonym teście bez wyjaśnienia przyczyny.
8. Zakończ Promptem 11 i samodzielnie obejrzyj końcowy diff.

Prompty są przygotowane do wklejenia w kolejności; nie wymagają otwierania `examples/11-starter-project`. Późniejsze prompty każą agentowi odczytać artefakty utworzone wcześniej. Jeśli zmienisz rozmowę, jawnie dołącz pliki dokumentacji, instrukcji, Skills i SDD z projektu.

### Co obserwować

- Czy agent rozpoznaje, że projekt jest pusty, zamiast wymyślać istniejące klasy?
- Czy zadaje pytania przed utrwaleniem decyzji biznesowych?
- Czy dokumentacja, instrukcje, Skills, agents i SDD tworzą spójny ciąg?
- Czy agent w IntelliJ faktycznie ładuje wygenerowane instrukcje/Skills/agents, czy trzeba mu je dołączyć?
- Czy `DaySchedule` chroni niezmienniki, a handler tylko orkiestruje porty?
- Czy sprawdzani są wszyscy prowadzący po ID oraz wymagania sali?
- Czy raport pokazuje realny wynik `mvn test` i zakres diffu?

---

## 6. Gotowe prompty do Copilot Chat

Wklejaj prompty po kolei do **tej samej rozmowy** w nowym pustym projekcie. Każdy prompt zawiera zakres i ograniczenia, a kolejne odwołują się do plików utworzonych przez wcześniejsze etapy. Przy generowaniu plików używaj Agent Mode tylko wtedy, gdy jest dostępny i rozumiesz proponowane zmiany.

### Prompt 0 — utworzenie szkieletu projektu Java

```text
Jesteś w IntelliJ IDEA w katalogu `convention-scheduling`, który ma być
nowym, pustym projektem. Najpierw sprawdź zawartość workspace'u. Nie nadpisuj
ani nie usuwaj istniejących plików.

Chcę minimalny projekt:
- Java 21,
- Maven,
- JUnit 5,
- groupId `pl.edu.pjatk.mpr`,
- artifactId `convention-scheduling`,
- pakiet bazowy `pl.edu.pjatk.mpr.scheduling`.

Najpierw pokaż plan plików i komend, które chcesz wykonać. Nie dodawaj jeszcze
kodu domenowego, Springa, REST, UI, bazy danych, wrappera ani innych bibliotek.
Po mojej akceptacji utwórz `pom.xml`, katalogi `src/main/java` i
`src/test/java`, minimalny `.gitignore` dla Java/Maven/IDE oraz krótkie
`README.md` z komendą `mvn test`.

Następnie uruchom `mvn test`. Podaj dokładną komendę i rzeczywisty wynik.
Jeżeli Maven lub JDK 21 nie są dostępne, zgłoś to; nie instaluj narzędzi
ani nie zmieniaj konfiguracji systemu.
```

### Prompt 1 — odkrywanie wymagań i pytania do prowadzącego

```text
Projekt jest nowy i nie zawiera jeszcze kodu domenowego. Analizujemy potrzebę:

„Koordynator konwentu układa zaakceptowane punkty programu w salach i czasie.
Plan nie może podwójnie przydzielić sali ani prowadzącego. Sala musi spełniać
wymagania punktu programu. Koordynator chce publikować gotowy plan każdego dnia.”

Kontekst biznesowy:
- punktem programu może być prelekcja, panel, warsztat lub turniej;
- punkt może mieć kilku prowadzących;
- sale mają pojemność i cechy techniczne, np. projektor i scenę;
- plan dotyczy jednego konwentu, który trwa przez kilka dni;
- osobiste plany uczestników i stoiska wystawców są innymi obszarami.

Potraktuj poniższe reguły jako PROPOZYCJE do zatwierdzenia, nie jako fakty:
- planować można tylko zaakceptowany punkt; Program Management nadal jest
  właścicielem jego treści i cyklu życia;
- jeden punkt może mieć jeden wpis w jednym dniu; przeniesienie to osobny
  przypadek użycia;
- przedział trwa co najmniej 15 minut, jest półotwarty `[start, end)` i nie
  przechodzi przez północ;
- konflikt sali porównuje stabilny RoomId, konflikt prowadzącego — wszystkie
  SpeakerId, także w różnych salach;
- sala musi spełniać minimum pojemności oraz wymagania projektora/sceny;
- konflikty blokują już przypisanie do szkicu; publikować można tylko
  niepusty plan; opublikowany plan jest niezmienny;
- wycofanie może usunąć przypisanie tylko ze szkicu; zmiany po publikacji,
  zapisy uczestników, solver, API, UI i baza są poza pierwszym zakresem.

Nie twórz ani nie zmieniaj plików i nie pisz kodu.
1. Oddziel fakty podane w opisie, propozycje powyżej, założenia i pytania.
2. Zadaj mi tylko pytania, których odpowiedź zmieni reguły lub granice domeny.
3. Dla każdej propozycji pokaż jej konsekwencję i test, który ją potwierdzi.
4. Nie wybieraj sam, które propozycje akceptuję.
5. Zakończ tabelą decyzji SCH-01–SCH-12, właścicielami decyzji oraz
   kryteriami akceptacji.

Poczekaj na moje odpowiedzi. Kiedy odpowiem „Zatwierdzam propozycje SCH-01–SCH-12”,
traktuj je jako decyzje użytkownika dla warsztatu i przejdź do Promptu 2.
Nie przedstawiaj ich jako prawd odkrytych w pustym projekcie.
```

**Punkt kontroli prowadzącego:** po odpowiedzi Copilota potwierdź reguły z §3 albo jawnie zmień wybrane. Prompt 1 powtarza ich skróconą treść, ponieważ w pustym projekcie agent nie widzi tego pliku.

### Prompt 2 — wygenerowanie dokumentacji domeny

```text
Użyj zatwierdzonych decyzji SCH-* z poprzedniej części tej rozmowy jako
kontraktu domenowego. Workspace jest nowym projektem Java, więc nie twierdź,
że klasy lub implementacja już istnieją.

Najpierw pokaż plan dokumentów i źródła każdej decyzji. Nie edytuj plików,
dopóki nie zaakceptuję planu. Po akceptacji utwórz wyłącznie:
- `docs/domain/scheduling/README.md` — cel, zakres i granice subdomeny,
- `docs/domain/scheduling/GLOSSARY.md` — język domeny z przykładami,
- `docs/domain/scheduling/RULES.md` — zatwierdzone reguły SCH-* i kryteria,
- `docs/domain/scheduling/CONTEXT-MAP.md` — Program Management,
  Venue Operations, Scheduling i Attendee Experience,
- `docs/domain/scheduling/DECISIONS.md` — decyzje, ich właściciel,
  uzasadnienie i otwarte pytania.

Rozróżniaj zatwierdzone wymagania, propozycje oraz pytania. Nie dopisuj
nieuzgodnionych przerw między wydarzeniami, stref czasowych, rezerwacji
uczestników ani optymalizacji planu. Wskaż, że `Scheduling` nie jest
właścicielem treści punktu programu ani danych źródłowych o salach.
Po utworzeniu sprawdź spójność plików i pokaż diff. Nie generuj kodu.
```

### Prompt 3 — wygenerowanie instrukcji dla Copilota

```text
Przeczytaj `docs/domain/scheduling/README.md`, `GLOSSARY.md`, `RULES.md`,
`CONTEXT-MAP.md` i `DECISIONS.md`. Wygeneruj krótkie instrukcje pracy
GitHub Copilot nad nowym projektem Scheduling.

Najpierw pokaż plan i treść proponowanych reguł; po mojej akceptacji utwórz:
1. `.github/copilot-instructions.md` — krótkie reguły dla całego repo:
   język domeny, zakaz zgadywania decyzji, najpierw analiza i plan, testy,
   zakres zmian, jawne raportowanie wyników.
2. `.github/instructions/scheduling-domain.instructions.md` z zakresem
   `applyTo` dla `src/main/java/pl/edu/pjatk/mpr/scheduling/**/*.java` oraz
   `src/test/java/pl/edu/pjatk/mpr/scheduling/**/*.java`, tylko wtedy, gdy
   sprawdziłeś, że format i instrukcje ścieżkowe są obsługiwane przez
   używaną wersję Copilota w IntelliJ IDEA.

Instrukcje nie mogą duplikować całej dokumentacji. Nie opisuj nieistniejących
klas jako faktu, nie wymagaj frameworka ani nie obiecuj, że tekstowe reguły
egzekwują uprawnienia. Jeśli IntelliJ nie ładuje instrukcji ścieżkowych,
utwórz tylko plik repozytorium i napisz, jak prowadzący ma jawnie dołączyć
dokumenty do Copilot Chat. Nie twórz Skills ani agentów w tym kroku.
```

### Prompt 4 — wygenerowanie Skills analitycznych i specyfikacyjnych

```text
Na podstawie zatwierdzonej dokumentacji domeny i `.github/copilot-instructions.md`
zaprojektuj Skills. Najpierw pokaż macierz: nazwa, warunek użycia, wejścia,
kroki, rezultat i warunek zatrzymania. Po mojej akceptacji utwórz wyłącznie:

- `.github/skills/scheduling-analysis/SKILL.md` — analiza wymagań bez edycji,
- `.github/skills/scheduling-specification/SKILL.md` — tworzenie/review SDD,
- `.github/skills/scheduling-review/SKILL.md` — review tylko do odczytu.

Każdy SKILL.md ma poprawne metadane `name` i konkretne `description`,
wymagane źródła, procedurę, ograniczenia i definicję ukończenia. Skills mają
rozdzielać fakty, założenia i decyzje oraz zatrzymywać pracę przy sprzeczności.
Nie dodawaj jeszcze Skill implementującego kod — powstanie po zatwierdzeniu SDD.
Nie generuj kodu, skryptów ani dodatkowych plików.

Sprawdź, czy używana wersja Copilota w IntelliJ rozpoznaje Agent Skills.
Jeśli nie, opisz jawne dołączanie SKILL.md do rozmowy i nie twierdź,
że aktywacja jest automatyczna.
```

### Prompt 5 — wygenerowanie custom agents

```text
Przeczytaj dokumentację domeny, `.github/copilot-instructions.md` i istniejące
Skills. Zaprojektuj custom agents dla projektu Scheduling. Najpierw pokaż
macierz rola | zadanie | wejścia | wynik | potrzebne narzędzia. Po mojej
akceptacji utwórz pliki wyłącznie wtedy, gdy bieżąca wersja Copilota
w IntelliJ obsługuje ten format:

- `.github/agents/scheduling-analyst.agent.md` — analiza bez edycji,
- `.github/agents/scheduling-spec-writer.agent.md` — przygotowanie SDD,
- `.github/agents/scheduling-implementer.agent.md` — wykonanie zatwierdzonego
  przyrostu przy użyciu właściwego Skill,
- `.github/agents/scheduling-reviewer.agent.md` — review bez edycji.

Użyj tylko metadanych wspieranych przez aktualnego klienta. Ograniczenia
narzędzi deklaruj jako egzekwowalne tylko wtedy, gdy klient rzeczywiście
je wymusza. Reviewer ma raportować konkretne problemy z lokalizacją i dowodem.
Nie modyfikuj dokumentacji, SDD ani kodu w tym kroku. Jeśli format nie jest
obsługiwany, nie twórz pozornie aktywnych definicji; wypisz instrukcję użycia
zwykłego Copilot Chat jako fallback.
```

### Prompt 6 — wygenerowanie SDD

```text
Użyj zatwierdzonych plików w `docs/domain/scheduling/` jako źródła wymagań.
Przygotuj Spec-Driven Development dla nowego projektu Scheduling.

Najpierw wykonaj analizę bez edycji:
- zmapuj każdą regułę SCH-* na kryteria Given/When/Then i przypadki testowe,
- opisz model: `DaySchedule` jako Aggregate Root jednego dnia,
  `AgendaEntry`, `TimeSlot`, identyfikatory, wymagania/możliwości sali,
- opisz granice `Program Management`, `Venue Operations` i `Scheduling`,
- zaproponuj porty aplikacyjne i zakres adaptera in-memory,
- pokaż zależności, ryzyka, otwarte pytania i pliki do utworzenia.

Nie twórz implementacji. Zatrzymaj się, jeśli dokumenty są sprzeczne lub
reguła SCH-* nie ma kryterium akceptacji. Po mojej akceptacji utwórz tylko:
- `docs/specs/scheduling/00-context.md`,
- `docs/specs/scheduling/01-requirements.md`,
- `docs/specs/scheduling/02-acceptance-criteria.md`,
- `docs/specs/scheduling/03-design.md`,
- `docs/specs/scheduling/04-implementation-plan.md`.

Plan podziel na małe przyrosty: value objects/polityka sali; agregat dnia
i konflikty; przypadki użycia/porty/adapter in-memory. Zachowaj out-of-scope
z dokumentacji. Każde kryterium ma ID SCH-* i wskazany test. Pokaż diff
i poczekaj na review SDD przed kodem.
```

### Prompt 7 — wygenerowanie Skills implementacyjnych

```text
Zatwierdzone SDD znajduje się w `docs/specs/scheduling/`. Na jego podstawie
zaprojektuj Skills, które będą implementować rozwiązanie. Nie implementuj
jeszcze kodu.

Pokaż najpierw mapę przyrost | SCH-* | odpowiedzialność | pliki | testy |
zależności. Po mojej akceptacji utwórz wyłącznie:
- `.github/skills/scheduling-domain-model/SKILL.md` — value objects
  i dopasowanie sali,
- `.github/skills/scheduling-day-schedule/SKILL.md` — agregat dnia,
  konflikty, publikacja i testy,
- `.github/skills/scheduling-application-flow/SKILL.md` — handler, porty,
  adaptery in-memory i integracja,
- `.github/skills/scheduling-review/SKILL.md` — aktualizację checklisty
  review względem wszystkich SCH-*.

Każdy Skill musi wskazywać konkretne dokumenty SDD, ograniczać się do jednego
przyrostu, wymagać testów, zabraniać decyzji domenowych bez zgody i zawierać
warunki zatrzymania. Nie dodawaj nowych plików poza wymienionymi.
Sprawdź ich metadane i obsługę przez IntelliJ. Jeśli Skills nie są
automatycznie wykrywane, przygotuj jasny sposób jawnego użycia SKILL.md.
```

### Prompt 8 — implementacja modelu domenowego

```text
Wykonaj pierwszy przyrost z `docs/specs/scheduling/04-implementation-plan.md`.
Przeczytaj `docs/specs/scheduling/` oraz użyj
`.github/skills/scheduling-domain-model/SKILL.md` (jeśli nie jest aktywny,
odczytaj go i zastosuj ręcznie).

Przed edycją pokaż plan plików i testów; poczekaj na moją akceptację.
Następnie dodaj wyłącznie:
- value objects stabilnych ID wydarzenia, sali i prowadzącego,
- `TimeSlot` z SCH-03–SCH-05,
- wymagania punktu programu i możliwości sali,
- czystą `RoomSuitabilityPolicy` dla pojemności, projektora i sceny,
- testy jednostkowe dla reguł tych typów.

Nie implementuj agregatu, handlera, repozytorium, API, UI, bazy ani frameworka.
Nie przenoś własności danych sali do Scheduling. Uruchom `mvn test` i pokaż
rzeczywisty rezultat oraz mapowanie testów na SCH-*.
```

### Prompt 9 — implementacja agregatu harmonogramu dnia

```text
Wykonaj drugi przyrost zatwierdzonego SDD. Przeczytaj specyfikację,
`docs/domain/scheduling/RULES.md` i zastosuj
`.github/skills/scheduling-day-schedule/SKILL.md` (odczytaj ręcznie, jeśli
Copilot w IntelliJ nie aktywował Skill automatycznie).

Najpierw pokaż plan i testy, a potem zaczekaj na akceptację. Zaimplementuj:
- `DaySchedule` jako Aggregate Root jednego konwentu i dnia,
- `AgendaEntry` z niemutowalnym zbiorem SpeakerId,
- przypisanie wyłącznie potwierdzonego snapshotu wydarzenia,
- unikalność ProgramEventId,
- brak konfliktu RoomId oraz dowolnego wspólnego SpeakerId,
- sprawdzanie tożsamości po ID, nie po nazwie wyświetlanej,
- szkic, publikację niepustego planu i blokadę zwykłych zmian po publikacji,
- wycofanie wpisu tylko ze szkicu.

Dodaj testy dla każdego kryterium SCH-02–SCH-12, w tym: ten sam RoomId
z inną nazwą, ten sam SpeakerId z inną nazwą, wielu prowadzących,
różne sale, styk przedziałów, publikacja i odmowa mutacji po publikacji.
Nie twórz jeszcze handlera ani adapterów. Uruchom `mvn test`, pokaż wynik
i diff. Zatrzymaj się, jeśli potrzebujesz zmiany zatwierdzonego SDD.
```

### Prompt 10 — implementacja przypadku użycia i portów

```text
Wykonaj trzeci przyrost zatwierdzonego SDD. Przeczytaj specyfikację i użyj
`.github/skills/scheduling-application-flow/SKILL.md` (odczytaj go jawnie,
jeśli Skill nie jest automatycznie aktywny).

Najpierw pokaż plan plików, testów i przepływu danych; poczekaj na akceptację.
Zaimplementuj minimalny przypadek użycia w architekturze heksagonalnej:
- port wejściowy `ScheduleProgramEvent`,
- komendę z EventId, RoomId, datą i TimeSlot,
- port pobrania zatwierdzonego snapshotu Program Management,
- port pobrania możliwości sali Venue Operations,
- `DayScheduleRepository`,
- handler orkiestrujący pobranie danych, wywołanie agregatu i zapis,
- port publikacji zdarzeń domenowych oraz `SchedulePublished`,
- prosty adapter in-memory i test handlera.

Domena nie może znać adapterów ani zależeć od Copilota. Zdarzenie publikuj
dopiero po pomyślnym zapisie; nie udawaj atomowości, której adapter in-memory
nie zapewnia. Nie dodawaj REST, UI, JPA, bazy ani nowych zależności.
Uruchom `mvn test` i pokaż rzeczywisty wynik.
```

### Prompt 11 — końcowa weryfikacja i review

```text
Nie zmieniaj jeszcze plików. Wykonaj końcowy przegląd projektu względem
`docs/specs/scheduling/` oraz SCH-01–SCH-12.

1. Uruchom `mvn test` i zacytuj dokładny wynik; nie zakładaj, że testy przeszły.
2. Zmapuj każde SCH-* na implementację i test.
3. Sprawdź granice agregatu, porównywanie stabilnych ID, półotwarte przedziały,
   wymagania sal, publikację oraz wycofanie.
4. Sprawdź, czy domena jest niezależna od adapterów/frameworków i czy
   handler nie zawiera reguł biznesowych.
5. Wypisz tylko konkretne błędy lub luki z plikiem/symbolem i dowodem.
6. Wskaż zmiany poza zakresem, niespełnione kryteria oraz nierozstrzygnięte
   decyzje.

Nie naprawiaj niczego i nie generuj sukces-shaped fallback. Po raporcie
zatrzymaj się; poprawki wykonam osobnym, zatwierdzonym przyrostem.
```

---

## 7. Szablon SDD do oceny

Użyj jako wzorca, nie jako dodatkowego pliku do repozytorium. Prowadzący powinien ocenić, czy agent poprawnie uzupełnił sekcje z dowodami.

```markdown
# Scheduling — [krótki zakres]

## Kontekst i źródła
- Repozytorium / commit:
- Dokumenty domeny:
- Właściciele danych:
- Potwierdzone fakty:

## Problem i cel
- Problem użytkownika:
- Wartość biznesowa:
- Zakres:
- Poza zakresem:

## Język i reguły
- Pojęcia:
- SCH-*:
- Źródło i właściciel każdej decyzji:

## Przypadki użycia
- ScheduleProgramEvent:
- PublishDaySchedule:
- WithdrawProgramEvent (tylko szkic):

## Kryteria akceptacji
- Given / When / Then z identyfikatorem SCH-*:
- Przypadki brzegowe:
- Negatywne scenariusze:

## Projekt
- Bounded Context:
- Agregaty i granice:
- Value Objects:
- Polityki domenowe:
- Porty i odpowiedzialności aplikacji:
- Zdarzenia domenowe:
- Inwarianty, które chroni repozytorium/transakcja:

## Plan implementacji
- Przyrost:
- Pliki:
- Testy przed kodem:
- Kryteria dowodu:
- Ryzyko i zależności:

## Otwarte pytania i decyzje
- Pytanie:
- Kto podejmuje decyzję:
- Czy blokuje implementację:
```

---

## 8. Kryteria ukończenia i review

### Definition of Done dla implementacji

- [ ] Każda reguła w zakresie ma identyfikator SCH-* i co najmniej jeden test.
- [ ] `TimeSlot` waliduje porządek, minimum 15 minut, półotwartą semantykę i datę.
- [ ] Agregat nie przydziela drugi raz tego samego punktu.
- [ ] Konflikt sali oraz dowolnego wspólnego prowadzącego jest odrzucany.
- [ ] Sala spełnia wymagania pojemności i wyposażenia.
- [ ] Niepusty plan szkicu można opublikować, pustego — nie.
- [ ] Po publikacji agregat nie przyjmuje zwykłych zmian.
- [ ] Logika domeny nie zależy od IntelliJ, Copilota, Springa, JPA ani adaptera.
- [ ] Handler używa portów; adapter in-memory można zastąpić bez zmiany domeny.
- [ ] Testy zostały rzeczywiście uruchomione; wynik jest zapisany.
- [ ] Diff nie zawiera zmian poza zaakceptowanym zakresem.

### Definition of Done dla artefaktów AI

- [ ] Dokumentacja ma źródła i rozdziela fakty od decyzji.
- [ ] Instrukcje repozytorium są krótkie i nie powielają całej dokumentacji.
- [ ] Skills mają właściwy zakres, konkretny opis, procedurę i warunki stop.
- [ ] Agent analityczny i reviewer są tylko do odczytu, jeśli klient egzekwuje ten limit.
- [ ] Agent reviewer podaje lokalizację i dowód dla każdego problemu.
- [ ] Działanie każdego pliku sprawdzono w rzeczywistej wersji Copilota w IntelliJ.
- [ ] Brak obsługi formatu w pluginie jest jawnie zgłoszony; nie symulujemy aktywacji.

### Wynik, którego nie należy akceptować

- Agent wymyślił zasady dotyczące przerw, stref czasowych, limitów warsztatów lub uprawnień.
- Cały `Convention` i wszystkie wpisy są jednym agregatem bez uzasadnienia.
- Konflikt jest sprawdzany tylko w kontrolerze albo tylko przez UI.
- Prowadzący są porównywani nazwą wyświetlaną zamiast stabilnym ID.
- Szkic może zawierać konflikty mimo przyjętego wariantu SCH-09.
- Implementacja publikuje zdarzenie przed trwałym zapisem albo udaje sukces po błędzie.
- Agent dodaje API, JPA, UI lub bibliotekę bez zatwierdzonego wymagania.
- Reviewer modyfikuje pliki albo raportuje „brak problemów” bez sprawdzenia zakresu.
- Podsumowanie twierdzi, że testy przeszły, choć nie ma wyniku uruchomienia.

---

## 9. Mapa istniejących materiałów

Wykładowca może zestawić rozwiązanie z wcześniejszymi przykładami:

- `examples/04-ddd-domain-discovery/domain-brief.md` — język, proces i otwarte pytania domeny.
- `examples/04-ddd-domain-discovery/solution/` — pierwsze reguły konfliktu sali i prowadzącego.
- `examples/05-ddd-building-blocks/README.md` — statusy punktu programu, VO, wymagania i dopasowanie sal.
- `examples/05-ddd-building-blocks/class-diagram.md` — taktyczny model i zależności.
- `examples/06-ddd-aggregates/README.md` — korzeń harmonogramu dnia i publikacja.
- `examples/07-hexagonal-architecture/README.md` — porty i adaptery przypadku użycia.
- `examples/08-bounded-context/README.md` — granica Program / Rejestracja i translator kontraktu.
- `examples/10-context-engineering/` — dokumentacja kontekstu, tests-first flow i starter.
- `examples/11-starter-project/` — materiał referencyjny do porównania konwencji Java/Maven; nie jest punktem startowym demonstracji od zera.

Docelowy projekt warsztatowy łączy wybrane reguły tych lekcji jako **nowy, zatwierdzony kontrakt**. Nie należy twierdzić, że istniejący katalog zawiera już tę kompletną implementację.
