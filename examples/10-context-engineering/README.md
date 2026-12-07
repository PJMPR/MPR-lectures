# Laboratorium 10: Context Engineering

Mały, wykonywalny przykład pracy z agentem AI w granicach dwóch Bounded Contextów.

```text
Registration Context                Program Context
AttendeeRegistered  ── kontrakt ──> RegistrationEventTranslator ──> SpeakerCandidate
```

## Przygotowanie

1. Otwórz katalog jako projekt Maven.
2. Ustaw JDK 17 lub nowszy.
3. Uruchom `mvn test`.
4. Otwórz Git diff oraz pliki wskazane w promptach.

`mvn test` ma początkowo zakończyć się niepowodzeniem. Test `DisplayNameTest` opisuje regułę, której implementacja jeszcze nie egzekwuje. To celowy punkt startowy do demonstracji kontrolowanego workflow.

## Cel zadania

Model Programu nie może przyjąć pustej ani składającej się wyłącznie ze spacji nazwy wyświetlanej. Reguła należy do lokalnego modelu `Program`, a nie do kontraktu `Registration`.

## Prompt 1 — Ask, bez edycji

```text
Przeanalizuj projekt 10-context-engineering bez modyfikowania plików.
Wyjaśnij, dlaczego DisplayNameTest nie przechodzi, wskaż właściciela
reguły oraz pliki i metody, na których opierasz odpowiedź.
Nie proponuj jeszcze kodu.
```

## Prompt 2 — Plan

```text
Przygotuj minimalny plan naprawy walidacji DisplayName.
Zakres: lokalny model Program i jego testy.
Nie zmieniaj AttendeeRegistered, RegistrationEventTranslator,
publicznych kontraktów ani pom.xml. Nie implementuj jeszcze.
Wymień pliki, ryzyka i komendę weryfikującą.
```

## Prompt 3 — Implementacja

```text
Zaimplementuj zaakceptowany plan. Zmień tylko DisplayName.java
i potrzebne testy domenowe. Odrzuć null oraz blank, a poprawną
wartość przytnij zewnętrznie. Nie rozszerzaj zakresu.
Uruchom mvn test i pokaż listę plików, wynik testów oraz diff.
```

## Prompt 4 — Review

```text
Przejrzyj diff bez kolejnych zmian. Sprawdź, czy reguła pozostała
w Program Context, czy kontrakt Registration nie został naruszony
i czy testy obejmują null, blank oraz wartość z odstępami.
Wskaż ewentualne ryzyka.
```

## Zadanie rozszerzające

Dodaj lokalny przypadek użycia `SpeakerCandidateFactory`, który tworzy kandydata z kontraktu rejestracji. Najpierw przygotuj mapę plików i granic. Nie przenoś `ticketType` do modelu Programu i nie dodawaj biblioteki.

## Kryterium ukończenia

- `mvn test` przechodzi,
- zmiana obejmuje tylko uzgodnione pliki,
- `DisplayName` odrzuca `null` i blank oraz normalizuje odstępy,
- `ticketType` pozostaje po stronie Registration,
- student potrafi uzasadnić każdą linię diffu.
