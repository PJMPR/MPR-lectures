# Wykład 10 — Context Engineering

## Cel i zakres

Wykład pokazuje metodyczną pracę z GitHub Copilotem w IntelliJ IDEA: Prompt Engineering, projektowanie kontekstu, ograniczenia okna kontekstowego, jakość wiedzy, dokumentację repozytorium i kontrolowany cykl pracy agenta. Wszystkie przykłady korzystają z domeny organizacji harmonogramu konwentu.

## Plan 90 minut

- Prompt Engineering — 10 min
- przejście do Context Engineering — 10 min
- anatomia kontekstu — 10 min
- okno kontekstowe — 10 min
- Copilot i źródła kontekstu — 10 min
- metodyka, dokumentacja i jakość — 15 min
- demonstracje 1–3 — 20 min
- podsumowanie — 5 min

## Przygotowanie

1. Otwórz `examples/10-context-engineering` z JDK 21.
2. Uruchom `mvn test`.
3. Otwórz stronę wykładu i tryb slajdów.
4. Przygotuj czyste kopie projektu dla trzech porównań.
5. Przeczytaj `demo/INSTRUCTOR_GUIDE.md`, który zawiera komplet promptów, kroków, kryteriów i pytań.

## Prowadzenie

Zacznij od trzech wersji promptu. Następnie pokaż, że brak semantyki `[start, end)` i właściciela reguły nie może zostać naprawiony samą stylistyką polecenia. Przy anatomii kontekstu rozróżnij dostęp agenta od treści przekazanej modelowi. Diagramy okna i kompresji są poglądowe.

Przy Copilocie korzystaj wyłącznie z funkcji potwierdzonych dla JetBrains: Ask, Plan, Edit, Agent, jawne dołączanie źródeł oraz wyniki narzędzi. Szczegóły instrukcji repozytorium, Prompt Files, Skills, Custom Agents i MCP tylko zapowiedz jako temat kolejnych wykładów.

W części praktycznej mierz wynik zamiast przewidywać zwycięzcę wariantu: użyte źródła, poprawność reguł, zakres diffu, testy, interwencje i czas. Zakończ pokazaniem, że dokumentacja, kod i testy mogą się różnić, a agent ma ujawnić konflikt i poprosić człowieka o decyzję.

## Źródła

- https://docs.github.com/en/copilot/how-tos/copilot-in-your-ide/chat-with-copilot/chat-in-ide?tool=jetbrains
- https://docs.github.com/en/copilot/how-tos/copilot-in-your-ide/use-copilot-agents/use-plan-mode?tool=jetbrains
- https://docs.github.com/en/copilot/reference/customization-cheat-sheet
- https://www.anthropic.com/research/effective-context-engineering-for-ai-agents
