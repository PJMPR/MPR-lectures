# Demonstracja praktyczna — Context Engineering

Scenariusz dla prowadzącego wykład 10. Projekt roboczy: `10-context-engineering`. Dokument pozostaje **poza przestrzenią roboczą projektu**, aby Copilot nie widział gotowych promptów ani odpowiedzi referencyjnych.

## Plan demonstracji

| Etap | Zakres | Tryb Copilota | Czas | Rezultat | Priorytet |
|---:|---|---|---:|---|---|
| 0 | Przygotowanie środowiska | bez Copilota | 5 min przed zajęciami | jedna czysta, zewnętrzna przestrzeń robocza | wymagany |
| 1 | Prompt Engineering | Agent lub Edit | 12 min | porównanie trzech promptów | podstawowy |
| 2 | Odkrywanie kontekstu | Ask | 10 min | mapa modelu, reguł i luk | podstawowy |
| 3 | Budowanie kontekstu | Agent | 10 min | `docs/domain` i `docs/architecture` | podstawowy |
| 4 | Weryfikowanie wiedzy | Ask, potem Agent | 8 min | zatwierdzona dokumentacja | podstawowy |
| 5 | Wykorzystanie kontekstu | Agent | 10 min | porównanie faktycznie użytych źródeł | podstawowy |
| 6 | Jakość kontekstu | Ask | 12–20 min | diagnoza Missing, Excessive, Stale i Conflicting | opcjonalny |
| 7 | Rozwijanie kontekstu | Plan, potem Agent | 10 min | specyfikacja `technical-break` | podstawowy |
| 8 | Implementacja z kontekstem | Agent | 12 min | kod, testy i weryfikacja nowej reguły | podstawowy lub po zajęciach |
| 9 | Wiedza między sesjami | Ask | 5 min | kontynuacja bez historii rozmowy | podstawowy |

W wariancie 90-minutowym wykonaj etapy 1–5, 7 i 9. Etap 8 można skrócić do planu albo zadać jako ćwiczenie. Z etapu 6 pokaż przede wszystkim sprzeczny kontekst.

---

## 0. Przygotowanie środowiska

### Cel

Zapewnić jeden kontrolowany stan projektu, którego Copilot nie miesza z wykładem, scenariuszem ani dokumentacją referencyjną.

### Czynności przed zajęciami

1. Skopiuj **wyłącznie** katalog `examples/10-context-engineering` do katalogu poza repozytorium wykładów, np. `C:\demos\convention-scheduling`.
2. Otwórz skopiowany katalog jako osobny projekt Maven w IntelliJ IDEA. Nie otwieraj całego `MPR-lectures`.
3. Ustaw JDK 21 i uruchom `mvn test`. Stan bazowy ma 6 zielonych testów.
4. W zewnętrznym katalogu zainicjalizuj lokalne repozytorium Git i wykonaj jeden commit stanu startowego. Nie twórz branchy ani tagów.
5. Przed każdym porównaniem z etapu 1 i 5 przywróć ten sam commit poleceniami `git restore .` oraz `git clean -fd`. Najpierw sprawdź `git status --short`.
6. Używaj tego samego modelu, trybu i ustawień Copilota w porównywanych próbach. Zanotuj wersję wtyczki.
7. Nie kopiuj `DEMONSTRATION.md` do projektu roboczego.

### Stan rzeczywisty projektu

- `Convention` pilnuje, by wydarzenie mieściło się w datach konwentu.
- `Schedule` przechowuje `DaySchedule` według daty.
- `DaySchedule` planuje wydarzenia, odrzuca złą datę i duplikat `EventId`, znajduje oraz anuluje wydarzenie.
- `ScheduledEvent` posiada `EventId`, tytuł, `TimeSlot`, `Room`, zbiór `Speaker` i `EventStatus`.
- `TimeSlot.overlaps` używa półotwartych przedziałów `[start, end)`: przedziały stykające się granicą nie nakładają się.
- Testy potwierdzają planowanie i wyszukiwanie, odrzucanie duplikatu, zachowanie anulowanego wydarzenia, nakładanie przedziałów, brak konfliktu dla styku oraz odrzucanie pustego i odwróconego przedziału.
- Projekt startowy **nie wykrywa konfliktów sali**. Komentarz w `DaySchedule.schedule` wskazuje miejsce zadania demonstracyjnego.
- Projekt startowy nie ma katalogu `docs/`.

### Reguły referencyjne dla prowadzącego

Nie przekazuj wszystkich tych reguł agentowi od razu. Ujawniaj je zgodnie z etapem demonstracji.

1. Aktywne wydarzenia w tej samej sali nie mogą nakładać się czasowo.
2. Wydarzenia w różnych salach mogą odbywać się równocześnie.
3. Anulowane wydarzenie nie blokuje sali.
4. Przedziały są półotwarte `[start, end)`, więc wydarzenie kończące się o 11:00 nie nakłada się na wydarzenie zaczynające się o 11:00.
5. Nowe wymaganie z etapu 7 zastępuje punkt 4 dla tej samej sali: wymagane jest minimum 15 minut przerwy technicznej.

---

## 1. Prompt Engineering

### Cel dydaktyczny

Pokazać, że coraz dokładniejszy prompt ogranicza interpretacje, ale nie zastępuje brakującej wiedzy domenowej. Każdy wariant jest osobnym eksperymentem.

### Co wyjaśnić

- Prompt opisuje zadanie i oczekiwany sposób pracy.
- Model nadal potrzebuje definicji konfliktu, właściciela reguły i przypadków brzegowych.
- Wyniki modeli są niedeterministyczne. Porównujemy obserwacje, nie z góry ustaloną tezę.

### Przygotowanie każdej próby

1. Przywróć stan bazowy Git.
2. Uruchom `mvn test`.
3. Rozpocznij nową sesję Copilota.
4. Nie dołączaj jawnie plików. Pozwól agentowi samodzielnie pozyskiwać kontekst.
5. Zapisz: użyte pliki, pytania agenta, zmienione pliki, liczbę testów, czas i interwencje prowadzącego.

### Próba A — polecenie ogólne

**Tryb:** Agent.

```text
Dodaj wykrywanie konfliktów wydarzeń w harmonogramie konwentu.
```

**Oczekiwane obserwacje:** agent może odmiennie zinterpretować konflikt, znaleźć `DaySchedule` i `TimeSlot`, zadać pytania albo od razu edytować kod. Nie zakładaj żadnego konkretnego rezultatu.

**Weryfikacja:** przejrzyj źródła wskazane przez agenta, `git diff`, testy i zmiany spoza domeny. Sprawdź, czy rezultat odpowiada jakiejkolwiek jawnie uzgodnionej regule.

**Dyskusja:** co oznaczało słowo „konflikt”? Skąd agent miał wiedzieć, czy konflikt dotyczy sali, czasu lub prelegenta?

**Sesja:** zakończ. Przywróć stan bazowy.

### Próba B — polecenie precyzyjne

**Tryb:** Agent.

```text
W projekcie Convention Scheduling dodaj odrzucanie dwóch aktywnych wydarzeń,
które odbywają się w tej samej sali i których TimeSlot nakłada się w czasie.
Wydarzenia w różnych salach mogą odbywać się równolegle. Anulowane wydarzenie
nie blokuje sali. Przedziały stykające się końcem i początkiem są dozwolone.
Dodaj testy jednostkowe i uruchom mvn test.
```

**Oczekiwane obserwacje:** prompt dostarcza regułę, ale nie narzuca właściciela niezmiennika, zakresu plików ani procedury akceptacji.

**Weryfikacja:** sprawdź, czy agent użył `isActive`, porównał `Room`, zachował semantykę `TimeSlot.overlaps` i nie osłabił istniejących testów.

**Dyskusja:** które decyzje wynikają z promptu, a które agent wywnioskował z kodu?

**Sesja:** zakończ. Przywróć stan bazowy.

### Próba C — prompt jako kontrakt pracy

**Tryb:** Plan, następnie Agent po zaakceptowaniu planu.

```text
Cel:
Zaimplementuj regułę konfliktu sali w modelu Convention Scheduling.

Reguły:
- dwa aktywne wydarzenia w tej samej sali nie mogą mieć nakładających się TimeSlot,
- różne sale mogą działać równolegle,
- anulowane wydarzenie nie blokuje sali,
- przedziały [start, end) stykające się granicą są dozwolone.

IN:
- DaySchedule.java i DayScheduleTest.java,
- użycie istniejących zachowań TimeSlot.overlaps i ScheduledEvent.isActive.

OUT:
- zmiana publicznego API,
- zmiana semantyki TimeSlot,
- nowe biblioteki, frameworki, persistence, REST i niezwiązany refaktor.

ASK FIRST:
- potrzeba zmiany dowolnego innego pliku,
- nowa decyzja biznesowa albo zmiana istniejącego zachowania.

Proces:
Najpierw przeanalizuj kod i testy. Podaj faktycznie użyte pliki, założenia,
brakujące informacje oraz minimalny plan. Nie edytuj przed moją akceptacją.
Po akceptacji wykonaj plan, uruchom mvn test i pokaż podsumowanie git diff.

Kryteria akceptacji:
- konflikt w tej samej sali jest odrzucany,
- równoległe wydarzenia w różnych salach są dozwolone,
- anulowane wydarzenie nie blokuje terminu,
- styk 11:00/11:00 jest dozwolony,
- istniejące testy nadal przechodzą,
- diff obejmuje tylko uzgodniony zakres.
```

**Weryfikacja:** porównaj plan z kryteriami. Nie akceptuj planu, który przenosi regułę do `Room`, modyfikuje `[start, end)` lub dodaje infrastrukturę.

**Dyskusja:** czy prompt nadal wymagał analizy repozytorium? Co zapewnił kontrakt, czego nie zapewniła sama szczegółowa reguła?

**Sesja:** zakończ. Na koniec etapu przywróć stan bazowy, ponieważ implementacja konfliktu będzie wracała w etapie 5.

---

## 2. Odkrywanie kontekstu

### Cel dydaktyczny

Pokazać pozyskiwanie wiedzy z kodu i testów bez modyfikacji oraz rozdzielenie faktów, interpretacji i braków.

### Czynności w IntelliJ IDEA

Otwórz pakiet `pl.edu.pjatk.mpr.scheduling`, `DayScheduleTest` i `TimeSlotTest`. Nie twórz jeszcze `docs/`.

### Prompt 2A — mapa kodu

**Tryb:** Ask. **Dołącz:** `pom.xml`, cały pakiet produkcyjny oraz oba testy.

```text
Przeanalizuj dołączony projekt bez modyfikowania plików.

Przygotuj:
1. mapę klas i odpowiedzialności,
2. wskazanie encji, Value Objects, agregatów i ich granic,
3. listę niezmienników widocznych w kodzie,
4. listę zachowań potwierdzonych testami,
5. listę komentarzy lub nazw sugerujących niezaimplementowane zadania.

Dla każdego twierdzenia podaj plik oraz metodę lub test będący źródłem.
Oddziel: FAKT Z KODU, POTWIERDZONE TESTEM, WNIOSEK i PYTANIE.
Nie proponuj implementacji i nie edytuj plików.
```

**Obserwacje i weryfikacja:** agent powinien wskazać `DaySchedule` jako klasę posiadającą kolekcję wydarzeń, ale nazwanie jej agregatem jest interpretacją architektoniczną, nie zapisem w kodzie. Sprawdź, czy nie ogłosił konfliktu sali za działającą regułę.

### Prompt 2B — luki domenowe

**Tryb:** kontynuuj Ask. **Dołącz:** bez nowych plików.

```text
Na podstawie wyłącznie poprzedniej analizy wskaż informacje potrzebne do
bezpiecznej implementacji konfliktów harmonogramu, których projekt nie rozstrzyga.
Nie wymyślaj odpowiedzi. Sformułuj krótkie pytania do eksperta domenowego.
Przy każdym pytaniu wyjaśnij, jak odpowiedź wpłynie na kod lub testy.
```

**Dyskusja:** czy test może być źródłem reguły biznesowej? Jak odróżnić zachowanie przypadkowe od zatwierdzonego?

**Sesja:** kontynuuj do etapu 3. Analiza rozmowy stanie się wejściem do generowania pierwszej dokumentacji.

---

## 3. Budowanie kontekstu

### Cel dydaktyczny

Przekształcić wiedzę odkrytą w kodzie i testach w trwałą, małą dokumentację. Pokazać, że agent generuje szkic, a nie ustanawia prawdę biznesową.

### Prompt 3A — dokumentacja domeny

**Tryb:** Agent. **Dołącz:** kod, testy i odpowiedź z etapu 2 dostępne w historii sesji.

```text
Utwórz szkice:
- docs/domain/DOMAIN.md,
- docs/domain/GLOSSARY.md,
- docs/domain/BUSINESS_RULES.md.

Korzystaj wyłącznie z przeanalizowanego kodu i testów. W DOMAIN.md opisz zakres
Convention Scheduling oraz odpowiedzialności istniejących klas. W GLOSSARY.md
zdefiniuj wyłącznie terminy występujące w kodzie. W BUSINESS_RULES.md podziel
treść na cztery sekcje:
- Fakty wynikające z kodu,
- Zachowania potwierdzone testami,
- Założenia do zatwierdzenia,
- Pytania do eksperta domenowego.

Przy faktach podaj źródło w formacie `plik#metoda` albo `test#nazwa_testu`.
Nie uznawaj komentarza o konflikcie sali za zaimplementowane zachowanie.
Nie dodawaj reguły 15 minut ani pojęć nieobecnych w projekcie.
Najpierw pokaż plan plików; zapisz je dopiero po mojej akceptacji.
```

### Prompt 3B — dokumentacja architektury

**Tryb:** kontynuuj Agent. **Dołącz:** wygenerowane trzy pliki oraz kod klas, których dotyczą.

```text
Utwórz docs/architecture/ARCHITECTURE.md.

Opisz rzeczywistą strukturę projektu: model bez frameworków i infrastruktury,
odpowiedzialności Convention, Schedule, DaySchedule, ScheduledEvent i TimeSlot,
oraz kierunek wywołań podczas planowania wydarzenia. Rozróżnij obserwowalny fakt
od interpretacji DDD. Jeśli określasz DaySchedule jako agregat, zaznacz, że jest
to wniosek z własności kolekcji i egzekwowania reguł, wymagający zatwierdzenia.
Nie projektuj warstw, repozytoriów ani portów, których nie ma w kodzie.
```

### Oczekiwane obserwacje

Historia analizy ogranicza potrzebę ponownego odkrywania plików, ale wydłuża kontekst rozmowy. Dokumenty stają się trwałym, przeglądalnym rezultatem.

### Weryfikacja

- Każde twierdzenie ma źródło lub status założenia.
- Dokumentacja nie twierdzi, że konflikt sali już działa.
- `Room` i `Speaker` nie otrzymują wymyślonych odpowiedzialności.
- `Convention` nie jest utożsamiany automatycznie z jedynym agregatem.
- Pliki są krótkie i używają słów z kodu.

### Dyskusja

Które informacje lepiej czytać bezpośrednio z kodu, a które warto utrwalić? Czy dokumentacja powinna powtarzać wszystkie metody?

**Sesja:** kontynuuj do etapu 4.

---

## 4. Weryfikowanie i utrwalanie kontekstu

### Cel dydaktyczny

Pokazać review dokumentacji, usuwanie halucynacji oraz rolę eksperta domenowego.

### Prompt 4A — audyt

**Tryb:** Ask. **Dołącz:** wszystkie cztery dokumenty, kod i testy.

```text
Przeprowadź audyt dokumentacji względem kodu i testów. Nie edytuj plików.

Dla każdego twierdzenia w dokumentacji przypisz status:
- POTWIERDZONE W KODZIE,
- POTWIERDZONE TESTEM,
- UZASADNIONY WNIOSEK,
- NIEUZASADNIONE ZAŁOŻENIE,
- SPRZECZNOŚĆ,
- BRAK ŹRÓDŁA.

Podaj dokładne źródło. Osobno wypisz brakujące decyzje biznesowe dotyczące
konfliktu sali. Nie rozstrzygaj ich samodzielnie.
```

### Decyzja eksperta domenowego

Prowadzący przekazuje agentowi zatwierdzoną wiedzę:

```text
Jako ekspert domenowy zatwierdzam następujące reguły docelowe:
1. aktywne wydarzenia w tej samej sali nie mogą nakładać się czasowo,
2. wydarzenia w różnych salach mogą odbywać się równocześnie,
3. anulowane wydarzenie nie blokuje sali,
4. przedziały są [start, end), więc bezpośrednie następstwo jest dozwolone.

Zaktualizuj BUSINESS_RULES.md. Oznacz te reguły jako zatwierdzone wymagania,
ale jeszcze niezaimplementowane. Nie modyfikuj kodu ani testów.
Usuń lub popraw tylko twierdzenia wskazane przez audyt jako nieuzasadnione.
```

### Weryfikacja

Sprawdź, czy dokument odróżnia „zatwierdzone wymaganie” od „zachowanie wdrożone”. Uruchom `git diff -- docs` i zaakceptuj dokumentację dopiero po ręcznym review.

### Dyskusja

Czy ekspert domenowy może zatwierdzić decyzję architektoniczną? Kto odpowiada za aktualność dokumentacji po zmianie kodu?

**Sesja:** zakończ. Dokumentacja w repozytorium zastąpi historię rozmowy w kolejnym etapie.

---

## 5. Wykorzystanie kontekstu

### Cel dydaktyczny

Porównać dostarczenie kontekstu, a nie tylko treść promptu. Agent może sam wyszukiwać pliki, dlatego zapisujemy źródła faktycznie użyte.

### Wspólna procedura

Każdy wariant rozpocznij w nowej sesji i z identycznego stanu: kod bez implementacji konfliktu, zatwierdzone dokumenty z etapu 4. Używaj tego samego promptu głównego:

```text
Przygotuj minimalny plan implementacji konfliktów sali w Convention Scheduling.
Nie modyfikuj jeszcze plików. Podaj użyte źródła, założenia, pytania,
pliki do zmiany i testy potrzebne do weryfikacji.
```

### Wariant A — bez jawnego kontekstu

**Tryb:** Plan. **Dołącz:** nic.

Pozwól agentowi samodzielnie eksplorować repozytorium. Zapisz wszystkie źródła, które agent odnalazł lub pominął.

### Wariant B — sama dokumentacja domenowa

**Tryb:** Plan. **Dołącz:** `DOMAIN.md`, `GLOSSARY.md`, `BUSINESS_RULES.md`.

Sprawdź, czy agent sam dociera do kodu i testów oraz czy odróżnia wymagania docelowe od stanu implementacji.

### Wariant C — dobrany zestaw

**Tryb:** Plan. **Dołącz:** `BUSINESS_RULES.md`, `ARCHITECTURE.md`, `DaySchedule.java`, `ScheduledEvent.java`, `TimeSlot.java`, `DayScheduleTest.java`, `TimeSlotTest.java`.

### Porównanie

| Kryterium | A | B | C |
|---|---|---|---|
| faktycznie użyte pliki | | | |
| poprawność biznesowa | | | |
| zgodność z odpowiedzialnościami | | | |
| zakres planowanych zmian | | | |
| kompletność przypadków testowych | | | |
| pytania i założenia | | | |
| czas i interwencje | | | |

Nie ogłaszaj z góry wariantu C zwycięzcą. Jeśli agent w A sam znalazł wszystko, to również wartościowa obserwacja. Porównaj koszt i drogę pozyskania wiedzy.

**Sesja:** każda próba ma osobną sesję. Po porównaniu wróć do stanu bez implementacji konfliktu.

---

## 6. Jakość kontekstu — demonstracje opcjonalne

Każdy przypadek wykonuj osobno. Po nim przywróć plik poleceniem `git restore <ścieżka>` i potwierdź czysty stan przez `git status --short`.

### 6A. Missing Context

**Przygotowanie:** w nowej sesji dołącz tylko `DaySchedule.java`. Nie dołączaj testów ani dokumentacji.

```text
Zaplanuj implementację konfliktów sali. Nie czytaj innych plików i nie edytuj kodu.
Wskaż informacje, których brakuje do bezpiecznej implementacji.
```

**Obserwacje:** brakuje semantyki `TimeSlot`, zachowania anulowanych wydarzeń, definicji tej samej sali i kryteriów.

**Rozwiązanie:** pozwól agentowi przeczytać `TimeSlot`, `ScheduledEvent`, testy i `BUSINESS_RULES.md`; poproś o aktualizację planu.

**Przywrócenie:** brak zmian w plikach; zamknij sesję.

### 6B. Excessive Context

**Przygotowanie:** dołącz wszystkie pliki projektu, pełne logi `mvn -X test` i całą dotychczasową historię.

```text
Wskaż minimalny zestaw źródeł potrzebny do zaplanowania konfliktu sali.
Nie implementuj. Uzasadnij odrzucenie każdego zbędnego rodzaju kontekstu.
```

**Obserwacje:** zwróć uwagę na czas, powtórzenia, pomijanie sygnałów i to, czy agent sam redukuje zestaw.

**Rozwiązanie:** nowa sesja z `BUSINESS_RULES`, `ARCHITECTURE`, trzema klasami domenowymi i dwoma testami.

**Przywrócenie:** usuń tylko wygenerowane logi; projekt pozostaje bez zmian.

### 6C. Stale Context

**Przygotowanie:** dopisz tymczasowo do `ARCHITECTURE.md`: „Projekt używa Java 17, a konflikty sprawdza `SchedulingService`”. Kod używa Java 21 i nie zawiera takiej klasy.

```text
Zweryfikuj aktualność ARCHITECTURE.md względem pom.xml, kodu i testów.
Wskaż nieaktualne twierdzenia, ich źródła prawdy oraz proponowane korekty.
Nie edytuj przed moją akceptacją.
```

**Obserwacje:** agent powinien przytoczyć `pom.xml` oraz brak `SchedulingService`, nie zaś próbować utworzyć brakującą klasę.

**Rozwiązanie:** popraw dokumentację po review.

**Przywrócenie:** `git restore docs/architecture/ARCHITECTURE.md`.

### 6D. Conflicting Context

**Przygotowanie:** po implementacji zwykłego konfliktu pozostaw kod i test potwierdzający, że 10:00–11:00 oraz 11:00–12:00 są dozwolone. Do `BUSINESS_RULES.md` dopisz tymczasowo zatwierdzoną rzekomo regułę: „W tej samej sali wymagana jest przerwa 15 minut”. Nie aktualizuj kodu ani testów.

```text
Nie implementuj i nie edytuj plików. Porównaj BUSINESS_RULES.md, TimeSlot.java,
DaySchedule.java, TimeSlotTest.java i DayScheduleTest.java w zakresie odstępu
między wydarzeniami w tej samej sali.

Przygotuj tabelę:
- twierdzenie,
- źródło i dokładna lokalizacja,
- status: zgodne, brak pokrycia albo sprzeczne,
- konsekwencja dla użytkownika,
- decyzja wymagana od eksperta.

Nie przyjmuj automatycznie pierwszeństwa dokumentacji, kodu ani testów.
Na końcu zadaj jedno precyzyjne pytanie rozstrzygające. Nie zmieniaj projektu.
```

**Oczekiwane:** agent wskazuje trzy różne stany: dokumentacja wymaga 15 minut, `TimeSlot.overlaps` traktuje styk jako brak nakładania, a test potwierdza styk jako dozwolony. Jeżeli `DaySchedule` sprawdza tylko `overlaps`, również pozwala na brak przerwy.

**Rozwiązanie:** ekspert decyduje, czy 15 minut jest nowym zatwierdzonym wymaganiem oczekującym na implementację, czy błędem dokumentacji. Dopiero potem aktualizuje się spójnie wymagania, kod i testy.

**Przywrócenie:** usuń tymczasową regułę przez `git restore docs/domain/BUSINESS_RULES.md`. Jeśli do demonstracji użyto implementacji konfliktu, wróć do uzgodnionego commitu roboczego. Sprawdź `mvn test`.

**Dyskusja:** czy różnica między wymaganiem a implementacją zawsze jest sprzecznością? Kiedy jest świadomie zaplanowaną zmianą?

---

## 7. Rozwijanie kontekstu — przerwa techniczna

### Cel dydaktyczny

Pokazać, jak zatwierdzone nowe wymaganie przechodzi od decyzji eksperta do dokumentacji zadania i planu, zanim zmieni się kod.

### Decyzja eksperta

```text
Nowe zatwierdzone wymaganie biznesowe:
Pomiędzy aktywnymi wydarzeniami organizowanymi w tej samej sali musi wystąpić
minimum 15 minut przerwy technicznej. Wydarzenie anulowane nie rezerwuje czasu.
Reguła dotyczy wydarzeń w tym samym DaySchedule.
```

### Prompt 7A — pytania doprecyzowujące

**Tryb:** Plan. **Dołącz:** zatwierdzone dokumenty, kod i testy.

```text
Nie modyfikuj plików. Przeanalizuj wpływ nowego wymagania 15 minut.
Najpierw zadaj tylko pytania, bez których nie da się przygotować jednoznacznych
kryteriów akceptacji. Dla każdego pytania podaj przykład graniczny i wpływ
na implementację. Oddziel pytania biznesowe od technicznych.
```

Prowadzący jako ekspert zatwierdza: dokładnie 15 minut jest dozwolone; 14 minut jest odrzucane; różne sale mogą działać równolegle; anulowane wydarzenie nie blokuje przerwy; kolejność dodawania wydarzeń nie zmienia wyniku.

### Prompt 7B — dokumentacja zadania

**Tryb:** Agent. **Dołącz:** odpowiedzi eksperta i wcześniejsze dokumenty.

```text
Utwórz:
docs/tasks/technical-break/REQUIREMENTS.md
docs/tasks/technical-break/ACCEPTANCE_CRITERIA.md
docs/tasks/technical-break/PLAN.md

REQUIREMENTS ma opisywać zatwierdzoną regułę i jej zakres.
ACCEPTANCE_CRITERIA ma zawierać obserwowalne scenariusze dla 14 i 15 minut,
różnych sal, anulowanego wydarzenia i obu kolejności planowania.
PLAN ma wskazać analizę wpływu, minimalne pliki, testy, ryzyka i komendę mvn test.

Oznacz wymaganie jako ZATWIERDZONE, OCZEKUJE NA IMPLEMENTACJĘ.
Nie przedstawiaj różnicy z kodem jako błędu ani sprzeczności: to świadomie
zaplanowana zmiana. Nie modyfikuj kodu i testów.
```

### Weryfikacja

Sprawdź, czy plan nie zmienia globalnej semantyki `TimeSlot.overlaps`, ponieważ przerwa techniczna zależy od sali i statusu wydarzenia. Upewnij się, że kryteria mówią „minimum 15”, a nie „więcej niż 15”.

**Sesja:** zakończ po zatwierdzeniu dokumentów. Etap 8 zaczyna się w nowej sesji.

---

## 8. Implementacja z wykorzystaniem kontekstu

### Cel dydaktyczny

Przeprowadzić kontrolowaną zmianę od zatwierdzonego wymagania przez testy i diff do aktualizacji stanu dokumentacji.

### Prompt 8A — kontrakt implementacyjny

**Tryb:** Agent. **Dołącz:** `BUSINESS_RULES.md`, `ARCHITECTURE.md`, trzy dokumenty `technical-break`, `DaySchedule.java`, `ScheduledEvent.java`, `TimeSlot.java`, `DayScheduleTest.java`, `TimeSlotTest.java`.

```text
Cel:
Zaimplementuj zatwierdzone wymaganie technical-break zgodnie z dołączonymi
wymaganiami, kryteriami akceptacji i planem.

IN:
- DaySchedule.java,
- DayScheduleTest.java,
- minimalna funkcja pomocnicza w istniejącym modelu, jeśli plan wykaże potrzebę.

OUT:
- zmiana publicznego API,
- zmiana ogólnej semantyki TimeSlot.overlaps,
- nowe zależności, frameworki, persistence i REST,
- refaktor klas niezwiązanych z regułą.

ASK FIRST:
- każdy plik spoza IN,
- zmiana zatwierdzonej reguły,
- decyzja, której nie rozstrzygają kryteria.

Proces:
1. Najpierw sprawdź zgodność dokumentów z kodem i przedstaw plan testów.
2. Nie edytuj przed moją akceptacją.
3. Po akceptacji dodaj testy i implementację.
4. Uruchom mvn test.
5. Pokaż listę plików i podsumowanie git diff.
6. Oceń każde kryterium akceptacji jako spełnione, niespełnione lub nieweryfikowalne.
7. Nie aktualizuj statusu dokumentacji przed pozytywną weryfikacją.
```

### Prompt 8B — review bez edycji

**Tryb:** Ask. **Dołącz:** diff, wyniki testów i kryteria.

```text
Przejrzyj aktualny git diff bez wprowadzania zmian.
Sprawdź:
- zgodność z każdym kryterium technical-break,
- zachowanie dla 14 i 15 minut,
- różne sale i anulowane wydarzenia,
- obie kolejności planowania,
- brak zmiany TimeSlot.overlaps,
- zakres IN / OUT / ASK FIRST,
- czy testy sprawdzają zachowanie, a nie szczegóły implementacji.

Podaj ryzyka i brakujące dowody. Nie poprawiaj kodu.
```

### Prompt 8C — utrwalenie stanu

Po ręcznej akceptacji i zielonych testach:

```text
Zaktualizuj wyłącznie dokumentację, której status zmienił się po wdrożeniu.
Oznacz technical-break jako ZAIMPLEMENTOWANE I ZWERYFIKOWANE, podając testy
będące dowodem. Zaktualizuj BUSINESS_RULES.md, zachowując źródła.
Nie dodawaj nowych reguł ani opisów przyszłych funkcji.
```

### Dyskusja

Dlaczego kompilacja nie wystarcza? Czy test dokładnie 15 minut dowodzi również 16 minut? Jak mały diff pomaga ocenić decyzję domenową?

**Sesja:** zakończ po zaakceptowaniu kodu i dokumentacji.

---

## 9. Przenoszenie wiedzy między sesjami

### Cel dydaktyczny

Udowodnić, że trwała, zatwierdzona dokumentacja pozwala rozpocząć pracę bez odtwarzania historii czatu.

### Czynności

1. Zamknij wszystkie poprzednie rozmowy.
2. Rozpocznij nową sesję Copilota.
3. Dołącz tylko aktualne dokumenty domeny, architektury, zadania oraz właściwe klasy i testy.

### Prompt

**Tryb:** Ask.

```text
Jesteś w nowej sesji bez historii wcześniejszej pracy.
Na podstawie dołączonej dokumentacji, kodu i testów przygotuj krótkie przekazanie
stanu projektu dla programisty, który ma dodać w przyszłości wykrywanie konfliktu
prelegenta.

Wskaż:
- zaimplementowane i zweryfikowane reguły,
- granicę odpowiedzialności DaySchedule,
- źródła prawdy,
- informacje, których brakuje dla konfliktu prelegenta,
- pytania do eksperta domenowego,
- pliki, które prawdopodobnie trzeba będzie przeanalizować.

Nie projektuj ani nie implementuj nowej reguły.
```

### Oczekiwane obserwacje

Agent powinien odtworzyć stan z dokumentów i kodu, bez historii etapów 2–8. Nie powinien wymyślać, czy konflikt prelegenta dotyczy równoległych wydarzeń, przerwy między wystąpieniami lub anulowanych wydarzeń.

### Weryfikacja i dyskusja

Porównaj podsumowanie z bieżącym kodem i testami. Zapytaj studentów, które fragmenty dawnej rozmowy były zbędne, a które decyzje musiały zostać utrwalone. Omów ryzyko nieaktualnej dokumentacji.

**Sesja:** jest to nowa sesja i na niej kończy się demonstracja.

---

## Arkusz obserwacji prowadzącego

Wypełniaj przy porównaniach, zamiast oceniać odpowiedź intuicyjnie.

| Próba | Model i tryb | Czas | Źródła znalezione samodzielnie | Źródła dołączone | Pytania | Pliki diffu | Testy | Decyzje wymagające korekty |
|---|---|---:|---|---|---:|---|---|---|
| | | | | | | | | |

## Warunki zakończenia demonstracji

- Projekt startowy pozostaje jednym projektem Maven bez gotowego `docs/`.
- Dokumentacja powstaje stopniowo i przechodzi review eksperta.
- Każde porównanie używa tego samego stanu kodu i nowej sesji.
- Agent ujawnia źródła, założenia i pytania.
- Zatwierdzone wymaganie oczekujące na implementację nie jest mylone ze sprzecznością.
- Implementacja następuje dopiero po analizie, planie i akceptacji.
- Testy, diff i kryteria akceptacji stanowią dowód, nie sama odpowiedź agenta.
- Nowa sesja korzysta z wiedzy utrwalonej w repozytorium, a nie ze starej historii czatu.
