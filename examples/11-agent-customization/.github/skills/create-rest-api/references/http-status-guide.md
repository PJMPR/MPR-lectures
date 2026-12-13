# HTTP Status Codes — API REST

Przewodnik do wyboru odpowiedniego statusu HTTP dla każdego scenariusza.

## Sukcesy (2xx)

| Status | Znaczenie | Użycie |
|--------|-----------|--------|
| 200 | OK | GET zwraca dane. POST/PUT/DELETE z response body. |
| 201 | Created | POST tworzy nowy zasób, `Location` header wskazuje nowy URI. |
| 204 | No Content | DELETE bez response body. POST/PUT bez zwracanego ciała. |
| 206 | Partial Content | GET z `Range` header dla streameowanych danych. |

## Błędy klienta (4xx)

| Status | Znaczenie | Użycie |
|--------|-----------|--------|
| 400 | Bad Request | Request nie spełnia schematu (zły JSON, brakujące pole, zły format). |
| 401 | Unauthorized | Brak autentykacji lub autentykacja wygasła. |
| 403 | Forbidden | Użytkownik autentykowany, ale bez uprawnień. |
| 404 | Not Found | Zasób nie istnieje. |
| 409 | Conflict | Stan konfliktu: duplikat, naruszenie constraint (np. sala zajęta). |
| 422 | Unprocessable Entity | Request syntaktycznie OK, ale biznesowa reguła go odrzuca. |

## Błędy serwera (5xx)

| Status | Znaczenie | Użycie |
|--------|-----------|--------|
| 500 | Internal Server Error | Nieoczekiwany błąd na serwerze. Zaloguj, zwróć generic message. |
| 503 | Service Unavailable | Serwis tymczasowo niedostępny (maintenance). |

## Wariacjach dla tego projektu

- **201 vs 200**: POST zawsze zwraca 201 (Created), nawet jeśli zwraca `Location` i body.
- **400 vs 422**: 400 dla błędów schematu, 422 dla błędów biznesowych (np. konflikt sali).
- **404 vs 409**: 404 gdy ID zasobu nie istnieje, 409 gdy konflikt danych (np. sala zajęta w danym czasie).
