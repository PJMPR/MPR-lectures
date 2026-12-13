---
name: create-rest-api
description: Tworzy endpoint REST z DTOs, walidacją i testami kontraktowymi.
---

# Endpoint REST

1. Zdefiniuj request (input) i response (output) DTOs z walidacją JSR-303.
2. Reguły walidacji w domain, obsługa błędów HTTP: 400, 404, 409, 500.
3. Przedstaw kontrakt endpointa (method, path, DTOs, response codes).
4. Implementuj metodę kontrolera z wstrzykiwaniem zależności (@RestController, @PostMapping, @RequestBody).
5. Testy: typowy przepływ (happy path), granica, błąd (409 conflict, 400 validation).
6. Uruchom testy i sprawdź diff.

Załącznik: `references/http-status-guide.md` objaśnia statusy HTTP i ich zastosowanie.
