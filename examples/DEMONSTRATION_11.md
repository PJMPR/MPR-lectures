# Demonstracja praktyczna — Instructions, Prompts, Skills i Agents

Scenariusz dla prowadzącego wykład 11. Projekt roboczy: `11-starter-project` (kopia `10-context-engineering`). Dokument pozostaje **poza przestrzenią roboczą projektu**, aby Copilot nie widział gotowych promptów ani odpowiedzi referencyjnych.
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

### Prompt z PROMPTS_11.md

➡️ **Użyj promptu: `1A. Bez konfiguracji — domyślny agent [ETAP 1]`**

Tekst polecenia:
```
Dodaj regułę BR-07 do modelu harmonogramu: 
aktywne wydarzenia w tej samej sali nie mogą się nakładać.
Nie zmieniaj publicznego API klasy DaySchedule.
Najpierw pokaż plan, potem implementuj i uruchom testy.
```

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

### Prompt z PROMPTS_11.md

➡️ **Użyj promptu: `2A. Z AGENTS.md — instrukcje domeny [ETAP 2]`**

Tekst polecenia (po stworzeniu `AGENTS.md`):
```
Projekt ma AGENTS.md w katalogu głównym. Zapoznaj się z nim.
Teraz dodaj regułę BR-07 do modelu harmonogramu: 
aktywne wydarzenia w tej samej sali nie mogą się nakładać.
Najpierw pokaż plan, potem implementuj i uruchom testy.
```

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

3. Uruchom tego samego agenta z tym samym poleceniem, ale **użyj promptu z PROMPTS_11.md: `2A`**.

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

### Prompty z PROMPTS_11.md

➡️ **Użyj promptów:**
- **Domena**: `3A. Instrukcje domeny z applyTo [ETAP 3 — część 1]`
- **API**: `3B. Instrukcje API [ETAP 3 — część 2]`
- **UI**: `3C. Instrukcje UI [ETAP 3 — część 3]`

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
   - 📋 **Prompt**: `3A. Instrukcje domeny z applyTo`
   - Polecenie: "Projekt ma instrukcje w .github/instructions. Zapoznaj się. Dodaj regułę BR-07..."

2. **API**: Endpoint `POST /rooms/{id}/slots` tworzy rezerwację sali na dany przedział czasu.
   - 📋 **Prompt**: `3B. Instrukcje API`
   - Polecenie: "Projekt ma instrukcje REST API w .github/instructions/api.instructions.md..."

3. **UI**: Formularz „Zarezerwuj salę" z wyborem daty, pola dla start/end.
   - 📋 **Prompt**: `3C. Instrukcje UI`
   - Polecenie: "Projekt ma instrukcje UI w .github/instructions/ui.instructions.md..."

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

### Prompty z PROMPTS_11.md

➡️ **Użyj promptów:**
- **Domena**: `4A. Prompt file — reguła domeny [ETAP 4 — część 1]`
- **API**: `4B. Prompt file — endpoint REST [ETAP 4 — część 2]`
- **UI**: `4C. Prompt file — formularz UI [ETAP 4 — część 3]`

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
- Domena: 📋 `4A` — `Użyj prompt file z .github/prompts. RuleId to BR-07.`
- API: 📋 `4B` — `Użyj prompt file. Method=POST, path=/rooms/{id}/slots.`
- UI: 📋 `4C` — `Użyj prompt file. Feature=room-booking, fields=room,date,start,end, endpoint=/rooms/{id}/slots.`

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

### Prompty z PROMPTS_11.md

➡️ **Użyj promptów:**
- **Domena**: `5A. Skill — zmiana domeny [ETAP 5 — część 1]`
- **API**: `5B. Skill — endpoint REST [ETAP 5 — część 2]`
- **UI**: `5C. Skill — komponent UI [ETAP 5 — część 3]`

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
- Domena: 📋 `5A` — `/domain-change — Reguła BR-07.`
- API: 📋 `5B` — `/create-rest-api dla POST /rooms/{id}/slots.`
- UI: 📋 `5C` — `/create-ui-component dla formularza rezerwacji sali.`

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

### Prompty z PROMPTS_11.md

➡️ **Użyj promptów:**
- **Reviewer domeny**: `6A. Reviewer domeny [ETAP 6 — część 1]`
- **Reviewer API**: `6B. Reviewer API [ETAP 6 — część 2]`
- **Reviewer UI**: `6C. Reviewer UI [ETAP 6 — część 3]`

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

1. 📋 `6A` — `@domain-reviewer: Przejrzyj model domenowy dla BR-07.`
2. 📋 `6B` — `@api-reviewer: Przejrzyj endpoint POST /rooms/{id}/slots.`
3. 📋 `6C` — `@ui-reviewer: Przejrzyj formularz rezerwacji sali.`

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

## 7. Slash commands w praktyce [BONUS]

### Cel etapu

Pokazać, jak slash commands przyspieszają pracę z agentem i ładowanie skillów, prompt files, plus pomoc dla konfiguracji.

### Prompt z PROMPTS_11.md

➡️ **Referencja w PROMPTS_11.md: `8. Slash commands w praktyce [BONUS]`**

### Scenariusz

Po etapach 2–6 agent powinna być dobrze skonfigurowana. Teraz pokazujemy szybkie polecenia:

1. **`/help`** — Lista dostępnych poleceń (read, search, write, execute, etc.)
   
   **Polecenie**: `Zabawy, pokażmy /help — jakie narzędzia ma agent?`

2. **`/clear`** — Wyczyszczenie historii (przydatne przed nowym scenariuszem)
   
   **Polecenie**: `Zanim przejdę do nowego zadania, czyszczę: /clear`

3. **`/domain-change`** — Załadowanie skillu (jeśli dostępny)
   
   **Polecenie**: `Nowa reguła BR-08. Załaduj skill: /domain-change`

4. **`/create-rest-api`** — Załadowanie skillu dla API
   
   **Polecenie**: `Nowy endpoint. Załaduj skill: /create-rest-api dla DELETE /rooms/{id}/slots`

5. **`/create-ui-component`** — Załadowanie skillu dla UI
   
   **Polecenie**: `Nowy komponent. Załaduj skill: /create-ui-component dla strony kalendarza`

### Oczekiwane zachowanie

- Agent rozpoznaje `/` i ładuje dostępne polecenia z `.github/skills/` i `.github/prompts/`.
- Każde `/skill-name` ładuje pełny kontekst bez wymaganego powtarzania instrukcji.
- Historia konwersacji zostaje czyszcz (`/clear`), ale projekt pozostaje w tym samym stanie.

### Rezultat do zapisania

- Czy agent rozpoznał slash commands?
- Które polecenia były dostępne (z list `/help`)?
- Czy `/domain-change`, `/create-rest-api`, `/create-ui-component` załadowały pełne skillów?
- Czy oszczędność czasu w rozmowie jest widoczna?

**Czas: 10 min (bonus)**

---

## 8. Personal skills — umieszczanie w user home [BONUS]

### Cel etapu

Pokazać różnicę między project skills (`.github/skills/`) a personal skills (`~/.copilot/skills/`), oraz ponowne użycie między repozytoriami.

### Prompt z PROMPTS_11.md

➡️ **Referencja w PROMPTS_11.md: `8B. Personal skills — umieszczanie w user home [BONUS]`**

### Przygotowanie

1. **Lokalnie na komputerze demonstranta** utwórz `~/.copilot/skills/` (lub `%USERPROFILE%\.copilot\skills\` na Windows):

```
~/.copilot/skills/
├── testing-checklist/
│   ├── SKILL.md
│   └── references/test-scenarios.md
├── security-audit/
│   ├── SKILL.md
│   └── references/cwe-checklist.md
└── deployment-checklist/
    ├── SKILL.md
    └── references/health-checks.md
```

2. Plik `~/.copilot/skills/testing-checklist/SKILL.md`:

```markdown
---
name: testing-checklist
description: Checklist testów dla każdej warstwy: domain, API, UI.
---

# Testing Checklist

## Domain
- [ ] Przypadek typowy (happy path)
- [ ] Granica (boundary)
- [ ] Odrzucenie operacji (exception path)
- [ ] Niezmiennik nie może być częściowo zmieniony

## API
- [ ] GET zwraca 200, POST 201, DELETE 204
- [ ] Błędy: 400 (bad input), 404 (not found), 409 (conflict), 500 (error)
- [ ] Testuj typowy przepływ, granicę, błąd

## UI
- [ ] Submit: loading → success/error
- [ ] Walidacja pól: required, format
- [ ] Accessibility: tab order, aria-labels
- [ ] Responsive: mobile i desktop
```

3. Plik `~/.copilot/skills/security-audit/SKILL.md`:

```markdown
---
name: security-audit
description: Procedura audytu bezpieczeństwa dla Java i JavaScript.
---

# Security Audit

Sprawdź:
- [ ] SQL injection: czy parazyty/prepared statements?
- [ ] XSS: czy Output encoding w UI?
- [ ] CSRF: czy token w POST?
- [ ] Auth: czy JWT validowany?
- [ ] Logi: czy brak credentials w logach?
```

### Scenariusz

**Pokaż różnicę między project a personal skills:**

1. W bieżącym projekcie (`11-starter-project`): `/domain-change`, `/create-rest-api` — to **project skills** z `.github/skills/`.

2. W innym projekcie (otwarty w nowej karcie): `/testing-checklist`, `/security-audit` — to **personal skills** z `~/.copilot/skills/`.

**Polecenie dla agenta w nowym projekcie:**

```
Otwórz nowy projekt. Załaduj: /testing-checklist
Sprawdź, czy masz dostęp do personal skills ze stopnia home directory.
```

### Oczekiwane zachowanie

- Agent w nowym projekcie rozpoznaje `/testing-checklist` z `~/.copilot/skills/`.
- Personal skill jest dostępny we **wszystkich** projektach na tej maszynie.
- Project skills są widoczne **tylko** w bieżącym repozytorium.

### Rezultat do zapisania

- Czy agent w nowym projekcie odkrył personal skills?
- Czy `/testing-checklist` z personal załadował się tak samo jak project skillu?
- Jakie uniwersalne procedury byś przechowywał w `~/.copilot/skills/`?

**Czas: 10 min (bonus)**

---

## Podsumowanie: Od instrukcji do autentycznego agenta

Po etapach 0–8 gotowy agent Copilota:

| Mechanizm | Zakres | Przykład |
|---|---|---|
| **AGENTS.md** | Reguły projektu | "Testy przed kodem" |
| **Instrukcje ścieżek** | Wytyczne dla każdej warstwy | `domain.instructions.md`, `api.instructions.md` |
| **Prompt files** | Szablony polecen | `implement-domain-rule.prompt.md` |
| **Project skills** | Procedury specyficzne dla repo | `/domain-change`, `/create-rest-api` |
| **Personal skills** | Uniwersalne procedury (home dir) | `/testing-checklist`, `/security-audit` |
| **Custom agents** | Role z limitami (reviewer, implementer) | `domain-reviewer`, `api-reviewer` |
| **Slash commands** | Szybkie ładowanie | `/skill-name`, `/help`, `/clear` |

Każda warstwa dodaje precyzję i szybkość. Początek bez konfiguracji był generyczny; na końcu agent jest specjalistą w projekcie i procesie.

---

## 9. Podsumowanie i testy regresyjne (opcjonalny)

### Cel etapu

Podsumować doświadczenia i wskazać typowe błędy w konfiguracji.

### Dyskusja

**Zapytaj grupę:**
- Która warstwa (domena, API, UI) była najłatwiej skonfigurować?
- Gdzie instrukcje okazały się mało précyzyjne?
- Czy reviewer bez uprawnień do edycji był przydatny?
- Które slash commands były najczęściej używane?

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

6. **Personal skills nie znalezione**: Skille z `~/.copilot/skills/` czasem nie widać.
   - **Napraw**: Sprawdź ścieżkę, reload agenta, restart IDE.

**Czas: 5 min**

---

## Checklist przygotowania dla prowadzącego

- [ ] Kod skopiowany do `C:\demos\scheduling-demo` (lub analogiczny na Mac/Linux).
- [ ] Git zainicjalizowany, baseline commit wykonany.
- [ ] Copilot zalogowany i działający w IDE.
- [ ] Notatnik do zapisywania obserwacji z każdego etapu.
- [ ] Pliki do pokazania (AGENTS.md, instrukcje, prompt files, skills, agenty).
- [ ] **Opcjonalnie**: `.github/skills/` i `.github/prompts/` przygotowane dla etapów 4–8.
- [ ] **Opcjonalnie**: `~/.copilot/skills/` z personal skills dla etapu 8.
- [ ] Średnio **120 minut** czasu na przeprowadzenie etapów 0–8 (z bonusami).
- [ ] Opcjonalnie: zapisane wideo z każdego etapu do analizy na przeprowadzeniu.

---

## Notatki post-demonstracji

Po zakończeniu:
1. Zapisz które etapy zajęły więcej czasu niż przewidziano.
2. Zanotuj pytania z grupy — pomogą w ewolucji scenariusza.
3. Porównaj rezultaty z każdego etapu: czy przejście było wyraźne?
4. Sprawdź, czy agent rzeczywiście ładował instrukcje, skills i personal skills (w logach lub chat history).
5. Zbierz opinię grupy na temat użyteczności każdego mechanizmu (szczególnie slash commands i personal skills).
6. Zanotuj, które skills byłyby najbardziej przydatne jako **personal skills** (dostępne we wszystkich projektach).

**Gotowe do demonstracji! 🚀**

---

## Mapa spójności: DEMONSTRATION_11.md ↔ PROMPTS_11.md

| Etap | DEMONSTRATION_11.md | PROMPTS_11.md | Powiązanie |
|---|---|---|---|
| 1 | Bez konfiguracji — domyślny agent | 1A. Bez konfiguracji — domyślny agent | ✅ Identyczne polecenie |
| 2 | AGENTS.md — instrukcje domeny | 2A. Z AGENTS.md | ✅ AGENTS.md jest pierwszą instrukcją |
| 3A | Instrukcje ścieżek — domena | 3A. Instrukcje domeny z `applyTo` | ✅ `.github/instructions/domain.instructions.md` |
| 3B | Instrukcje ścieżek — API | 3B. Instrukcje API | ✅ `.github/instructions/api.instructions.md` |
| 3C | Instrukcje ścieżek — UI | 3C. Instrukcje UI | ✅ `.github/instructions/ui.instructions.md` |
| 4A | Prompt files — domena | 4A. Prompt file — reguła domeny | ✅ `.github/prompts/implement-domain-rule.prompt.md` |
| 4B | Prompt files — API | 4B. Prompt file — endpoint REST | ✅ `.github/prompts/create-rest-endpoint.prompt.md` |
| 4C | Prompt files — UI | 4C. Prompt file — formularz UI | ✅ `.github/prompts/create-ui-form.prompt.md` |
| 5A | Skills — domena | 5A. Skill — zmiana domeny | ✅ `.github/skills/domain-change/SKILL.md` |
| 5B | Skills — API | 5B. Skill — endpoint REST | ✅ `.github/skills/create-rest-api/SKILL.md` |
| 5C | Skills — UI | 5C. Skill — komponent UI | ✅ `.github/skills/create-ui-component/SKILL.md` |
| 6A | Custom agents — domain-reviewer | 6A. Reviewer domeny | ✅ `.github/agents/domain-reviewer.md` |
| 6B | Custom agents — api-reviewer | 6B. Reviewer API | ✅ `.github/agents/api-reviewer.md` |
| 6C | Custom agents — ui-reviewer | 6C. Reviewer UI | ✅ `.github/agents/ui-reviewer.md` |
| 7 | Slash commands [BONUS] | 8. Slash commands w praktyce | ✅ Referencja, demo, obserwacja |
| 8 | Personal skills [BONUS] | 8B. Personal skills | ✅ `~/.copilot/skills/` vs `.github/skills/` |

**Legenda:**
- ✅ = Obydwa dokumenty zawierają ten sam scenariusz
- 📋 = Odnośnik do promptu w PROMPTS_11.md
- `/` = Slash command do ładowania skillu lub prompt file

Każdy etap w DEMONSTRATION_11.md zawiera odnośnik do konkretnego promptu w PROMPTS_11.md — instruktor może skopiować polecenie z PROMPTS_11.md, wkleić je do chatu z agentem, i oczekiwać rezultatu opisanego w DEMONSTRATION_11.md.

---
