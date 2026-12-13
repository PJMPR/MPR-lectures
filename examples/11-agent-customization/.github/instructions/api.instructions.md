---
applyTo: "src/**/api/**/*.java,src/test/**/api/**/*.java"
---

# API REST

- Status 200 tylko dla GET z danymi; 201 dla POST; 204 dla DELETE; 206 dla partial.
- Błędy: 400 (bad request), 404 (not found), 409 (conflict), 500 (internal error).
- Każdy endpoint zwraca explicit response class (DTO), nie surowy model.
- Walidacja: JSR-303 (Bean Validation) w DTOs, logika biznesowa w domain.
- PUT całe zasoby, PATCH tylko zmianę; unika konfliktów.
- Testuj każdy endpoint: typowy przepływ, granica, błąd.
