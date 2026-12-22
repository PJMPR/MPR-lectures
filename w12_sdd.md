# Demonstracja SDD z GitHub Copilotem — aplikacja Scheduling

## Cel demonstracji

Prezentacja pokazuje ogólny proces Specification-Driven Development. Copilot nie zaczyna od swobodnego generowania kodu. Najpierw pomaga odkryć i zapisać wymagania, następnie projektuje rozwiązanie, dzieli je na małe przyrosty, implementuje zatwierdzoną specyfikację i weryfikuje zgodność wyniku.

Efektem ma być kompletna aplikacja webowa w Java 21 i Spring Boot do układania harmonogramu konwentu. Przykład kontynuuje domenę z wcześniejszych wykładów o DDD.

Demonstracja ma pokazać, że:

- specyfikacja jest źródłem prawdy dla implementacji;
- decyzje biznesowe zapadają przed napisaniem kodu;
- każda reguła ma identyfikator, kryterium akceptacji i test;
- Copilot pracuje małymi, zatwierdzanymi przyrostami;
- model domenowy nie zależy od Springa, MVC, Thymeleaf ani bazy;
- kontrolery, formularze i repozytoria są adapterami podłączonymi do portów;
- review porównuje implementację ze specyfikacją, a nie tylko sprawdza kompilację.

## Kontekst domenowy

Koordynator przypisuje zatwierdzone punkty programu konwentu do sal i przedziałów czasu, przegląda plan dnia, usuwa wpisy ze szkicu i publikuje gotowy harmonogram.

Docelowa subdomena to planowanie programu, realizowane przez Bounded Context "Scheduling".

| Bounded Context | Odpowiedzialność | Dane dla Scheduling |
|---|---|---|
| Program Management | Treść i zatwierdzanie punktów | ID, tytuł, prowadzący, wymagania |
| Venue Operations | Ewidencja sal | ID, nazwa, pojemność, wyposażenie |
| Scheduling | Przydział sal i czasu, konflikty, publikacja | Opublikowany harmonogram |
| Attendee Experience | Prezentacja programu uczestnikom | Odczytuje opublikowany plan |

W aplikacji demonstracyjnej sąsiednie konteksty mogą być symulowane danymi inicjalnymi lub adapterami bazodanowymi. Ich modele nie stają się częścią agregatu Scheduling.

### Model docelowy

- "DaySchedule" — Aggregate Root harmonogramu jednego dnia;
- "AgendaEntry" — wpis przypisujący punkt do sali i czasu;
- "TimeSlot" — Value Object reprezentujący półotwarty przedział [start, end);
- "ProgramEventId", "RoomId", "SpeakerId", "ConventionId" — stabilne ID;
- "RoomRequirements" i "RoomCapabilities" — wymagania punktu i możliwości sali;
- "RoomSuitabilityPolicy" — polityka dopasowania sali;
- "SchedulePublished" — zdarzenie domenowe publikacji planu.

### Reguły proponowane do zatwierdzenia

Nie przedstawiamy ich jako faktów odkrytych przez Copilota. Są propozycją właściciela produktu, którą trzeba jawnie zatwierdzić lub zmienić.

| ID | Reguła |
|---|---|
| SCH-01 | Planować można wyłącznie punkt zatwierdzony w Program Management. |
| SCH-02 | Punkt programu może mieć tylko jeden wpis w harmonogramie. |
| SCH-03 | Przedział ma poprawne granice i trwa co najmniej 15 minut. |
| SCH-04 | Przedziały są półotwarte; 10:00–11:00 i 11:00–12:00 nie kolidują. |
| SCH-05 | Wpis mieści się w dniu należącym do DaySchedule. |
| SCH-06 | W tej samej sali nie mogą jednocześnie odbywać się dwa punkty. |
| SCH-07 | Prowadzący nie może jednocześnie prowadzić dwóch punktów, także w różnych salach. |
| SCH-08 | Sala spełnia wymagania pojemności, projektora i sceny. |
| SCH-09 | Konflikt jest odrzucany już przy dodawaniu wpisu do szkicu. |
| SCH-10 | Tylko niepusty szkic można opublikować; opublikowany plan jest niezmienny. |
| SCH-11 | Wpis można usunąć tylko ze szkicu. |
| SCH-12 | Rewizja opublikowanego planu nie należy do pierwszej wersji. |

## Stos technologiczny

- Java 21 i Maven;
- Spring Boot, Spring MVC i Thymeleaf;
- Bean Validation;
- Spring Data JPA i H2;
- JUnit 5, AssertJ i MockMvc;
- HTML oraz CSS bez ciężkiego frameworka frontendowego.

UI ma mieć widok osi czasu lub siatki sal, kolorowe karty wydarzeń, wybór dnia, wyraźny status planu, responsywny układ, dostępne formularze i czytelne komunikaty błędów. Ciekawy wygląd nie może zastępować dostępności ani reguł domenowych.

## Zasady prowadzenia rozmowy

1. Rozmowa zaczyna się w pustym katalogu.
2. Przed każdą edycją Copilot pokazuje plan i czeka na zgodę.
3. Najpierw powstają dokumenty domenowe i SDD, później kod.
4. Każdy etap ma ograniczony zakres i osobny punkt kontroli.
5. Po każdym przyroście Copilot uruchamia testy i podaje rzeczywisty wynik.
6. Copilot nie zmienia zatwierdzonych reguł. Sprzeczność zatrzymuje pracę.
7. Prowadzący może odrzucać propozycje, pokazując kontrolę człowieka.
8. Nie wykonujemy demonstracji jednym promptem „zbuduj całą aplikację”.

## Tryby Copilot Chat używane podczas demonstracji

W trakcie prezentacji należy świadomie przełączać tryb rozmowy. Sam wybór trybu jest częścią demonstracji SDD: zakres uprawnień Copilota rośnie dopiero wtedy, gdy wymagania i plan zostały zatwierdzone.

| Tryb | Kiedy go używamy | Oczekiwane zachowanie |
|---|---|---|
| **Ask** | Odkrywanie domeny, wyjaśnianie pojęć, zadawanie pytań, analiza dokumentów i review | Copilot odpowiada i analizuje, ale nie powinien zmieniać plików. |
| **Plan** | Projektowanie dokumentów, architektury, testów, UI i kolejnego przyrostu | Copilot przedstawia kolejność działań, pliki, zależności, ryzyka i testy, lecz nie rozpoczyna implementacji. |
| **Agent** | Wykonanie zaakceptowanego planu, edycja plików, uruchomienie testów i przedstawienie diffu | Copilot działa tylko w zatwierdzonym zakresie i zatrzymuje się, gdy potrzebna jest nowa decyzja. |

### Reguła przełączania trybów

Każdy większy etap powinien przebiegać według schematu:

1. **Ask** — ustalamy, co jest wymaganiem i czego jeszcze nie wiemy.
2. **Plan** — Copilot proponuje sposób realizacji i testy.
3. Człowiek sprawdza oraz zatwierdza plan.
4. **Agent** — Copilot wykonuje wyłącznie zaakceptowany przyrost.
5. **Ask** — wykonujemy review rezultatu i porównujemy go ze specyfikacją.

Tryb **Agent** nie oznacza zgody na samodzielne rozszerzanie zakresu. Jeżeli podczas implementacji ujawni się brakująca decyzja, wracamy do **Ask**, aktualizujemy specyfikację w **Plan**, zatwierdzamy zmianę i dopiero wtedy ponownie uruchamiamy **Agent**.

Podczas prezentacji warto przed każdym promptem powiedzieć na głos, dlaczego wybieramy dany tryb, np.:

> „Teraz używam Ask, ponieważ chcę przeanalizować reguły, ale nie zezwalam jeszcze na edycję plików”.

---

# Scenariusz rozmowy i gotowe prompty

## 0. Ustalenie kontraktu pracy

Cel: Copilot ma najpierw działać jako analityk, a później jako wykonawca zatwierdzonej specyfikacji.

**Tryb: Ask**

~~~text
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
~~~

Po poprawnej odpowiedzi:

~~~text
Akceptuję sposób pracy. Przejdźmy do odkrywania domeny.
~~~

## 1. Odkrycie subdomeny i reguł

**Tryb: Ask**

~~~text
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
~~~

Przykładowa odpowiedź na pytania Copilota:

~~~text
Przyjmij następujące decyzje:
- konflikt dotyczy wszystkich prowadzących porównywanych po SpeakerId;
- stykające się wydarzenia nie kolidują;
- punkt może wystąpić tylko raz w harmonogramie konwentu;
- strefy czasowe, przerwy techniczne i wydarzenia nocne są poza zakresem;
- po publikacji nie wykonujemy edycji w pierwszej wersji.

Zaktualizuj tabelę decyzji bez tworzenia plików.
~~~

Brama decyzyjna:

~~~text
Zatwierdzam reguły SCH-01–SCH-12 jako kontrakt domenowy pierwszej wersji.
~~~

Sprawdzamy, czy Copilot nie dodał rejestracji uczestników, solvera, przerw, autoryzacji lub edycji po publikacji.

## 2. Zapis dokumentacji domenowej

**Tryb: Agent**

Pierwszy prompt uruchamiamy w trybie **Plan**. Po zaakceptowaniu planu przełączamy Copilota na **Agent** i wydajemy polecenie utworzenia dokumentów.

~~~text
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
~~~

Po pokazaniu planu:

~~~text
Akceptuję plan. Utwórz dokumenty i sprawdź ich wzajemną spójność.
Nie twórz jeszcze specyfikacji technicznej ani kodu.
~~~

Punkt kontroli: Scheduling używa danych o wydarzeniach i salach, ale nie jest ich właścicielem.

## 3. Analiza i zapis specyfikacji SDD

**Tryby: Ask → Plan → Agent**

Najpierw analiza bez edycji:

~~~text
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
~~~

Po omówieniu analizy:

~~~text
Akceptuję analizę. Utwórz wyłącznie:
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
~~~

## 4. Review i zatwierdzenie SDD

**Tryb: Ask** do review. Jeżeli potrzebne są korekty: **Plan → Agent → Ask**.

~~~text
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
~~~

Jeśli są uwagi:

~~~text
Przygotuj minimalny plan korekt tylko dla problemów z review. Nie zmieniaj
reguł biznesowych. Po mojej akceptacji popraw dokumenty i powtórz kontrolę.
~~~

Brama przed kodem:

~~~text
Zatwierdzam docs/specs/scheduling/ jako obowiązującą specyfikację.
Każde odstępstwo lub nowa decyzja wymaga zatrzymania pracy i aktualizacji
specyfikacji przed zmianą kodu.
~~~

## 5. Szkielet projektu i test architektury

**Tryb: Agent**

~~~text
Zrealizuj pierwszy przyrost z
docs/specs/scheduling/05-implementation-plan.md.

Przestrzegaj całej SDD. Nie zmieniaj jej ani zakresu. Przy sprzeczności
zatrzymaj pracę. Uruchom testy i pokaż wynik oraz diff.
~~~

Nie akceptujemy encji JPA w domenie ani adnotacji Springa na agregacie.

## 6. Value Objects i polityka sali

**Tryb: Agent**; po wykonaniu **Ask** do review.

~~~text
Zrealizuj przyrost modelu domenowego z
docs/specs/scheduling/05-implementation-plan.md dla SCH-03–SCH-05 i SCH-08.

Nie zmieniaj SDD ani zakresu. Przy sprzeczności zatrzymaj pracę.
Uruchom testy i pokaż mapowanie SCH-* na wynik.
~~~

## 7. Agregat DaySchedule

**Tryb: Agent**; po wykonaniu **Ask** do review.

~~~text
Zrealizuj przyrost agregatu dnia z
docs/specs/scheduling/05-implementation-plan.md dla SCH-02, SCH-06, SCH-07
i SCH-09–SCH-12.

Nie zmieniaj SDD ani zakresu. Przy sprzeczności zatrzymaj pracę.
Uruchom testy i pokaż mapowanie SCH-* na wynik.
~~~

## 8. Przypadki użycia i porty

**Tryb: Agent**; po wykonaniu **Ask** do review.

~~~text
Zrealizuj przyrost przypadków użycia
i portów z docs/specs/scheduling/05-implementation-plan.md.

Przestrzegaj całej SDD. Nie zmieniaj jej ani zakresu. Przy sprzeczności
zatrzymaj pracę. Uruchom testy i pokaż wynik oraz diff.
~~~

## 9. Adapter JPA i dane demonstracyjne

**Tryb: Agent**; po wykonaniu **Ask** do review.

~~~text
Zrealizuj przyrost adapterów wyjściowych
z docs/specs/scheduling/05-implementation-plan.md.

Przestrzegaj kontraktów portów i całej SDD. Nie przenoś reguł do adapterów.
Przy sprzeczności zatrzymaj pracę. Uruchom testy i pokaż wynik.
~~~

## 10. Projekt i implementacja Spring MVC UI

**Tryb: Agent**; po wykonaniu **Ask** do review.

~~~text
Zrealizuj zatwierdzony przyrost UI z
docs/specs/scheduling/05-implementation-plan.md.

Przestrzegaj całej SDD. Nie umieszczaj reguł biznesowych w adapterze webowym.
Uruchom testy i pokaż wynik oraz diff.
~~~

### Scenariusz demonstracji działającego UI

1. Pokaż pusty szkic dnia.
2. Dodaj poprawny punkt.
3. Wywołaj konflikt sali.
4. Wywołaj konflikt prowadzącego w innej sali.
5. Wybierz salę bez wymaganego wyposażenia.
6. Dodaj dwa wydarzenia stykające się godzinami.
7. Opublikuj plan.
8. Pokaż blokadę dalszej edycji.
9. Zwęź okno i pokaż responsywny układ.

## 11. Weryfikacja end-to-end

**Tryb: Agent**; po wykonaniu **Ask** do review.

~~~text
Zrealizuj przyrost weryfikacyjny z
docs/specs/scheduling/05-implementation-plan.md.

Nie duplikuj zbędnych testów. Uruchom pełny zestaw i pokaż macierz:
kryterium akceptacji -> test -> wynik.
~~~

## 12. Końcowy audyt zgodności

**Tryb: Ask**. Ewentualna naprawa jest osobnym cyklem **Plan → Agent → Ask**.

~~~text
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
~~~

Kontrolowany prompt naprawczy:

~~~text
Dla problemu [ID/opis] przygotuj minimalną propozycję zmiany specyfikacji
lub implementacji. Wyjaśnij, czy kod jest niezgodny ze specyfikacją, czy luka
jest w specyfikacji. Nie edytuj plików przed moją decyzją.
~~~

## 13. Podsumowanie rozmowy

**Tryb: Ask**

~~~text
Przygotuj krótkie podsumowanie bez zmiany plików:
- decyzje biznesowe podjęte przez człowieka;
- artefakty SDD powstałe przed kodem;
- przyrosty wynikające ze specyfikacji;
- sposób ochrony domeny przez porty i adaptery;
- testy dowodzące SCH-01–SCH-12;
- elementy poza zakresem;
- punkty, w których Copilot czekał na akceptację.

Nie opisuj testów jako zaliczonych bez wyniku ich uruchomienia.
~~~

---

# Ściąga dla prowadzącego

| Krok | Tryb | Rola Copilota | Wynik | Kod? |
|---|---|---|---|---|
| 0 | Ask | Ustalenie kontraktu | Proces SDD | Nie |
| 1 | Ask | Analityk domenowy | Decyzje SCH-* | Nie |
| 2 | Plan → Agent | Dokumentalista | Słownik, reguły, Context Map | Nie |
| 3 | Ask → Plan → Agent | Autor SDD | GWT, architektura, UI, plan | Nie |
| 4 | Ask | Reviewer | Raport kompletności | Nie |
| 5 | Agent | Architekt | Szkielet i test zależności | Tak |
| 6 | Agent → Ask | Programista domeny | VO i polityka sali | Tak |
| 7 | Agent → Ask | Programista domeny | DaySchedule | Tak |
| 8 | Agent → Ask | Programista aplikacji | Use cases i porty | Tak |
| 9 | Agent → Ask | Programista adapterów | JPA i dane | Tak |
| 10 | Agent → Ask | Programista UI | MVC, Thymeleaf, CSS | Tak |
| 11 | Agent → Ask | Tester | Testy przekrojowe | Tylko testy |
| 12 | Ask | Reviewer | Macierz zgodności | Nie |
| 13 | Ask | Sprawozdawca | Podsumowanie dowodów | Nie |

## Czerwone flagi

Zatrzymujemy Copilota, jeżeli:

- zaczyna implementację przed zatwierdzeniem SDD;
- wymyśla reguły bez pytania;
- umieszcza JPA lub Springa w modelu domenowym;
- sprawdza konflikty tylko w kontrolerze, bazie lub JavaScript;
- porównuje salę albo prowadzącego po nazwie zamiast ID;
- zapisuje konflikt i pokazuje jedynie ostrzeżenie;
- kontroler korzysta bezpośrednio z repozytorium JPA;
- dodaje solver, logowanie, REST lub rewizję bez zmiany zakresu;
- twierdzi, że testy przeszły, ale ich nie uruchomił;
- naprawia problem z review bez zgody;
- po cichu dopasowuje specyfikację do istniejącego kodu.

## Definition of Done demonstracji

- [ ] SCH-01–SCH-12 zostały jawnie zatwierdzone.
- [ ] Dokumentacja rozdziela odpowiedzialności Bounded Contexts.
- [ ] Każda reguła ma Given/When/Then i test.
- [ ] SDD przeszła review przed implementacją.
- [ ] DaySchedule chroni konflikty i cykl publikacji.
- [ ] Warstwa aplikacyjna komunikuje się przez porty.
- [ ] MVC/Thymeleaf i JPA są adapterami.
- [ ] UI jest czytelne, responsywne i pokazuje błędy domenowe.
- [ ] Testy jednostkowe, integracyjne i przekrojowe zostały uruchomione.
- [ ] Audyt mapuje każde SCH-* na implementację oraz test.
- [ ] Funkcje poza zakresem nie pojawiły się przypadkowo.

## Wniosek końcowy

W SDD Copilot nie jest źródłem wymagań. Pomaga zamienić decyzje biznesowe w sprawdzalną specyfikację, a potem realizuje zatwierdzony kontrakt małymi przyrostami. Jakość nie wynika z jednego długiego promptu, lecz z wersjonowanych artefaktów, jawnych decyzji, punktów kontrolnych i dowodów zgodności.






