# Wykład 09 — GitHub Copilot w IntelliJ IDEA

## Informacje organizacyjne

**Temat:** programowanie wspomagane AI w projekcie Java  
**IDE:** IntelliJ IDEA z oficjalną wtyczką GitHub Copilot  
**Materiał na stronie:** `site/lectures/09-github-copilot-intellij.html`  
**Kod:** `examples/09-copilot-intellij`  
**Orientacyjny czas:** 90 minut  
**Tryb:** wykład z demonstracją na żywo

## Główna myśl

Copilot skraca drogę od dobrze opisanego zadania do propozycji implementacji, ale nie przejmuje odpowiedzialności za reguły domenowe, bezpieczeństwo ani jakość. Student powinien umieć dobrać tryb pracy, ograniczyć zakres i zweryfikować wynik.

## Przygotowanie przed zajęciami

1. Otwórz `examples/09-copilot-intellij` jako projekt Maven.
2. Uruchom `mvn test` i pozostaw celowo nieprzechodzący test.
3. Otwórz panel Copilot Chat oraz widok Git diff.

## Przebieg

### 1. Problem i model mentalny — 10 minut

Pokaż, że model generuje prawdopodobną odpowiedź z dostępnego kontekstu. Zapytaj, dlaczego kompilacja nie dowodzi zgodności z regułą biznesową.

### 2. Podpowiedzi inline — 10 minut

Porównaj sugestię wywołaną ogólną nazwą z sugestią po dodaniu precyzyjnej nazwy i komentarza z regułą. Odrzuć pierwszą niepasującą sugestię zamiast dopasowywać do niej kod.

### 3. Ask, Plan, Edit i Agent — 15 minut

Omów poziom autonomii i odpowiedzialność programisty. Ask służy do zrozumienia, Plan do uzgodnienia podejścia, Edit do kontrolowanego zestawu plików, a Agent do wykonania wieloetapowego zadania.

### 4. Koszty i dobór modelu — 15 minut

Wyjaśnij zmianę z premium requests na AI credits obowiązującą w bieżących planach od 1 czerwca 2026. Jeden AI credit odpowiada 0,01 USD. Pokaż limity planów indywidualnych: Pro 1 500, Pro+ 7 000 i Max 20 000 credits miesięcznie. Zaznacz, że wartość flex allotment może się zmieniać.

Omów rodziny modeli na osobnych slajdach:

- OpenAI: lekkie modele Luna, uniwersalna Terra, Codex do implementacji oraz Sol i Astra do trudnych zadań,
- Anthropic: Haiku do prostych pytań, Sonnet do Plan i Agent, Opus do głębokiego rozumowania oraz Fable do długiej pracy autonomicznej,
- Google: Gemini Flash do Ask, Hydrogen do szybkiego użycia narzędzi, Argon do złożonego kodu i Carbon do secure coding,
- Microsoft: MAI Code 2 Flash do najtańszych pytań i MAI Code 2 jako ekonomiczna opcja do Plan oraz Agent,
- xAI i Moonshot: Grok do złożonych workflow oraz Kimi do dużego kontekstu i analizy repozytorium.

Na slajdzie porównawczym pokaż, że nie istnieje jeden najlepszy model. Punkt startowy zależy od zadania:

- Ask: MAI Code 2 Flash, GPT-6 Luna albo Claude Haiku,
- Plan małej zmiany: MAI Code 2 lub GPT-6.1 Terra,
- plan architektury: GPT-6.1 Sol, Gemini Argon albo Claude Opus,
- typowy Agent: GPT-6.1 Terra, MAI Code 2, Codex, Claude Sonnet lub Gemini Hydrogen,
- długi Agent: Grok, Kimi, GPT-5.6 Sol lub Claude Fable.

Podkreśl, że Agent wykonuje wiele wywołań modelu. Długa historia, duży kontekst i obszerny output zwiększają koszt.

### 5. Anatomia promptu — 10 minut

Zbuduj prompt z celem, kontekstem, regułami, zakresem oraz weryfikacją. Poproś studentów o wskazanie elementu, który najbardziej ogranicza ryzyko zbędnych zmian.

### 6. Demonstracja — 20 minut

Przejdź przez prompty z README projektu. Po każdym kroku pokaż, jaki kontekst wykorzystał Copilot. Przed uruchomieniem agenta przeczytaj plan. Po zmianie przejrzyj diff, uruchom testy i usuń ewentualne zmiany poza zakresem.

### 7. Bezpieczeństwo, koszt i podsumowanie — 10 minut

Omów sekrety, dane osobowe, polecenia terminala, politykę organizacji i ograniczenia testów generowanych przez ten sam model. Pokaż, jak nowa rozmowa po zmianie tematu i ograniczenie zakresu Agenta zmniejszają zużycie tokenów. Zakończ dwiema zasadami: autor commita odpowiada za cały kod w commicie, a wybrany model powinien być najtańszym, który niezawodnie wykona zadanie.

## Rezultat

Student potrafi dobrać tryb pracy Copilota, sformułować sprawdzalne zadanie, przejrzeć diff i zweryfikować wynik testami.
