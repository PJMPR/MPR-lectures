# Przykład do wykładu 11 — Instructions, Prompts, Skills i Agents

Katalog pokazuje sześć sposobów konfiguracji agenta w repozytorium dla trzech warstw: Domena, API, UI.

## Struktura

### AGENTS.md
- `AGENTS.md` — reguły obowiązujące dla całego projektu (domena).

### Instrukcje ścieżek (`.github/instructions/`)
- `domain.instructions.md` — reguły dla `src/**/domain/**/*.java`.
- `api.instructions.md` — reguły dla `src/**/api/**/*.java`.
- `ui.instructions.md` — reguły dla `src/**/frontend/**/*.tsx`.

### Prompt files (`.github/prompts/`)
- `implement-business-rule.prompt.md` — powtarzalne polecenie dla reguł domeny.
- `create-rest-endpoint.prompt.md` — powtarzalne polecenie dla endpointów API.
- `create-ui-form.prompt.md` — powtarzalne polecenie dla formularzy UI.

### Skills (`.github/skills/`)
- `domain-change/SKILL.md` — procedura dla zmian w modelu domenowym.
- `create-rest-api/SKILL.md` — procedura dla tworzenia endpointów REST.
- `create-ui-component/SKILL.md` — procedura dla tworzenia komponentów UI.

### Custom agents (`.github/agents/`)
- `domain-reviewer.md` — recenzent modelu domenowego (read-only).
- `api-reviewer.md` — recenzent REST API (read-only).
- `ui-reviewer.md` — recenzent interfejsu UI (read-only).

## Użycie

Wsparcie lokalizacji i pól zależy od klienta. Przed demonstracją sprawdź aktualną tabelę wsparcia GitHub Copilot.

## Scenariusz demonstracyjny

Wszystkie warstwy (domena, API, UI) pracują na tym samym problemie:
- **Domena**: Reguła BR-07 — "Aktywne wydarzenia w tej samej sali nie mogą się nakładać".
- **API**: Endpoint `POST /rooms/{id}/slots` tworzy rezerwację sali.
- **UI**: Formularz "Zarezerwuj salę" z wyborem daty i przedziału czasu.

Demonstracja pokazuje 7 etapów konfiguracji agenta, od braku instrukcji po custom agents z limitami.


