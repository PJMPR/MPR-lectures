# Wykład 11 — notatki prowadzącego

## Teza wykładu

Repozytorium może przechowywać nie tylko kod, lecz także zasady pracy agenta. Właściwy mechanizm zależy od częstotliwości, zakresu i sposobu uruchomienia reguły.

## Demonstracja

### 1. Instrukcje

Poproś agenta o dodanie walidacji konfliktu sal. Po odpowiedzi wskaż, które decyzje wynikają z `AGENTS.md`: JDK 21, niezmienniki w domenie, testy przed zmianą produkcyjną i brak nowych zależności.

### 2. Prompt file

Uruchom `.github/prompts/implement-business-rule.prompt.md` z identyfikatorem reguły. Zwróć uwagę, że prompt opisuje jedno zadanie i ma jawny format rezultatu.

### 3. Skill

Poproś o analizę zmiany domenowej. Agent powinien dobrać `.github/skills/domain-change/SKILL.md`, przeczytać checklistę i wykonać kroki tylko wtedy, gdy zadanie pasuje do opisu.

### 4. Custom agent

Wybierz `.github/agents/domain-reviewer.md`. Agent ma wykonać przegląd bez edycji. Jeśli klient nie obsługuje tego formatu, pokaż plik jako projekt konfiguracji i wykonaj te same instrukcje ręcznie.

## Pytania do studentów

- Dlaczego szczegółowa procedura wydania nie powinna zajmować miejsca w instrukcjach zawsze aktywnych?
- Co stanie się, gdy instrukcja katalogowa przeczy instrukcji głównej?
- Które ograniczenia powinny być sprawdzane przez CI, a nie tylko opisane dla modelu?
- Jak udowodnić, że agent użył właściwego skillu?

## Kryteria udanej konfiguracji

- reguły są krótkie, jednoznaczne i możliwe do sprawdzenia,
- zakres pliku odpowiada zakresowi reguły,
- procedury zadaniowe nie obciążają każdego wywołania,
- agent ma tylko narzędzia potrzebne do roli,
- test lub CI egzekwuje najważniejsze wymagania.

