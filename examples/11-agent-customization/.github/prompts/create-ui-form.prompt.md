---
description: Utwórz formularz UI z validacją i obsługą błędów
agent: agent
---

Utwórz formularz dla `${input:feature}`.

1. Komponenty: React Hook Form + shadcn/ui (Button, Card, Form, Input, Dialog).
2. Pola: ${input:fields}.
3. Validacja: wymagane pola, formaty, error messages dla każdego pola.
4. Submit: POST do `${input:endpoint}`, obsługa loading/success/error.
5. UI: spinner na czas submitu, komunikat sukcesu, komunikat błędu z szczegółami.
6. Accessibility: aria-labels, semantic HTML, keyboard navigation.

Podaj: kod komponentu, scenariusze testowe, jak testować accessibility.
