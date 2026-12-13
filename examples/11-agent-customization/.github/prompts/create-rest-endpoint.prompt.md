---
description: Utwórz endpoint REST z testami kontraktowymi
agent: agent
---

Utwórz endpoint `${input:method} ${input:path}`.

1. Zdefiniuj request (input) i response (output) DTOs.
2. Reguły walidacji w domain, obsługa błędów HTTP: 400, 404, 409, 500.
3. Przedstaw kontrakt endpointa (method, path, DTOs, response codes).
4. Implementuj metodę kontrolera z wstrzykiwaniem zależności.
5. Testy: typowy przepływ, granica, błąd.
6. Uruchom testy modułu i pokaż wynik.

Podaj: kontrakt, kod, testy, dowód działania.
