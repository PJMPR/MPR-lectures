# Wykład 11 — Instructions, Prompts, Skills i Agents

## Cel i zakres

Wykład pokazuje, jak przenieść powtarzalne ustalenia z czatu do repozytorium dla trzech warstw: modelu domenowego, REST API i interfejsu użytkownika. Studenci rozróżniają instrukcje projektowe, prompt files, Agent Skills i custom agents, dobierają mechanizm do problemu oraz sprawdzają, czy agent rzeczywiście przestrzega reguł dla każdej warstwy.

## Plan 90 minut

- od jednorazowego promptu do konfiguracji repozytorium — 5 min
- instrukcje projektowe: Domain + API + UI — 15 min
- prompt files dla trzech warstw — 15 min
- Agent Skills z decyzjami — 15 min
- custom agents i ograniczanie narzędzi — 15 min
- demonstracja oraz testowanie konfiguracji — 10 min
- podsumowanie — 5 min

## Przygotowanie

1. Otwórz `examples/11-agent-customization`.
2. Pokaż drzewo katalogów, zanim otworzysz zawartość plików.
3. Otwórz stronę wykładu i uruchom tryb slajdów.
4. Przygotuj GitHub Copilot Chat lub innego agenta obsługującego `AGENTS.md` i Agent Skills.
5. Sprawdź bieżące wsparcie funkcji dla używanego klienta. Część funkcji Copilota może pozostawać w public preview.

## Prowadzenie

Zacznij od pytania: „Które zdanie powinno obowiązywać zawsze, a które tylko podczas code review? A gdy pracujemy nad API albo interfejsem?". Na tej podstawie zbuduj macierz wyboru mechanizmu dla trzech warstw. Podkreśl, że plik w repozytorium nie staje się automatycznie regułą dla każdego narzędzia. Klient musi go odkrywać i dołączać do kontekstu.

W demonstracji użyj tego samego scenariusza dla trzech warstw:
1. DOMENA (BR-07): Rezerwacja sali bez konfliktów.
2. API: Endpoint POST /rooms/{id}/slots.
3. UI: Formularz „Zarezerwuj salę".

Najpierw uruchom zadanie bez konfiguracji, potem z AGENTS.md dla domeny, następnie użyj api.instructions.md dla endpointa, ui.instructions.md dla formularza. Na koniec uruchom prompt files i skills dla każdej warstwy. Porównaj zakres zmian, użyte źródła, wykonane testy i naruszenia ograniczeń w wynikach trzech reviewerów.

## Źródła

- https://docs.github.com/en/copilot/reference/customization-cheat-sheet
- https://docs.github.com/en/copilot/concepts/customizations/comparing-customizations
- https://docs.github.com/en/copilot/concepts/prompting/response-customization
- https://docs.github.com/en/copilot/how-tos/copilot-on-github/customize-copilot/customize-cloud-agent/add-skills
- https://developers.openai.com/api/docs/guides/latest-model#using-agentsmd

