# Prompts do demonstracji — Instructions, Prompts, Skills i Agents

Instruktor używa tych promptów podczas demo wykładu 11. Każdy prompt jest niezależny — można go wprowadzić do projektu demo bez historii wcześniejszych rozmów.

---

## 1A. Bez konfiguracji — domyślny agent [ETAP 1]

**Cel**: Pokazać, jak agent działa bez instrukcji projektowych.

**Polecenie dla agenta:**
```
Dodaj regułę BR-07 do modelu harmonogramu: 
aktywne wydarzenia w tej samej sali nie mogą się nakładać.
Nie zmieniaj publicznego API klasy DaySchedule.
Najpierw pokaż plan, potem implementuj i uruchom testy.
```

**Alternatywnie — z slash commands:**
```
Zaznacz DaySchedule.java, potem:
/explain [by zrozumieć obecny kod]
Następnie opisz zadanie jak wyżej.
```

**Obserwuj**:
- Jakie pliki agent zaproponuje zmienić?
- Czy wspomni o testach przed implementacją?
- Czy będzie wiedzieć o semantyce [start, end)?

---

## 2A. Z AGENTS.md — instrukcje domeny [ETAP 2]

**Przygotowanie**: Utwórz `AGENTS.md` w projekcie.

**Polecenie dla agenta:**
```
Projekt ma AGENTS.md w katalogu głównym. Zapoznaj się z nim.
Teraz dodaj regułę BR-07 do modelu harmonogramu: 
aktywne wydarzenia w tej samej sali nie mogą się nakładać.
Najpierw pokaż plan, potem implementuj i uruchom testy.
```

**Z slash commands:**
```
1. Zaznacz DaySchedule.java
2. /explain — aby agent rozumie kontekst
3. Potem poproś o dodanie reguły BR-07
4. Po implementacji: /tests — aby wygenerował testy
5. /fix — aby sprawdził błędy
```

**Obserwuj**:
- Czy agent referencjonuje AGENTS.md?
- Czy zaproponuje testy **przed** kodem?
- Czy będzie pytać o niespójności?

---

## 3A. Instrukcje domeny z `applyTo` [ETAP 3 — część 1]

**Przygotowanie**: Utwórz `.github/instructions/domain.instructions.md`.

**Polecenie dla agenta:**
```
Projekt ma instrukcje w .github/instructions. Zapoznaj się.
Dodaj regułę BR-07: aktywne wydarzenia w tej samej sali nie nakładają się.
Pokaż plan, implementuj, testy.
```

**Obserwuj**:
- Czy agent załaduje `.github/instructions/domain.instructions.md`?
- Jak zmienił się plan względem etapu 2?

---

## 3B. Instrukcje API [ETAP 3 — część 2]

**Przygotowanie**: Utwórz `.github/instructions/api.instructions.md`.

**Polecenie dla agenta:**
```
Projekt ma instrukcje REST API w .github/instructions/api.instructions.md.
Dodaj endpoint REST POST /rooms/{id}/slots, który tworzy rezerwację sali.
Zwróć 201 i reprezentację slotu.
Najpierw pokaż plan, testuj: typowy przepływ, granica, błąd (409 conflict).
Uruchom testy i pokaż wynik.
```

**Obserwuj**:
- Czy agent zna konwencje HTTP (statusy, DTOs)?
- Jak znam ma zostać walidacja?
- Czy zaproponuje testy kontraktowe?

---

## 3C. Instrukcje UI [ETAP 3 — część 3]

**Przygotowanie**: Utwórz `.github/instructions/ui.instructions.md`.

**Polecenie dla agenta:**
```
Projekt ma instrukcje UI w .github/instructions/ui.instructions.md.
Dodaj formularz do rezerwacji sali.
Pola: "Sala", "Data", "Godzina start", "Godzina end".
Submit: POST na /rooms/{id}/slots.
Pokaż sukces lub błąd.
Najpierw pokaż plan, implementuj, scenariusze testowe.
```

**Obserwuj**:
- Czy agent wspomni o shadcn/ui, Tailwind, accessibility?
- Czy zaproponuje React Hook Form?
- Jak będzie obsługiwać loading/error?

---

## 4A. Prompt file — reguła domeny [ETAP 4 — część 1]

**Przygotowanie**: Utwórz `.github/prompts/implement-domain-rule.prompt.md`.

**Polecenie dla agenta:**
```
Użyj prompt file z .github/prompts/implement-domain-rule.prompt.md.
ruleId = BR-07
```

**Obserwuj**:
- Czy agent znalazł i załadował prompt file?
- Czy wynik przypomina etap 3A, czy jest bardziej spójny?
- Jaki zaoszczędzony czas?

---

## 4B. Prompt file — endpoint REST [ETAP 4 — część 2]

**Przygotowanie**: Utwórz `.github/prompts/create-rest-endpoint.prompt.md`.

**Polecenie dla agenta:**
```
Użyj prompt file create-rest-endpoint.prompt.md.
method = POST
path = /rooms/{id}/slots
```

**Obserwuj**:
- Czy plan z prompt file przypomina etap 3B?
- Różnice w procedurze?

---

## 4C. Prompt file — formularz UI [ETAP 4 — część 3]

**Przygotowanie**: Utwórz `.github/prompts/create-ui-form.prompt.md`.

**Polecenie dla agenta:**
```
Użyj prompt file create-ui-form.prompt.md.
feature = room-booking
fields = room, date, start, end
endpoint = /rooms/{id}/slots
```

**Obserwuj**:
- Jak prompt file wpłynął na procedurę względem etapu 3C?

---

## 5A. Skill — zmiana domeny [ETAP 5 — część 1]

**Przygotowanie**: Skopiuj `.github/skills/domain-change/` z `11-agent-customization` lub utwórz nowy.

**Polecenie dla agenta:**
```
Użyj skillu domain-change dla reguły BR-07.
```

**Z slash commands:**
```
1. Zaznacz kod w DaySchedule (metodę schedule)
2. /explain — aby agent wie co zmienia
3. /tests — aby wygenerował test case dla BR-07
4. Następnie: Użyj skillu domain-change
5. Po wykonaniu: /doc — aby dodał dokumentację
```

**Obserwuj**:
- Czy agent załadował plik SKILL.md i referencje?
- Jakie pliki z `references/` wykorzystał?
- Czy różni się od prompt file (etap 4A)?
- Jaka jest rola procedury w SKILL.md względem instrukcji?

---

## 5B. Skill — endpoint REST [ETAP 5 — część 2]

**Przygotowanie**: Utwórz `.github/skills/create-rest-api/SKILL.md`.

**Polecenie dla agenta:**
```
Użyj skillu create-rest-api dla POST /rooms/{id}/slots.
```

**Obserwuj**:
- Czy skill zmienił podejście względem etapu 4B?
- Jakie zasoby z `references/` wciągnął agent?

---

## 5C. Skill — komponent UI [ETAP 5 — część 3]

**Przygotowanie**: Utwórz `.github/skills/create-ui-component/SKILL.md`.

**Polecenie dla agenta:**
```
Użyj skillu create-ui-component dla formularza rezerwacji sali.
```

**Obserwuj**:
- Jak skill wpłynął na komponent?
- Czy odwołuje się do `references/shadcn-components.md`?

---

## 6A. Reviewer domeny [ETAP 6 — część 1]

**Przygotowanie**: Utwórz `.github/agents/domain-reviewer.md` z `11-agent-customization` lub stwórz nowy.

**Scenariusz**: Po etapie 5A agent wprowadził BR-07.

**Polecenie dla agenta:**
```
Jesteś domain-reviewer. Przejrzyj model domenowy dla reguły BR-07.
```

**Obserwuj**:
- Czy reviewer czyta kod bez edycji?
- Jakie problemy znalazł?
- Czy są spójne z instrukcjami domeny?
- Czy reviewer bez uprawnień do edycji jest przydatny?

---

## 6B. Reviewer API [ETAP 6 — część 2]

**Przygotowanie**: Utwórz `.github/agents/api-reviewer.md`.

**Scenariusz**: Po etapie 5B agent wprowadził endpoint.

**Polecenie dla agenta:**
```
Jesteś api-reviewer. Przejrzyj endpoint POST /rooms/{id}/slots.
```

**Obserwuj**:
- Czy reviewer fokusuje się na statusach HTTP, DTOs, walidacji?
- Jakie są rekomendacje?
- Czy ignoruje warstwy spoza API?

---

## 6C. Reviewer UI [ETAP 6 — część 3]

**Przygotowanie**: Utwórz `.github/agents/ui-reviewer.md`.

**Scenariusz**: Po etapie 5C agent wprowadził formularz.

**Polecenie dla agenta:**
```
Jesteś ui-reviewer. Przejrzyj formularz rezerwacji sali.
```

**Obserwuj**:
- Czy reviewer myśli o komponenty shadcn, responsive, accessibility?
- Jakie problemy znalazł?
- Czy są istotne dla UI?

---

## 7. Porównanie trzech reviewerów (opcjonalne)

**Polecenie dla agenta / instruktora:**
```
Porównaj wyniki trzech reviewerów (domain, api, ui) dla tego samego zadania.
Gdzie się pokrywają? Jakie mają odrębne zakresy?
Czy reviewer bez edycji jest bardziej rzetelny?
```

**Obserwuj**:
- Czy zakresy są wyraźnie rozdzielone?
- Czy są duplikaty?
- Czy każdy reviewer dodaje wartość?

---

## 8. Slash commands w praktyce [BONUS]

**Cel**: Pokazać jak slash commands przyspieszają pracę z agenta, plus wołanie skillów i prompt files.

---

## 8B. Personal skills — umieszczanie w user home [BONUS]

**Cel**: Pokazać różnicę między project skills a personal skills, oraz ponowne użycie między repozytoriami.

**Scenariusz:**

Skills można trzymać w dwóch miejscach:

1. **Project skill** — `.github/skills/` (lub `.claude/skills/`, `.agents/skills/`)
   - Dostępny tylko w tym repozytorium
   - Użycie: reguły specyficzne (np. `domain-change` dla konkretnego projektu)

2. **Personal skill** — `~/.copilot/skills/` (lub `~/.agents/skills/` w home directory)
   - Dostępny we wszystkich projektach na tej maszynie
   - Użycie: uniwersalne procedury (security audit, testing framework, deployment)

**Przykład:**

Zamiast duplikować `testing-checklist` w każdym repozytorium:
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

Teraz wszystkie repozytoria mogą wołać: `/testing-checklist`, `/security-audit`, `/deployment-checklist`.

**Obserwuj**:
- Czy agent odkrywa personal skills z `~/.copilot/skills/`?
- Czy jest różnica w szybkości ładowania project vs. personal?
- Jakie uniwersalne procedury byś przechowywał w `~/.copilot/skills/`?

---

**Cel**: Pokazać jak slash commands przyspieszają pracę z agenta, plus wołanie skillów i prompt files.

**Scenariusz:**

Zamiast pisać długie polecenia, możesz używać slash commands:

```
Zaznacz kod (np. TimeSlot.java lub DaySchedule.java)
/explain — agent wyjaśnia obecny kod
/tests — agent generuje testy
/fix — agent sugeruje poprawki
/doc — agent dodaje dokumentację
```

**Po utworzeniu skillów i prompt files — możesz je wołać z `/`:**

```
/domain-change — zaladuj skill do zmiany w modelu domenowym
/create-rest-api — zaladuj skill do tworzenia endpointa REST
/create-ui-component — zaladuj skill do tworzenia komponentu UI
/implement-business-rule — uruchom prompt file dla reguły biznesowej
/create-rest-endpoint — uruchom prompt file dla endpointa
/create-ui-form — uruchom prompt file dla formularza
```

**Porównanie:**

| Tradycyjnie | Z slash commands |
|---|---|
| "Użyj skillu domain-change..." | `/domain-change` |
| "Załaduj prompt file implement-business-rule..." | `/implement-business-rule` |
| "Wyjaśnij tę metodę..." | `/explain` |
| "Wygeneruj testy do tego kodu..." | `/tests` |

**Obserwuj**:
- Czy agent szybciej odpowiada na slash commands?
- Czy rezultat jest bardziej precyzyjny?
- Które komendy są najprzydatniejsze?
- Czy `/skill-name` i `/prompt-name` rzeczywiście zaladowują te zasoby?

---

## Szablon dla własnych promptów

Każdy prompt powinien zawierać:
1. **Cel**: Co chcemy zademonstrować?
2. **Przygotowanie**: Jakie pliki trzeba utworzyć przed?
3. **Polecenie**: Dokładny tekst dla agenta.
4. **Slash commands** (opcjonalnie): Jak przyspieszyć z `/explain`, `/tests`, `/fix`, `/doc`.
5. **Obserwuj**: Na co zwrócić uwagę grupy.

---

## Notatki dla instruktora

- Każdy prompt jest niezależny — można go powtórzyć bez historii.
- Między etapami przywróć projekt: `git restore .`, `git clean -fd`.
- Zanotuj różnice w wyniku między etapami — to jest sekretem demonstracji.
- Jeśli coś nie zadziała: skopiuj prompt, zawrzyj i otwórz Chat ponownie.
- Pytaj grupę po każdym etapie: "Jaką różnicę widzisz?"
- **Slash commands**: Pokaż jak oszczędzają czas — `/tests` zamiast opisywać "wygeneruj testy".

