# Context Engineering — Notatki dla wykładowcy

## Intro + Title Slide

**Co to jest:**
Strona tytułowa z tytułem „Context Engineering" i podtytułem definiującym cztery filary: PROMPT, CONTEXT, DDD, WERYFIKACJA.

**O czym mówić:**
- Witaj na wykładzie o Context Engineering — przejściu od prostego promptu do metodycznej pracy z Copiloterem
- Dzisiejsze 90 minut to droga od: „napisz mi to" → „wyjaśnij mi to" → „przygotuj plan" → „zrób to i sprawdź"
- Będziemy pracować z prawdziwym projektem Java (Convention Scheduling), abyśmy widzieli na żywo, jak prompty działają, gdzie się mylą i jak kontekst je ratuje
- Cztery słowa na slajdzie: prompt (co mówisz), context (co agent wie), DDD (jak porządkujesz wiedzę), weryfikacja (jak sprawdzasz wynik)

---

## Plan na 90 minut

**Co to jest:**
Tabela z podziałem czasu: Prompt Engineering (20 min), Anatomia kontekstu (20 min), Copilot w JetBrains (10 min), Metodyka i dokumentacja (15 min), Demonstracje (20 min), Podsumowanie (5 min).

**O czym mówić:**
- Zaraz rozłożymy ten wykład na cząstki
- Zaczyniemy od podstaw — jak konstruować dobre prompty — to fundamentem
- Potem przejdziemy do sedna: co agent faktycznie otrzymuje, co to znaczy „kontekst" i jak go budować
- Zobaczymy, gdzie Copilot w IDE różni się od web chatu — jakie źródła ma dostęp
- Nauczymy się narzędzi myślowych (DDD) i procesów (plan → akceptacja → kod → testy → weryfikacja)
- Na koniec będą dwie-trzy demonstracje na żywo, żeby było konkretnie

---

## Po wykładzie potrafisz

**Co to jest:**
Lista 5 umiejętności, które student opanuje.

**O czym mówić:**
- Czytaj punkt po punkcie, ale rozwijaj:
  1. **Zbudować prompt** — to nie „proszę, zrób mi to", ale jasny cel, warunki brzegowe, kryteria akceptacji
  2. **Wybrać kontekst** — wiedzieć, co dołączyć, a co pominąć (mniej to więcej)
  3. **Przygotować repozytorium** — dokumentacja to rozmowy z przyszłością; agent jej używa
  4. **Zatrzymać agenta** — umieć powiedzieć „stop, to się sprzecza, poproszę o decyzję"
  5. **Pracować w pętli** — nauka, plan, robota, test, decyzja, nauka… — to cykl, nie linia

---

## 1. Prompt Engineering

**Co to jest:**
Definicja Prompt Engineering jako procesu projektowania i testowania poleceń. Diagram cykliczny: CEL › PRÓBA › OCENA › KOREKTA.

**O czym mówić:**
- Prompt Engineering to rzemiosło. Jak wszystkie rzemiosła, uczy się przez robienie, nie przez teorię
- Cztery fazy cyklu:
  1. **CEL** — czego naprawdę chcemy? Nie „dodaj feature", ale „koniec z użytkownikiem nie widzi błędu X"
  2. **PRÓBA** — piszemy prompt i uruchamiamy
  3. **OCENA** — nie oceniamy brzmieniem, ale rezultatem; czy agent zrobił to, co chcemy? Czy testy przechodzą?
  4. **KOREKTA** — czemu mu się nie udało? Czego nie wytłumaczyliśmy? Zmieniamy prompt i wracamy do PRÓBY
- Powtarzamy tyle razy, ile trzeba — zwykle 2–5 iteracji na coś złożonego
- **Kluczowe**: nie oceniaj promptu po brzmieniu — oceniaj po wynikach

---

## Anatomia dobrego promptu

**Co to jest:**
Sześć składników dobrego promptu: Cel, Instrukcje, Wymagania, Ograniczenia, Przykłady, Rezultat, Akceptacja.

**O czym mówić:**
- Każdy z tych sześciu elementów robi coś innego:
  1. **Cel** — dlaczego robimy to teraz? Jaki problem rozwiązujemy?
  2. **Instrukcje** — co dokładnie agent ma zrobić? Jakie kroki?
  3. **Wymagania** — jakie zachowanie chcemy zobaczyć? Co to znaczy „poprawnie"?
  4. **Ograniczenia** — czego nie zmieniamy? Jakie są czerwone linie?
  5. **Przykłady** — pokaż typowy case i przypadek brzegowy (edge case)
  6. **Rezultat** — jak ma wyglądać odpowiedź? Plik? Kod? Raport?
  7. **Akceptacja** — jak sprawdzisz, że agent wykonał pracę? Jakie są kryteria sukcesu?
- Nie każdy prompt zawiera wszystkie siedem — ale zawsze myśl o nich
- Prompt może być krótki, ale musi być wyraźny

---

## Trzy prompty, jeden problem

**Co to jest:**
Trzy wersje tego samego zadania (dodaj detekcję konfliktów sali):
1. Ogólny: „Dodaj wykrywanie konfliktów"
2. Precyzyjny: Reguły, testy, semantyka
3. Kontrakt: Cel biznesowy, IN/OUT, ASK FIRST, proces, kryteria

**O czym mówić:**
- **Prompt 1 (ogólny)**: To, co mówi zwyczajny użytkownik. Agent może interpreterować „konflikt" na milion sposobów — może to sala, może godzina, może prelegent. To za mało.
- **Prompt 2 (precyzyjny)**: Teraz mamy regułę, testy, semantykę. Lepiej, ale dalej nie wiadomo: czy styk przedziałów (11:00–11:00) jest dozwolony? Agent musi zgadywać.
- **Prompt 3 (kontrakt)**: To jest rozmowa biznesowa. Mówi: najpierw analiza, potem plan, potem akceptujesz plan, potem robię. IN i OUT definiują granicę: nie będę dodawać REST czy bazy danych, chyba że powiesz. ASK FIRST mówi: jeśli będzie wątpliwość, zatrzymam się.
- **Punchline**: Nawet trzeci prompt nie odpowiada na: czy [11:00, 11:00) się nakładają? To musi wyjaśnić projekt.

---

## Dlaczego sam prompt nie wystarcza

**Co to jest:**
Tabela pokazująca, co prompt nie może sam wyjaśnić; musi to wiedzieć projekt:
- „konflikt" — projekt definiuje, czy to sala, prelegent czy coś innego
- „nie nakładają się" — semantyka `[start, end)`
- „dodaj walidację" — kto jest właścicielem reguły? Gdzie ma żyć w kodzie?
- „dodaj testy" — jakie konwencje? Jakie case'y biznesowe?

**O czym mówić:**
- Prompt jest jak polecenie klientowi: „Zrób mi kanapkę". Ale nie wie: czy mam alergie? Jakie piekarnie mam na wyborze? Co znaczy „dobra"?
- Dlatego DDD wchodzi do gry: Domain-Driven Design dostarcza *języka* i *granic*.
- DDD mówi: „Oto są nasze obiekty, oto są nasze reguły, oto jest właściciel reguły." Gdy agent to zna, prompt może być krótszy.
- Dlatego chcemy: projektu robiliśmy je razem z ekspertem domenowym i je dokumentujemy.

---

## Transition: Od Prompt Engineering do Context Engineering

**Co to jest:**
Tabela porównająca dwa podejścia:

| Prompt Engineering | Context Engineering |
| --- | --- |
| projektuje polecenie | projektuje środowisko informacyjne modelu |
| skupia się na treści wiadomości | obejmuje instrukcje, historię, kod, dokumenty, narzędzia |
| pyta „jak to sformułować?" | pyta „jaką wiedzę model otrzyma?" |
| poprawia pojedynczą interakcję | zarządza całym cyklem pracy |

**O czym mówić:**
- Prompt Engineering to: „Nauczę się dobrze pisać polecenia"
- Context Engineering to: „Nauczę się budować środowisko, w którym agent ma wszystko, by pracować dobrze"
- Analogia: nowy programista w zespole. Możesz mu powiedzieć: „Otwórz GitHub, przeczytaj README, klonuj repo, otwórz IDE i zacznij". Albo możesz: przygotować onboarding, dokumentację, przykłady, checklist, kontakty.
- Drugie podejście ratuje czas i zmniejsza błędy.
- **Kluczowe**: Prompt to tylko jedna warstwa. Pod nią jest historia, kod, dokumentacja, narzędzia, ich wyniki.

---

## Anatomia kontekstu modelu

**Co to jest:**
Stack siedmiu warstw kontekstu (od top do bottom):
1. System Instructions
2. Project Instructions
3. User Prompt
4. Chat History
5. Source Code i Documentation
6. Tool Definitions
7. Tool, Test i Build Results

**O czym mówić:**
- Wyobraź sobie, że model to jak człowiek siedzi w pokoju
- **System Instructions** — to reguły pomieszania (jak się ma zachowywać, jaki jest tone)
- **Project Instructions** — instrukcje specjalne dla tego zespołu/repozytorium
- **User Prompt** — to jest Twoje polecenie. To jest „vrunk", że to właśnie mówisz.
- **Chat History** — wszystko, co mówiliśmy wcześniej w rozmowie
- **Source Code** — projekt, który mamy edytować
- **Tool Definitions** — co agent może zrobić (edytować plik, uruchomić test, przeszukać)
- **Tool Results** — wyniki z narzędzi (testy przechodzą? kompilator mówi coś?)
- Każda warstwa ma limit — wszystko razem mieści się w oknie kontekstowym (np. 128k tokenów)
- **Prompt użytkownika jest ważny, ale to tylko jedna warstwa** — reszta też się liczy

---

## Dostępne nie znaczy przekazane

**Co to jest:**
Diagram: Środowisko (repo, IDE, terminal) › Selekcja (co otworzył, co znalazł) › Kontekst (co dostał model).

**O czym mówić:**
- Repozytorium jest dostępne (agent może go przeszukać), ale nie wszystko trafia do modelu
- Dlaczego? Bo każdy token zajmuje miejsce w oknie. Model musi być inteligentny: coś zawsze musi pominąć.
- Twoje zadanie: *pomóc* agentowi wybrać słusznie. Dołączyć ważne pliki, wyjaśnić, co szukamy.
- **Nie zakładaj, że agent automatycznie zna cały projekt** — chyba że go nauczysz
- Dlatego mówimy: „Dołącz pom.xml, cały pakiet produkcyjny i oba pliki testowe" zamiast: „Przeanalizuj projekt"

---

## Okno kontekstowe jest zasobem

**Co to jest:**
Diagram wypełnionego okna kontekstowego z segmentami: system, prompt, kod, dokumenty, szum, wolne miejsce.

**O czym mówić:**
- Okno to jak zbiornik paliwa w samochodzie: ograniczone
- Więcej treści nie bedeutet lepsze rezultaty — może być gorzej
- Dwa problemy:
  1. **Context rot**: Im więcej, tym trudniej modelowi znaleźć ważną regułę. Zmieszana wiedza, stare założenia, logi — wszystko szumi.
  2. **Koszt**: tokeny, czas, słabszy sygnał.
- Dlatego chcemy: zdyscyplinować, co dołączamy. Mniej, ale precyzyjne.
- Nowa sesja wymaża historię, więc ważne decyzje muszą być w plikach (dokumentacja), nie w historii chatu.

---

## Compaction zachowuje decyzje, usuwa szczegóły

**Co to jest:**
Diagram: Przed (dialog + logi + stare próby + decyzje + kod) › Kompresja › Po (krótszy kontekst + dokumenty).

**O czym mówić:**
- Czasami rozmowa jest długa i zawiła. Kilka iteracji, mnóstwo szczegółów, stare próby.
- Możemy „skompresować": wziąć końcową decyzję i przesunąć ją do pliku w repozytorium.
- Zamiast: „W rozmowie z 20 wiadomościami ustaliliśmy, że…"
- Mówimy: „docs/DECISIONS.md says…" — krótko, ostrze, do repozytorium.
- Następna sesja nie widzi całej rozmowy, ale vidí decyzję.
- **To rzecz z prakyki**: jeśli pracy jest wiele, przerywacie, przychodzicie następnego dnia — musicie utrwalić co ważne.

---

## Kontekst w GitHub Copilot dla JetBrains

**Co to jest:**
Tabela sześciu źródeł kontekstu: automatyczne, jawne, projektowe, historyczne, dynamiczne, narzędziowe.

**O czym mówić:**
- GitHub Copilot w JetBrains IDE (vs web chat czy VSCode) ma dostęp do różnych źródeł:
  1. **Automatyczne**: co otworzysz, co zaznaczysz, gdzie stoi kursor — IDE wie
  2. **Jawne**: co ty dołączysz do rozmowy (pliki, symbole) — klikasz, dołączasz
  3. **Projektowe**: IDE czyta kod, testy, README z repozytorium
  4. **Historyczne**: co pisaliśmy wcześniej w tej sesji
  5. **Dynamiczne**: pliki, które agent znalazł podczas pracy (search, grep)
  6. **Narzędziowe**: wyniki z terminala, kompilacji, testów — mogą dać nową wiedzę
- Funkcje się zmieniają między wersjami — zawsze sprawdź dokumentację przed zajęciami
- **To jest inna niż web chat** — IDE ma dostęp do kodu na bieżąco

---

## Praca w IntelliJ IDEA

**Co to jest:**
Pięć kroków pracy z Copilotem:
1. Wskaż źródła (dołącz dokumenty, klasy, testy)
2. Poproś o analizę (bez edycji)
3. Uzgodnij plan (Plan mode)
4. Wykonaj mały zakres (Edit lub Agent)
5. Użyj wyników (testy, kompilacja)

**O czym mówić:**
- To jest przepis do wspólnej pracy z agentem:
  1. **Wskaż**: Zamiast mówić „przeanalizuj projekt", mówisz „przeanalizuj te cztery pliki"
  2. **Poproś analizę**: Ask mode — agent czyta, nie zmienia. Mówi: pliki, metody, reguły, braki.
  3. **Uzgodnij plan**: Plan mode — agent proponuje co i jak. Ty sprawdzasz: czy to rozsądne? Czy nie wychodzi poza granice? Zatwierdzasz albo prosisz o zmianę.
  4. **Wykonaj**: Edit mode (mały, kontrolowany refaktor wielu plików) lub Agent mode (agent sam decyduje co robić). Zależy od zaufania i ryzyka.
  5. **Zweryfikuj**: Uruchom testy, spójrz na git diff, poczytaj kod. Jeśli coś śmierdzi, zatrzymaj.
- Mody się zmieniają między wersjami produktu, ale idea jest stała.

---

## Cztery problemy jakości kontekstu

**Co to jest:**
Tabela czterech wad: Missing (brak), Excessive (za dużo), Stale (stary), Conflicting (sprzeczny).

**O czym mówić:**
- Możemy czasami czuć, że coś jest nie tak, ale nie wiemy co. To jeden z czterech problemów:
  1. **Missing**: Coś ważnego nie trafiło do agenta. Np. nie wiemy, czy `[11:00, 11:00)` to nakładanie. Agent musi zgadywać. → Zapytaj przed implementacją.
  2. **Excessive**: Dałeś za dużo. Całe repozytorium do małego zadania. Agent rozprasza się. → Zacznij od jądra: agregat, VO, testy, zadanie.
  3. **Stale**: Kontekst jest stary. Plan mówi o klasach, które już nie istnieją. Test przechodzi, ale kod zmienił się 3 miesiące temu. → Sprawdź datę, build, aktualny kod.
  4. **Conflicting**: Dokument mówi X, kod robi Y, test potwierdza Z. Sprzeczność. Agent nie wie, co wierzyć. → Wskaż źródła, poproś decyzję.
- Każdy ma inną metodę leczenia.

---

## Sprzeczny kontekst wymaga decyzji człowieka

**Co to jest:**
Przykład: Dokumentacja mówi „15 minut przerwy", kod pozwala na styk, test to potwierdza. Błędu konsolidy.

**O czym mówić:**
- Wyobraź sobie, że agent mówi:
  > Znalazłem sprzeczność:
  > - BUSINESS_RULES.md: minimum 15 minut między wydarzeniami
  > - TimeSlot.overlaps: przedziały [11:00, 11:00) się nie nakładają
  > - Test adjacent_slots_do_not_overlap: przechodzi
  >
  > Co jest prawdą? Mam aktualizować regułę czy dokument czy kod?
- To jest **dobra sytuacja**. Agent nie wtyknie nosa, podejmie decyzję sam i wszystko zepsuje.
- Powinien zatrzymać się i czekać na decyzję człowieka.
- Ty (ekspert) decydujesz: może reguła 15 minut jest nowa, może dokument nie był updatowany, może test się zmienił.
- To jest punkt, gdzie Context Engineering jest najważniejszy: **agentowi mówimy: zatrzymaj się tu, to nie Twoja decyzja**.

---

## Cykl życia kontekstu

**Co to jest:**
Siedmiofazowy cykl: Discovery › Selection › Delivery › Execution › Verification › Persistence › Update.

**O czym mówić:**
- Kontekst żyje. Nie tworzymy go raz i już.
- **Discovery**: Odkrywamy, co trzeba wiedzieć (analiza kodu, rozmowy z ekspertami).
- **Selection**: Wybieramy, co jest ważne dla tego zadania.
- **Delivery**: Dołączamy to do rozmowy z agentem.
- **Execution**: Agent robi swoją robotę.
- **Verification**: Sprawdzamy wyniki — testy, diff, reguły.
- **Persistence**: Zatwierdzone decyzje trafiają do repozytorium (dokumentacja, kod).
- **Update**: Zmiana reguły (np. 15 minut) uruchamia kolejny cykl.
- Cykl nie kończy się na odpowiedzi modelu — to jest cześć procesu.

**Poniżej jest mini-cykl**:
- Analysis › Planning › Implementation › Verification
- Nauć się tego, bo to powtarza się stale.

---

## Prompt jako kontrakt pracy

**Co to jest:**
Trzy sekcje kontraktu: IN (co zmieniamy), OUT (co wyłączamy), ASK FIRST (co wymaga zgody).

**O czym mówić:**
- Kontrakt to umowa między Tobą a agentem:
  - **IN**: Te pliki, to zachowanie — te mogą się zmienić.
  - **OUT**: REST, baza danych, nowe biblioteki — tego nie będę dotykać chyba że powiesz.
  - **ASK FIRST**: Jeśli będę musiał zmienić inny plik albo zmieni się API — najpierw zapytam.
- Po planie (Plan mode): agent mówi, co chce zrobić. Ty sprawdzasz: czy zgadza się z IN/OUT? Czy nie chce żeglować ASK FIRST? Zatwierdzasz albo mówiąc „nie", „zmień to na…".
- Po wykonaniu: `git diff` musi pokazywać tylko zatwierdzony zakres.
- To jest sposób na to, by nie było niespodzianek.

---

## Repozytorium jako pamięć projektu

**Co to jest:**
Propozycja struktury folderów z dokumentacją:
```
docs/
  domain/DOMAIN.md, GLOSSARY.md, BUSINESS_RULES.md, CONTEXT_MAP.md
  architecture/ARCHITECTURE.md, ADR/
  tasks/<task>/REQUIREMENTS.md, ACCEPTANCE_CRITERIA.md, PLAN.md
src/main/, src/test/
README.md
```

**O czym mówić:**
- To nie standard, to propozycja. Każdy projekt może robić inaczej.
- Ale idea: dokumentacja żyje w repozytorium, nie w wiki czy e-mailu czy głowach ludzi.
- **Dlaczego**: Agent może ją czytać. Nowa osoba w zespole może ją czytać. Za 6 miesięcy Ty możesz ją czytać.
- Struktura ma role:
  - `domain/`: co wiemy o domenie, jakie reguły, słownik, mapa kontekstów
  - `architecture/`: jak projekt jest zbudowany, decyzje architektoniczne (ADR)
  - `tasks/<task>/`: co robimy teraz, wymagania, plan, krytera akceptacji
  - `src/`: kod i testy
  - `README.md`: wejście do projektu
- **To jest najważniejsze**: dokumentacja nie jest "ładną rzeczą", to jest narzędzie pracy.

---

## Dokumentacja ma trzy role

**Co to jest:**
Tabela trzech ról: dostarczana agentowi, generowana przez agenta, aktualizowana podczas zmiany.

**O czym mówić:**
- Dokumentacja nie jest jednym "jest" — ma trzy różne role:
  1. **Dostarczana**: Piszesz dokumentację (reguły, ADR), dołączasz ją do rozmowy, agent ją czyta.
  2. **Generowana**: Agent pisze szkic (dokumentacja do nowego feature'a). Ty sprawdzasz: co to są fakty (z kodu)? co to są założenia? co to są pytania? Markujesz. Zatwierdzasz. Trafia do repozytorium.
  3. **Aktualizowana**: Implementujesz nową regułę. Dokumentacja się zmienia. Musi być review eksperta i konsekwencja z testami.
- Copilot Instructions, Prompt Files, Skills — to następne rzeczy, ale dziś się skupiamy na tych trzech rolach.

---

## Projekt demonstracyjny

**Co to jest:**
Opis projektu Convention Scheduling: Java 21, Maven, JUnit 5. Model z Convention, Schedule, DaySchedule, ScheduledEvent, Room, Speaker, TimeSlot.

**O czym mówić:**
- Mamy prawdziwy projekt, żeby pokazać to na konkrecie.
- Model: Convention ma Schedule, Schedule ma wiele DaySchedule, każdy DaySchedule ma wiele ScheduledEvent.
- TimeSlot to Value Object — reprezentuje czas, definiuje semantykę [start, end).
- Zadanie: dodaj regułę konfliktu sali (DaySchedule nie pozwala na dwa aktywne wydarzenia w tej samej sali w tym samym czasie).
- Projekt już działa — testy przechodzą. Konflikt sali to jawnie opisane zadanie.
- Będziemy go używać w demonstracjach.

---

## Demonstracje na żywo

**Co to jest:**
Trzy demonstracje:
1. Prompt Engineering — trzema promptami ten sam problem
2. Context Engineering — ten sam prompt, różne dostarczenie wiedzy
3. Pozyskiwanie kontekstu — analiza i plan bez implementacji

**O czym mówić:**
- Na żywo zobaczycie:
  1. Jak prosty prompt daje chaotyczne wyniki, jak precyzyjny lepiej, jak kontrakt ratuje.
  2. Jak ten sam precyzyjny prompt, ale z brakującą wiedzą, daje złe wyniki — a gdy dodamy dokumentację, agentowie bierze dobrą decyzję.
  3. Jak agent analizuje kod, pyta pytania, identyfikuje braki — to jest pozyskiwanie kontekstu.
- **Zasada**: mierz faktycznie użyte źródła, poprawność, zakres diffu, testy, interwencje, czas. Nie zakładaj wyniku eksperymentu.
- Wynik może być zaskakujący — to jest punkt demona.

---

## Materiały dodatkowe

**Co to jest:**
Cztery zaawansowane materiały:
- Generowanie dokumentacji z rozdzieleniem faktów, założeń, pytań
- Zatwierdzenie dokumentacji i użycie w nowej sesji
- Wprowadzenie reguły 15 minut (nowe wymaganie, analiza wpływu, plan, kod, testy)
- Izolowany wariant sprzecznego kontekstu wymagającego decyzji biznesowej

**O czym mówić:**
- Jeśli chcecie pogłębiać się dalej, są materiały uzupełniające.
- One pokazują bardziej zaawansowane scenariusze:
  - Jak generować dokumentację systematycznie
  - Jak zatwierdzić ją i użyć później
  - Jak zmiana wymagań (15 minut) płynie przez cały system: wymagania → impact analysis → plan → kod → testy
  - Jak obsłużyć sprzeczny kontekst bez paniki
- Pełny instruktor guide z promptami, stanami, krokami, kryteriami — w `demo/INSTRUCTOR_GUIDE.md`.

---

## Podsumowanie

**Co to jest:**
Sześć kluczowych wniosków z wykładu.

**O czym mówić:**
1. **Prompt opisuje zadanie; kontekst nadaje mu znaczenie** — prompt to jak polecenie klientowi, ale kontekst to całe środowisko, w którym agent pracuje.
2. **Najmniejszy wystarczający zestaw wiedzy chroni uwagę modelu** — nie pław go całym repozytorium, daj dokładnie to, co trzeba.
3. **DDD porządkuje język, granice i właścicieli reguł** — dlatego się uczycie DDD — to nie na papierze, to na kod.
4. **Agent może pozyskiwać wiedzę, ale powinien ujawniać źródła i braki** — nie chcemy, żeby agent wymyślał. Chcemy, żeby przeszukiwał, pytał, reportował.
5. **Decyzje żyją w repozytorium, a nie wyłącznie w historii rozmowy** — jeśli prerwiesz i wrócisz, historia się straciła, ale dokumentacja pozostała.
6. **Diff, testy i review człowieka zamykają iterację** — zawsze weryfikuj. Testy to twoje bezpieczne siatki.

---

## Koniec

**Co to jest:**
Nawigacja do poprzedniego wykładu (GitHub Copilot w IntelliJ) i do listy wykładów.

**O czym mówić:**
- Dziękuję za uwagę
- Pytania?
- Przechodzimy do demonstracji (jeśli to część wykładu) lub: do tego wiedzy się używa będziecie w projektach
- Następny wykład (jeśli będzie) — link
