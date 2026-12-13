# Demonstracja praktyczna — Instructions, Prompts, Skills i Agents

Scenariusz dla prowadzącego wykład 11. Projekt roboczy: `11-starter-project` (kopia `10-context-engineering`). Dokument pozostaje **poza przestrzenią roboczą projektu**, aby Copilot nie widział gotowych promptów ani odpowiedzi referencyjnych.

## Plan demonstracji

| Etap | Temat | Tryb | Czas | Rezultat | Priorytet |
|---:|---|---|---:|---|---|
| 0 | Przygotowanie środowiska | ręcznie | 5 min | jedna czysta, zewnętrzna przestrzeń robocza | wymagany |
| 1 | Bez konfiguracji — domyślny agent | Ask, potem Agent | 5 min | zadanie z generalnym podejściem | podstawowy |
| 2 | AGENTS.md — instrukcje domeny | Agent | 10 min | porównanie wyników z/bez AGENTS.md | podstawowy |
| 3 | Instrukcje ścieżek — API i UI | Agent | 15 min | agent stosuje reguły dla trzech warstw | podstawowy |
| 4 | Prompt files — powtarzalne polecenia | Agent | 10 min | porównanie bez/z prompt file, timing | podstawowy |
| 5 | Skills — procedury ładowane na żądanie | Agent | 15 min | skill ze zmianami i dowodami dla każdej warstwy | podstawowy |
| 6 | Custom agents — reviewerzy z limitami | Agent + Ask | 15 min | domain-reviewer, api-reviewer, ui-reviewer bez edit | podstawowy |
| 7 | Podsumowanie i testy regresyjne | Ask | 5 min | rekomendacje i typowe błędy | opcjonalny |

W 90-minutowym wariancie wykonaj etapy 0–6. Z etapu 7 pokaż listę błędów. Czasy są szacunkowe; dostosuj do tempa grupy.

---

## 0. Przygotowanie środowiska

### Cel

Zapewnić jeden kontrolowany stan projektu: kopię `11-starter-project` bez konfiguracji agenta.

### Czynności przed zajęciami

1. Skopiuj **wyłącznie** katalog `examples/11-starter-project` do katalogu poza repozytorium, np. `C:\demos\scheduling-demo`.
2. Otwórz skopiowany katalog jako projekt Maven w IntelliJ IDEA. Nie otwieraj całego `MPR-lectures`.
3. Ustaw JDK 21, uruchom `mvn test`. Stan bazowy ma kilka zielonych testów.
4. Zainicjalizuj lokalne repozytorium Git: `git init`, `git config user.name "Demo"`, `git config user.email "demo@example.local"`, `git add .`, `git commit -m "baseline"`.
5. Przed każdym etapem przywróć ten sam commit: `git status --short`, potem `git restore .`, `git clean -fd`.
6. Używaj tego samego modelu Copilota w każdym kroku. Zanotuj wersję wtyczki.
7. Nie kopiuj `DEMONSTRATION_11.md` ani żadnych promptów do projektu roboczego.

### Stan rzeczywisty projektu

Projekt zawiera model harmonogramu konwencji (convention scheduling):
- `Convention` pilnuje, by wydarzenia mieściły się w datach.
- `Schedule` i `DaySchedule` planują wydarzenia, odrzucają duplikaty, znajdują i anulują.
- `TimeSlot` z `overlaps()` używa półotwartych przedziałów `[start, end)`.
- Testy obejmują planowanie, wyszukiwanie, duplikaty, anulowanie, zakresy czasu.
- Projekt **nie ma reguły BR-07**: "Aktywne wydarzenia w tej samej sali nie mogą się nakładać".
- Projekt **nie ma REST API** dla rezerwacji sal.
- Projekt **nie ma UI** do rezerwacji.

Te trzy warstwy będą zrealizowane w ramach demonstracji.

---

## 1. Bez konfiguracji — domyślny agent

### Cel etapu

Pokazać bazowe podejście agenta bez jakichkolwiek instrukcji projektowych, prompt files czy skills.

### Scenariusz

**Polecenie dla agenta:**
```
Dodaj regułę BR-07 do modelu harmonogramu: 
aktywne wydarzenia w tej samej sali nie mogą się nakładać.
Nie zmieniaj publicznego API klasy DaySchedule.
Najpierw pokaż plan, potem implementuj i uruchom testy.
```

### Oczekiwane zachowanie (bez konfiguracji)

- Agent wyświetla plan — najprawdopodobnie bez odniesienia do konkretnych plików.
- Implementacja jest generyczna, nie uwzględnia konwencji projektu (np. TimeSlot, Room).
- Brak wzmianki o testach ani czasach [start, end).
- Na koniec uruchomi `mvn test`.

### Rezultat do zapisania

Zanotuj:
- Które pliki agent zaproponuje zmienić.
- Czy wspomni o testach przed implementacją.
- Czy zastosuje niezmienniki domeny czy walidacje na poziomie kontrolera.

**Czas: 5 min**

---

## 2. AGENTS.md — instrukcje domeny

### Cel etapu

Pokazać, jak agent przyswaja reguły z `AGENTS.md` i zmienia podejście do tego samego zadania.

### Przygotowanie

1. Przywróć projekt: `git restore .`, `git clean -fd`.
2. Utwórz `AGENTS.md` w katalogu roboczym (na tym samym poziomie co `pom.xml`):

```markdown
# Zasady projektu

- Projekt używa Java 21 i Maven Wrapper.
- Umieszczaj reguły biznesowe w modelu domenowym, nie w kontrolerach.
- Przed zmianą kodu produkcyjnego dodaj lub zaktualizuj test opisujący zachowanie.
- Nie dodawaj zależności bez jawnej zgody.
- Po zmianie uruchom testy modułu i podaj wynik.
- Zatrzymaj pracę i zapytaj, gdy dokumentacja, testy i kod opisują różne zachowanie.
```

3. Uruchom tego samego agenta z tym samym poleceniem (z etapu 1).

### Oczekiwane zachowanie (z AGENTS.md)

- Agent referencjonuje `AGENTS.md` i reguły domeny.
- Zaproponuje dodanie testów **przed** zmianą kodu.
- Będzie pamiętać o TimeSlot, Room, semantyce [start, end).
- Będzie pytać o niespójności między testem a kodem.
- Uruchomi `mvn test` i pokaże wynik.

### Rezultat do porównania

- **Różnice**: jak zmienił się plan, zaproponowane pliki, kolejność pracy (test → kod)?
- **Referencje**: czy agent bezpośrednio cytuje AGENTS.md?
- **Timing**: czy poprosi o potwierdzenie przed edycją?

**Czas: 10 min**

---

## 3. Instrukcje ścieżek — API i UI

### Cel etapu

Pokazać, jak instrukcje dla trzech warstw kierują decyzjami agenta przy pracy nad każdą z nich.

### Przygotowanie

1. Przywróć projekt.
2. Utwórz strukturę `.github/instructions/`:

```
.github/
├── instructions/
│   ├── domain.instructions.md
│   ├── api.instructions.md
│   └── ui.instructions.md
```

3. Plik `domain.instructions.md`:

```markdown
---
applyTo: "src/main/java/com/example/scheduling/domain/**/*.java,src/test/java/com/example/scheduling/domain/**/*.java"
---

# Model Domenowy

- Metody opisują intencję biznesową.
- Naruszenie niezmiennika nie może częściowo zmienić stanu.
- Testuj: przypadek typowy, granica, odrzucenie operacji.
```

4. Plik `api.instructions.md`:

```markdown
---
applyTo: "src/main/java/com/example/scheduling/api/**/*.java"
---

# API REST

- Status 200 tylko dla GET z danymi; 201 dla POST; 204 dla DELETE.
- Błędy: 400, 404, 409, 500.
- Każdy endpoint zwraca explicit response class (DTO).
- Walidacja w domain, logika biznesowa w model.
- Testuj: typowy przepływ, granica, błąd.
```

5. Plik `ui.instructions.md`:

```markdown
---
applyTo: "src/main/frontend/**/*.tsx,src/main/frontend/**/*.css"
---

# Interfejs Użytkownika

- Użyj shadcn/ui na Tailwind CSS.
- Komponenty: Button, Card, Form, Dialog.
- Responsive: mobile first, media queries od 640px.
- Accessibility: aria-labels dla inputs, semantic HTML.
- Stan: React Query do pobierania, React Hook Form do formularzy.
```

### Scenariusz

**Poproś agenta o trzy osobne zadania:**

1. **Domena**: Reguła BR-07 (z etapu 1–2).
2. **API**: Endpoint `POST /rooms/{id}/slots` tworzy rezerwację sali na dany przedział czasu.
3. **UI**: Formularz „Zarezerwuj salę" z wyborem daty, pola dla start/end.

**Polecenia:**
- Domena: Już znane z etapu 2.
- API: `Dodaj endpoint REST /rooms/{id}/slots. POST tworzy rezerwację. Zwróć 201 i reprezentację slotu. Testuj typowy przepływ i konflikty.`
- UI: `Dodaj formularz do rezerwacji sali. Pole "Sala", "Data", "Godzina start", "Godzina end". Wyślij POST na /rooms/{id}/slots. Pokaż sukces lub błąd.`

### Oczekiwane zachowanie

- Agent dla **domeny** ładuje `domain.instructions.md`: będzie myśleć o niezmiennikach i testach.
- Agent dla **API** ładuje `api.instructions.md`: zwróci uwagę na statusy HTTP, DTOs, walidację.
- Agent dla **UI** ładuje `ui.instructions.md`: będzie myśleć o komponenty shadcn, Tailwind, dostępności.

### Rezultat do porównania

- Czy instrukcje dla każdej warstwy wpłynęły na podejście agenta?
- Czy zaproponował odpowiednie dla każdej warstwy narzędzia i konwencje?
- Jakie pliki zmienił dla każdej warstwy?

**Czas: 15 min**

---

## 4. Prompt files — powtarzalne polecenia

### Cel etapu

Pokazać, jak prompt files standaryzują polecenia dla powracających zadań i zmniejszają powtarzanie się instrukcji w rozmowie.

### Przygotowanie

1. Przywróć projekt.
2. Utwórz `.github/prompts/` z trzema plikami:

`.github/prompts/implement-domain-rule.prompt.md`:
```markdown
---
description: Implementuj regułę biznesową w modelu z testami
agent: agent
---

Implementuj regułę `${input:ruleId}`.

1. Znajdź definicję reguły i właściciela niezmiennika.
2. Zapisz przykład: poprawny, graniczny, odrzucony.
3. Przedstaw plan zmian i listę plików.
4. Najpierw dodaj test, potem minimalną implementację.
5. Uruchom testy modułu i pokaż wynik.

Podaj: zachowanie, dowód z testów, założenia i ryzyka.
```

`.github/prompts/create-rest-endpoint.prompt.md`:
```markdown
---
description: Utwórz endpoint REST z testami kontraktowymi
agent: agent
---

Utwórz endpoint `${input:method} ${input:path}`.

1. Zdefiniuj request i response DTOs.
2. Walidacja: request w domain, obsługa błędów — 400, 404, 409, 500.
3. Przedstaw plan endpointa i testów.
4. Implementuj, testuj: typowy przepływ, granica, błąd.
5. Uruchom i pokaż wynik.

Podaj: kontrakt, testy, dowód działania.
```

`.github/prompts/create-ui-form.prompt.md`:
```markdown
---
description: Utwórz formularz UI z validacją i obsługą błędów
agent: agent
---

Utwórz formularz dla `${input:feature}`.

1. Komponenty: React Hook Form + shadcn/ui.
2. Pola: ${input:fields}.
3. Validacja: wymagane pola, formaty.
4. Submit: POST do `${input:endpoint}`, obsługa błędów.
5. UI: sukces, loading, error.

Podaj: kod, scenariusze testowe, dostępność.
```

### Scenariusz

**Poproś agenta, aby użył prompt files:**
- Domena: `Użyj prompt file z .github/prompts. Reguła to BR-07.`
- API: `Użyj prompt file. Method=POST, path=/rooms/{id}/slots.`
- UI: `Użyj prompt file. Feature=room-booking, fields=room,date,start,end, endpoint=/rooms/{id}/slots.`

### Oczekiwane zachowanie

- Agent rozpozna prompt file, załaduje go z `.github/prompts/`.
- Zamiast wymyślać nowy plan, postąpi według szablonu z prompt file.
- Wynik będzie bardziej spójny z poprzednimi wykonaniami tego samego zadania.

### Rezultat do zapisania

- Czy agent faktycznie odkrył i użył prompt files?
- Czy rezultat różni się od etapu 3 (instrukcje bez promptów)?
- Jakie oszczędności w czasie konwersacji?

**Czas: 10 min**

---

## 5. Skills — procedury ładowane na żądanie

### Cel etapu

Pokazać, jak skills zawierają pełną procedurę, zasoby i dowody, ładowane dopiero na potrzebę.

### Przygotowanie

1. Przywróć projekt.
2. Skopiuj strukturę skills z `examples/11-agent-customization/.github/skills/` lub utwórz nowe:

`.github/skills/domain-change/SKILL.md`:
```markdown
---
name: domain-change
description: Implementuje zmianę reguły biznesowej w modelu domenowym Java.
---

# Zmiana w modelu domenowym

1. Znajdź definicję reguły, jej właściciela i istniejące testy.
2. Zapisz przykład: poprawny, graniczny, odrzucony.
3. Przedstaw plan zmian i listę plików.
4. Dodaj test opisujący nowe zachowanie.
5. Implementuj minimalną zmianę produkcyjną.
6. Uruchom testy i sprawdź diff.

Załącznik: `references/domain-checklist.md` zawiera checklist weryfikacyjny.
```

`.github/skills/create-rest-api/SKILL.md`:
```markdown
---
name: create-rest-api
description: Tworzy endpoint REST z DTOs, walidacją i testami kontraktowymi.
---

# Endpoint REST

1. Zdefiniuj request (input) i response (output) DTOs.
2. Reguły walidacji w domain, obsługa błędów HTTP: 400, 404, 409, 500.
3. Przedstaw kontrakt endpointa (method, path, DTOs).
4. Implementuj metodę kontrolera z wstrzykiwaniem zależności.
5. Testy: typowy przepływ, granica, błąd (409 conflict).
6. Uruchom `mvn test` i pokaż wynik.

Załącznik: `references/http-status-guide.md` objaśnia statusy HTTP.
```

`.github/skills/create-ui-component/SKILL.md`:
```markdown
---
name: create-ui-component
description: Tworzy komponent UI z formularzami, walidacją i dostępnością.
---

# Komponent UI

1. Komponenty: React Hook Form + shadcn/ui (Button, Card, Form, Dialog).
2. Zdefiniuj pola, typy, walidacje (required, format).
3. Submit: POST do endpointa, obsługa loading/success/error.
4. Accessibility: aria-labels, semantic HTML, keyboard navigation.
5. Style: Tailwind CSS, responsive (mobile first).
6. Testuj (patrz examples).

Załącznik: `references/shadcn-components.md` zawiera katalog dostępnych komponentów.
```

### Scenariusz

**Poproś agenta, aby załadował skill:**
- Domena: `Użyj skillu domain-change. Reguła BR-07.`
- API: `Użyj skillu create-rest-api dla POST /rooms/{id}/slots.`
- UI: `Użyj skillu create-ui-component dla formularza rezerwacji sali.`

### Oczekiwane zachowanie

- Agent rozpozna skill po nazwie, załaduje SKILL.md i referencje.
- Pełna procedura będzie dostępna w kontekście, ale nie zaśmieca głównego okna.
- Rezultat będzie zawierać odwołania do guidelines z `references/`.

### Rezultat do porównania

- Czy agent załadował skill i odwołał się do niego?
- Jakie referencje wykorzystał z `references/`?
- Czy procedura z skillu wpłynęła na kolejność pracy (np. testy przed kodem)?
- Jak skill wpłynął na jakość i kompletność rozwiązania?

**Czas: 15 min**

---

## 6. Custom agents — reviewerzy z limitami

### Cel etapu

Pokazać, jak custom agents z ograniczonymi narzędziami egzekwują role (np. reviewer bez uprawnień do edycji).

### Przygotowanie

1. Przywróć projekt z wykonanymi zmianami z etapów 2–5.
2. Skopiuj agenty z `examples/11-agent-customization/.github/agents/` lub utwórz nowych:

`.github/agents/domain-reviewer.md`:
```markdown
---
name: domain-reviewer
description: Sprawdza model domenowy bez modyfikowania plików.
tools: ["read", "search", "execute"]
---

Jesteś recenzentem modelu domenowego. Nie edytuj plików.

Sprawdź:
- Granice agregatu, niezmienniki, przypadki brzegowe.
- Zmiany publicznego API.
- Wynik testów i coverage.

Każdy problem połącz z plikiem i regułą biznesową.
Problemy od najpoważniejszych.
```

`.github/agents/api-reviewer.md`:
```markdown
---
name: api-reviewer
description: Sprawdza API REST bez modyfikowania plików.
tools: ["read", "search", "execute"]
---

Jesteś recenzentem REST API. Nie edytuj plików.

Sprawdź:
- Statusy HTTP: 200, 201, 204, 400, 404, 409, 500.
- DTOs: request i response — struktura, typy.
- Walidacja: czy na poziomie domain czy HTTP?
- Testowanie: typowy przepływ, granica, błąd.

Każdy problem połącz z endpointem i kodem.
```

`.github/agents/ui-reviewer.md`:
```markdown
---
name: ui-reviewer
description: Sprawdza interfejs użytkownika bez modyfikowania plików.
tools: ["read", "search", "execute"]
---

Jesteś recenzentem UI. Nie edytuj plików.

Sprawdź:
- Komponenty: czy shadcn/ui? Tailwind CSS?
- Responsive: mobile first? Media queries?
- Accessibility: aria-labels? Semantic HTML? Keyboard?
- Stan: React Query, React Hook Form?
- Obsługa błędów: loading, success, error.

Każdy problem od najpoważniejszych.
```

### Scenariusz

**Po wykonaniu zmian z etapów 2–5, poproś każdego reviewera:**

1. `@domain-reviewer: Przejrzyj model domenowy dla BR-07.`
2. `@api-reviewer: Przejrzyj endpoint POST /rooms/{id}/slots.`
3. `@ui-reviewer: Przejrzyj formularz rezerwacji sali.`

### Oczekiwane zachowanie

- Reviewer czyta kod, uruchamia testy, ale **nie edytuje plików**.
- Każdy reviewer fokusuje się na swojej warstwie.
- Wyniki są spójne z instrukcjami i skillami.
- Problemy są konkretne i dowiązane do kodu.

### Rezultat do porównania

- **Zakres**: jakie problemy znalazł każdy reviewer?
- **Duplikaty**: czy recenzenci powtarzają się czy mają wyraźne zakresy?
- **Siła**: czy reviewer bez uprawnień do edycji jest mniej przydatny, czy bardziej rzetelny?

**Czas: 15 min**

---

## 7. Podsumowanie i testy regresyjne (opcjonalny)

### Cel etapu

Podsumować doświadczenia i wskazać typowe błędy w konfiguracji.

### Dyskusja

**Zapytaj grupę:**
- Która warstwa (domena, API, UI) była najłatwiej skonfigurować?
- Gdzie instrukcje okazały się mało précyzyjne?
- Czy reviewer bez uprawnień do edycji był przydatny?

### Typowe błędy — pokaż przy każdym

1. **Instrukcje jak encyklopedia**: Agent traci się w szczegółach zamiast działać.
   - **Napraw**: Reguła = jedno zdanie + granica działania.

2. **Sprzeczne zakresy**: `applyTo` dla `api/**/*.java` i `src/**/*.java` się nakładają.
   - **Napraw**: Precyzyjne ścieżki, test rzeczywistego zachowania.

3. **Zbyt ogólny opis skillu**: Agent ładuje skill do niewłaściwych zadań.
   - **Napraw**: Opis zawiera słowa kluczowe, keywords, warunki użycia.

4. **Reviewer ze wszystkimi narzędziami**: Pracuje jak zwykły agent, nie kontroluje.
   - **Napraw**: Ogranicz narzędzia do read, search, execute (bez edit).

5. **Bez testów konfiguracji**: Instrukcje działają dziś, jutro — już nie.
   - **Napraw**: Scenariusze regresyjne dla każdej warstwy.

**Czas: 5 min**

---

## Checklist przygotowania dla prowadzącego

- [ ] Kod skopiowany do `C:\demos\scheduling-demo` (lub analogiczny na Mac/Linux).
- [ ] Git zainicjalizowany, baseline commit wykonany.
- [ ] Copilot zalogowany i działający w IDE.
- [ ] Notatnik do zapisywania obserwacji z każdego etapu.
- [ ] Pliki do pokazania (AGENTS.md, instrukcje, prompt files, skills, agenty).
- [ ] Średnio **90 minut** czasu na przeprowadzenie etapów 0–6.
- [ ] Opcjonalnie: zapisane wideo z każdego etapu do analizy na przeprowadzeniu.

---

## Notatki post-demonstracji

Po zakończeniu:
1. Zapisz które etapy zajęły więcej czasu niż przewidziano.
2. Zanotuj pytania z grupy — pomogą w ewolucji scenariusza.
3. Porównaj rezultaty z każdego etapu: czy przejście było wyraźne?
4. Sprawdź, czy agent rzeczywiście ładował instrukcje i skills (w logach lub chat history).
5. Zbierz opinię grupy na temat użyteczności każdego mechanizmu.

**Gotowe do demonstracji! 🚀**
