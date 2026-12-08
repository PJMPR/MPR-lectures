# Prompty — Context Engineering

## Prompt 1A — polecenie ogólne

```text
Dodaj wykrywanie konfliktów wydarzeń w harmonogramie konwentu.
```

## Prompt 1B — polecenie precyzyjne

```text
W projekcie Convention Scheduling dodaj odrzucanie dwóch aktywnych wydarzeń,
które odbywają się w tej samej sali i których TimeSlot nakłada się w czasie.
Wydarzenia w różnych salach mogą odbywać się równolegle. Anulowane wydarzenie
nie blokuje sali. Przedziały stykające się końcem i początkiem są dozwolone.
Dodaj testy jednostkowe i uruchom mvn test.
```

## Prompt 1C — prompt jako kontrakt pracy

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

## Prompt 2A — mapa kodu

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

## Prompt 2B — luki domenowe

```text
Na podstawie wyłącznie poprzedniej analizy wskaż informacje potrzebne do
bezpiecznej implementacji konfliktów harmonogramu, których projekt nie rozstrzyga.
Nie wymyślaj odpowiedzi. Sformułuj krótkie pytania do eksperta domenowego.
Przy każdym pytaniu wyjaśnij, jak odpowiedź wpłynie na kod lub testy.
```

## Prompt 3A — dokumentacja domeny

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

## Prompt 3B — dokumentacja architektury

```text
Utwórz docs/architecture/ARCHITECTURE.md.

Opisz rzeczywistą strukturę projektu: model bez frameworków i infrastruktury,
odpowiedzialności Convention, Schedule, DaySchedule, ScheduledEvent i TimeSlot,
oraz kierunek wywołań podczas planowania wydarzenia. Rozróżnij obserwowalny fakt
od interpretacji DDD. Jeśli określasz DaySchedule jako agregat, zaznacz, że jest
to wniosek z własności kolekcji i egzekwowania reguł, wymagający zatwierdzenia.
Nie projektuj warstw, repozytoriów ani portów, których nie ma w kodzie.
```

## Prompt 4A — audyt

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

## Prompt 4B — decyzja eksperta domenowego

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
