# GitHub Copilot – personalizacja pracy agenta AI

## Konspekt wykładu i prompty dla Codex Agenta

**Domena:** harmonogramowanie wydarzeń konwentu fanów fantastyki.  
**Technologie:** Java, Spring Boot, DDD, Gradle, JUnit 5 (szczegóły zgodnie z projektem).  
**Środowisko demonstracji:** GitHub Copilot w IntelliJ IDEA.

## 1. Założenia i kolejność

Codex przygotowuje pliki i materiały przed wykładem. GitHub Copilot wykorzystuje je podczas demonstracji. Treść istniejącego wykładu pozostaje bez zmian. Punktem odniesienia jest przykładowa aplikacja konwentowa, nie domena bankowa z laboratoriów.

| Etap | Mechanizm | Cel |
|---|---|---|
| 1 | Dokumentacja DDD | Co budujemy i dlaczego? |
| 2 | Repository instructions | Jak pracujemy w całym projekcie? |
| 3 | Path-specific instructions | Jak pracujemy w konkretnej warstwie? |
| 4 | Prompt Files | Jak ponownie wykorzystywać gotowe polecenia? |
| 5 | Agent Skills | Jak wyposażyć agenta w procedury i zasoby? |
| 6 | AGENTS.md | Jak przekazać zasady różnym agentom? |
| 7 (opcjonalny) | Custom Agents | Jak zdefiniować wyspecjalizowanego agenta? |

Każdy prompt poniżej jest niezależnym poleceniem dla Codex Agenta. Wykonuj je kolejno, przeglądając rezultaty przed następnym etapem. Nie trzeba pisać w poleceniu, że narzędzie jest Codexem lub Copilotem.

> Jeżeli repozytorium zawiera wykład i kilka projektów, najpierw ustal katalog projektu demonstracyjnego. Pliki konfiguracyjne Copilota muszą znaleźć się w odpowiednim katalogu głównym repozytorium otwieranego na demonstracji. Nie umieszczaj ich przypadkowo w katalogu slajdów. Jeżeli projekt jest częścią większego repozytorium, uwzględnij rzeczywisty zakres działania instrukcji.

## 2. Prompt 1 – dokumentacja DDD

```text
Przygotuj dokumentację projektu demonstracyjnego wspierającego organizację konwentu fanów fantastyki. Skoncentruj się na subdomenie planowania harmonogramu wydarzeń.

Projekt realizujemy w Java i Spring Boot zgodnie z Domain-Driven Design. Jeżeli istnieje już projekt startowy, przeanalizuj jego kod, konfigurację i dokumentację. Jeżeli repozytorium jest puste, oprzyj dokumentację na podanych założeniach.

Przygotuj:
- README.md: cel projektu, zakres i odnośniki do dokumentacji;
- docs/domain.md: kontekst biznesowy, granice subdomeny, aktorzy, Ubiquitous Language, przypadki użycia, reguły biznesowe i niezmienniki;
- docs/domain-model.md: proponowane encje, value objects, agregaty i uzasadnione zdarzenia domenowe;
- docs/architecture.md: warstwy, kierunki zależności, odpowiedzialności, proponowany stos technologiczny i strategia testowania.

Rozważ planowanie wydarzenia, zmianę terminu, przypisanie sali i odwołanie wydarzenia. Rozważ konflikty rezerwacji sal i dostępność prelegentów. Nie traktuj nowych reguł jako uzgodnionych wymagań – oznacz je jako propozycje do zatwierdzenia. Ustal granice agregatów na podstawie niezmienników, a nie mechanicznie na podstawie rzeczowników.

Użyj Markdown i diagramów Mermaid, gdzie pomagają wyjaśnić domenę i architekturę. Zachowaj spójne nazewnictwo angielskie modelu. Dokumentację opisową przygotuj po polsku.

Nie generuj kodu aplikacji, instrukcji Copilota ani skilli. Nie zmieniaj treści wykładu. Wypisz decyzje wymagające akceptacji.
```

**Przed kolejnym etapem:** zaakceptuj reguły biznesowe, granice agregatów, architekturę i technologie. Dokumentacja jest źródłem prawdy o domenie, nie instrukcje agenta.

## 3. Prompt 2 – Repository-wide Copilot Instructions

```text
Przeanalizuj README.md, docs/ oraz istniejący kod i konfigurację projektu, jeżeli są dostępne.

Utwórz .github/copilot-instructions.md zawierający zwięzłe, globalne zasady pracy GitHub Copilota:
- cel aplikacji i odnośniki do dokumentacji domenowej;
- zatwierdzony stos technologiczny i architektura DDD;
- odpowiedzialności warstw i kierunki zależności;
- nazewnictwo zgodne z Ubiquitous Language;
- standardy kodowania: preferuj Java records dla odpowiednich DTO/value objects, constructor injection, ogranicz zbędny Lombok;
- testy jednostkowe modelu domenowego i odpowiednie testy integracyjne adapterów;
- pokrywanie nowych zachowań testami, uruchamianie testów po zmianach;
- polecenia budowania i testowania wynikające z rzeczywistej konfiguracji;
- minimalny zakres zmian, zachowanie publicznych kontraktów i unikanie zbędnych zależności.

Nie powielaj całej dokumentacji. Nie wprowadzaj niezatwierdzonych decyzji i nie wymyślaj poleceń, których repozytorium jeszcze nie obsługuje. Szczegóły REST, UI i persystencji pozostaw instrukcjom lokalnym. Instrukcje napisz po angielsku. Nie modyfikuj kodu ani wykładu.
```

### Demonstracja w Copilocie

Polecenie: `Zaimplementuj zatwierdzony przypadek użycia zmiany terminu prelekcji zgodnie z dokumentacją projektu.`

Sprawdź: nazewnictwo, rozdzielenie domeny od infrastruktury, testy, zakres zmian. Instrukcji globalnych nie trzeba ręcznie wywoływać, gdy klient je obsługuje. Sprawdź dostępne informacje o użytym kontekście.

## 4. Prompt 3 – Path-specific Instructions

```text
Na podstawie dokumentacji, kodu i .github/copilot-instructions.md przygotuj instrukcje zależne od ścieżek w .github/instructions/:
- domain.instructions.md: czysty model domenowy, niezmienniki, value objects, agregaty;
- application.instructions.md: przypadki użycia, orkiestracja, transakcje, porty;
- rest-api.instructions.md: kontrakty HTTP, DTO, walidacja, mapowanie błędów, testy kontrolerów;
- persistence.instructions.md: mapowanie domeny, implementacja repozytoriów, testy integracyjne;
- frontend.instructions.md: formularze, komunikacja z API, walidacja i stany błędów;
- testing.instructions.md: organizacja testów, czytelne scenariusze i właściwe granice testowania.

Każdy plik powinien mieć poprawny front matter YAML z applyTo dopasowanym do rzeczywistych ścieżek projektu i krótkie zasady specyficzne dla obszaru. Jeśli struktury jeszcze nie ma, oznacz proponowane wzorce ścieżek do późniejszej weryfikacji. Nie zakładaj konkretnej bazy danych ani frameworka UI bez decyzji w dokumentacji. Nie dubluj instrukcji globalnych. Pisz po angielsku. Nie zmieniaj kodu ani treści wykładu.
```

Przykład składni (wzorzec ścieżki wyłącznie ilustracyjny):

```markdown
---
applyTo: "**/rest/**/*.java"
---
# REST API
- Keep controllers free of business logic.
- Map domain errors to appropriate HTTP responses.
- Use DTOs instead of exposing domain entities.
```

### Demonstracja w Copilocie

Polecenie: `Udostępnij istniejący przypadek użycia zmiany terminu prelekcji przez REST API.`

Sprawdź, czy kod kontrolera stosuje standardy REST, a domena pozostaje niezmieniona. Pokaż znaczenie applyTo oraz różnicę między instrukcją globalną a lokalną.

## 5. Prompt 4 – biblioteka Prompt Files

```text
Na podstawie README.md, docs/, instrukcji Copilota i projektu startowego przygotuj bibliotekę wielokrotnego użytku Prompt Files dla GitHub Copilot w .github/prompts/:
- create-aggregate.prompt.md
- create-use-case.prompt.md
- create-rest-endpoint.prompt.md
- create-persistence.prompt.md
- create-ui-form.prompt.md
- create-domain-tests.prompt.md
- review-ddd.prompt.md

Każdy prompt powinien określać cel, potrzebne dane wejściowe, zakres, ograniczenia i kryteria ukończenia. Ma być wielokrotnego użytku: użytkownik wskazuje agregat lub przypadek użycia. Jeżeli brakuje istotnych danych, agent ma o nie zapytać zamiast wymyślać reguły biznesowe. Uwzględnij odwołania do dokumentacji i odpowiednie testy. Stosuj format oraz mechanizm przekazywania parametrów obsługiwany przez aktualną wersję Copilot Chat w IntelliJ IDEA; nie kopiuj bez weryfikacji składni specyficznej dla VS Code.

Przygotuj dodatkowo docs/prompt-examples.md z konkretnymi przykładami wywołania każdego prompta w naszej domenie. Prompty napisz po angielsku, instrukcje demonstracyjne po polsku. Nie generuj kodu aplikacji ani skilli, nie zmieniaj wcześniejszych instrukcji i wykładu.
```

### Demonstracja w Copilocie

Wybierz zapisany prompt w obsługiwanym interfejsie Copilot Chat i przekaż wskazany przypadek użycia. Dokładny sposób uruchomienia (np. wybór polecenia slash) zależy od wersji wtyczki.

| Prompt | Dane wejściowe / zastosowanie |
|---|---|
| create-aggregate | Agregat harmonogramu zgodny z zatwierdzonym modelem |
| create-use-case | Zmiana terminu prelekcji |
| create-rest-endpoint | RescheduleTalkUseCase |
| create-persistence | Repozytorium harmonogramu |
| create-ui-form | Formularz zmiany terminu i sali |
| create-domain-tests | Konflikty terminów rezerwacji sali |
| review-ddd | Przegląd modelu harmonogramu |

## 6. Prompt 5 – Agent Skills

```text
Przygotuj przykładowe Agent Skills dla GitHub Copilot, bazując na dokumentacji, instrukcjach i wcześniej utworzonych Prompt Files. Umieść je w .github/skills/<skill-name>/.

Utwórz:
- spring-rest-api: udostępnianie istniejących przypadków użycia przez HTTP;
- spring-persistence: implementacja persystencji agregatów;
- ui-form-generator: formularze dla istniejących przypadków użycia;
- domain-testing: testy reguł biznesowych;
- ddd-architecture-review: przegląd architektury DDD.

Każdy skill musi mieć SKILL.md z poprawnym YAML (name, description), opisem wskazującym kiedy go stosować, procedurą, ograniczeniami i kryteriami ukończenia. Dodaj uzasadnione zasoby w templates/, references/ lub scripts/. Nie twórz skryptów bez potrzeby. Szablony nie mogą przypadkowo stać się kodem kompilowanym przez projekt.

Najbardziej rozbuduj spring-rest-api: analiza istniejącego use case, projekt kontraktu HTTP, DTO, kontroler, walidacja, mapowanie błędów, testy i uruchomienie weryfikacji. Dodaj przykładowe szablony kontrolera, DTO i testu oraz dokumentację standardów API. Nie implementuj logiki biznesowej ani nie modyfikuj domeny.

W docs/skill-examples.md opisz po polsku cel, przykładowe polecenie, użyte zasoby, oczekiwany rezultat i porównanie z analogicznym Prompt File dla każdego skilla. Wyjaśnij, że automatyczny dobór skilla jest możliwy, ale nie gwarantowany.

Zweryfikuj zgodność z oficjalną dokumentacją GitHub Copilot dla IntelliJ IDEA. Jeżeli nie masz dostępu do aktualnej dokumentacji, oznacz elementy wymagające sprawdzenia. Skille przygotuj po angielsku. Nie zmieniaj kodu aplikacji i treści wykładu.
```

### Przykładowa struktura skilla

```text
.github/skills/spring-rest-api/
├── SKILL.md
├── templates/
│   ├── controller.java.template
│   ├── request-dto.java.template
│   └── controller-test.java.template
└── references/
    ├── api-conventions.md
    └── error-handling.md
```

### Demonstracja w Copilocie

| Skill | Zwykłe polecenie w czacie |
|---|---|
| spring-rest-api | Udostępnij istniejący przypadek użycia zmiany terminu prelekcji przez REST API. |
| spring-persistence | Zapewnij trwały zapis harmonogramu zgodnie z ustalonym kontraktem repozytorium. |
| ui-form-generator | Przygotuj formularz zmiany terminu prelekcji. |
| domain-testing | Przetestuj wykrywanie konfliktów czasowych rezerwacji sali. |
| ddd-architecture-review | Zweryfikuj zgodność modelu harmonogramu z dokumentacją i DDD. |

Dla pierwszego skilla oczekuj np. `PATCH /api/talks/{id}/schedule`, DTO, kontrolera wywołującego istniejący use case, walidacji, mapowania konfliktu na HTTP 409 i testów – o ile taki kontrakt odpowiada dokumentacji. Sprawdź, czy agent rzeczywiście skorzystał ze skilla i jego zasobów. Jeżeli nie można tego potwierdzić, nie przedstawiaj samego poprawnego wyniku jako dowodu aktywacji; spróbuj jawnie wskazać skill, jeśli klient na to pozwala.

## 7. Prompt 6 – AGENTS.md

```text
Przygotuj przykładowe instrukcje AGENTS.md dla Codex Agenta i innych narzędzi obsługujących ten format, na podstawie istniejącej dokumentacji oraz instrukcji GitHub Copilot.

Utwórz główny AGENTS.md z zasadami architektury, standardami kodowania, dokumentacją, poleceniami budowania i testowania oraz ograniczeniami zmian. Przygotuj dodatkowe AGENTS.md w faktycznych katalogach domeny, warstwy aplikacyjnej, REST API, persystencji i frontendu, jeżeli istnieją i wymagają osobnych instrukcji.

Zachowaj zgodność z instrukcjami Copilota; nie wprowadzaj sprzecznych reguł. Preferuj wspólne źródła zasad w docs/, aby ograniczyć duplikację. Nie usuwaj istniejących plików instrukcji. Nie twórz sztucznych modułów tylko po to, aby umieścić AGENTS.md.

W docs/agents-examples.md pokaż zakres obowiązywania instrukcji, przykład hierarchii w Codexie oraz różnicę względem .github/instructions/*.instructions.md z applyTo. Zweryfikuj, które mechanizmy obsługuje lokalny Copilot Chat w IntelliJ, a które Copilot Cloud Agent. Nie zakładaj identycznej obsługi w każdym kliencie.

Instrukcje napisz po angielsku, opis demonstracji po polsku. Nie zmieniaj kodu ani wykładu.
```

### Demonstracja

W Codexie: `Przejrzyj model domenowy harmonogramu i zaproponuj zmiany zgodne z instrukcjami obowiązującymi w tym katalogu. Nie modyfikuj plików.`

W Copilocie w IntelliJ: wykonaj analogiczne zadanie, korzystając z instrukcji przypisanych przez applyTo. Nie zakładaj automatycznego stosowania AGENTS.md przez lokalnego Copilota bez potwierdzenia obsługi w danej wersji.

AGENTS.md nie definiuje nowego agenta. W Codexie lokalne instrukcje mogą doprecyzowywać nadrzędne; szczegóły odkrywania plików zależą od narzędzia.

## 8. Prompt 7 – Custom Agents (opcjonalnie)

```text
Przygotuj dwa przykłady wyspecjalizowanych Custom Agents dla GitHub Copilot: ddd-reviewer (przegląd modelu i architektury, bez edycji kodu) oraz rest-api-developer (udostępnianie istniejących przypadków użycia przez REST API). Wykorzystaj dokumentację i istniejące skille zamiast powielać ich treść. Zastosuj aktualnie udokumentowany format .agent.md i lokalizację .github/agents/ oraz ogranicz narzędzia zgodnie z rolą, jeśli dany klient to obsługuje. Dodaj przykłady użycia i wskaż ograniczenia wsparcia w IntelliJ. Nie zmieniaj kodu ani wykładu.
```

## 9. Scenariusz głównej demonstracji – REST API

Przygotuj stan bazowy aplikacji z działającym przypadkiem użycia zmiany terminu prelekcji i testami domeny, ale bez odpowiadającego mu endpointu. Użyj trzech osobnych gałęzi lub worktree od identycznego stanu kodu. Instrukcje i skille włączaj odpowiednio do wariantu, aby nie mieszać mechanizmów. Rozpoczynaj nowe sesje Copilota, używaj tego samego modelu.

| Wariant | Dostępne artefakty | Polecenie |
|---|---|---|
| A | Dokumentacja, bez personalizacji | Udostępnij zmianę terminu prelekcji przez REST API. |
| B | Dokumentacja, instrukcje globalne i lokalne, Prompt File; bez skilla | Uruchom create-rest-endpoint dla RescheduleTalkUseCase. |
| C | Dokumentacja, te same instrukcje oraz spring-rest-api | Udostępnij zmianę terminu prelekcji przez REST API. |

Porównaj zmiany w domenie, kontrakt HTTP, DTO, walidację, mapowanie błędów, testy, liczbę ręcznych poprawek i użyte zasoby. Warianty A–C pokazują kumulatywną personalizację, nie izolowany efekt pojedynczego mechanizmu. Jeśli chcesz izolować efekt skilla, powtórz identyczne polecenie ze skillem i bez niego przy tych samych instrukcjach. Pojedynczy przebieg nie dowodzi ogólnej przewagi mechanizmu.

## 10. Prompt 8 – przygotowanie scenariusza dla prowadzącego

```text
Przeanalizuj wszystkie przygotowane artefakty: dokumentację DDD, instrukcje globalne i lokalne, Prompt Files, Agent Skills, AGENTS.md oraz opcjonalnych Custom Agents. Przygotuj osobny plik docs/lecture-demo.md w języku polskim, bez zmian w treści wykładu.

Rozpisz kolejność demonstracji, konkretne polecenia do wpisania w Copilot Chat, wskazanie używanych plików, wymagany stan początkowy kodu, oczekiwane rezultaty, kryteria weryfikacji oraz sposób powrotu do stanu bazowego. Uwzględnij porównanie zwykłego prompta, Prompt File i Skill na przykładzie REST API zmiany terminu prelekcji. Pokaż użycie AGENTS.md w Codexie oraz odpowiedników w lokalnym Copilocie, zależnie od dostępnego wsparcia.

Jeżeli brakuje kodu startowego lub niezbędnego przypadku użycia, wypisz brakujące elementy i zaproponuj osobny prompt do przygotowania stanu bazowego. Nie implementuj ich bez zgody. Sprawdź spójność nazw, ścieżek i odwołań, zgodność formatów z dokumentacją oraz potencjalne sprzeczności instrukcji. Podaj listę rzeczy wymagających ręcznej weryfikacji w IntelliJ. Nie modyfikuj istniejących materiałów wykładowych.
```

## 11. Lista kontrolna przed wykładem

- [ ] Dokumentacja domenowa zatwierdzona; propozycje odróżnione od wymagań.
- [ ] Instrukcje globalne i lokalne są spójne, wzorce applyTo pasują do plików.
- [ ] Prompt Files można uruchomić w używanej wersji IntelliJ.
- [ ] Skille są rozpoznawane, a odwołania do zasobów działają.
- [ ] Zweryfikowano zakres obsługi AGENTS.md i Custom Agents.
- [ ] Projekt bazowy kompiluje się, testy przechodzą, przypadek użycia istnieje.
- [ ] Przygotowano niezależne stany demonstracyjne i nowe sesje czatu.
- [ ] Codex nie zmienił treści wykładu.

## 12. Dokumentacja referencyjna

- GitHub Copilot: https://docs.github.com/en/copilot
- Macierz dostępności funkcji Copilota: https://docs.github.com/en/copilot/reference/copilot-feature-matrix
- Codex i AGENTS.md: https://developers.openai.com/codex/guides/agents-md/
- Standard Agent Skills: https://agentskills.io/

**Uwaga:** wsparcie funkcji zależy od wersji wtyczki, klienta i ustawień. W tym konspekcie nie zweryfikowano na żywo aktualnej macierzy obsługi ani rzeczywistego repozytorium wykładu. Nazwy przypadków użycia, ścieżki oraz kontrakt HTTP są przykładami do dopasowania przez Codexa. Nie ma gwarancji automatycznego wyboru skilla ani bezbłędnego stosowania instrukcji.

**Główny przekaz wykładu:** najpierw kontekst i decyzje projektowe, następnie zasady pracy agenta, gotowe polecenia i umiejętności, a dopiero później implementacja i weryfikacja wyników.


## 13. Gotowe polecenia do wklejenia w GitHub Copilot Chat

Poniższe polecenia są przeznaczone do demonstracji w trybie Agent w IntelliJ IDEA, **nie do generowania materiałów w Codexie**. Każdy blok można skopiować w całości. Polecenia zakładają zatwierdzoną dokumentację, a w przypadku adapterów – istniejący przypadek użycia. Nazwy klas są przykładowe: polecenia nakazują odszukać rzeczywiste odpowiedniki w repozytorium. Nie uruchamiaj wszystkich wariantów implementacji jeden po drugim na tym samym stanie kodu.

### 13.1. Dokumentacja DDD – wykorzystanie kontekstu

**Demo 1 – poznanie domeny (bez edycji):**

```text
Na podstawie README.md i dokumentacji w docs/ wyjaśnij, jak w naszej aplikacji przebiega zmiana terminu prelekcji. Wskaż aktora, przypadek użycia, agregat odpowiedzialny za zmianę, reguły biznesowe oraz sposób wykrywania konfliktów. Przy każdej regule podaj plik źródłowy. Oddziel zatwierdzone wymagania od propozycji i brakujących decyzji. Nie modyfikuj żadnych plików.
```

**Demo 2 – plan implementacji:**

```text
Przygotuj plan implementacji przypadku użycia zmiany terminu prelekcji na podstawie zatwierdzonej dokumentacji domenowej i architektonicznej. Wskaż odpowiedzialności domeny, warstwy aplikacyjnej i adapterów, potrzebne klasy oraz scenariusze testowe. Użyj nazw zgodnych z Ubiquitous Language projektu. Nie generuj jeszcze kodu.
```

### 13.2. Repository-wide Instructions – automatyczne zastosowanie zasad

Aktywne powinny być instrukcje globalne; dla czytelnej demonstracji wyłącz skille i nie uruchamiaj Prompt Files. Celowo nie wymieniamy w poleceniu standardów Java, DDD ani testowania – powinny wynikać z instrukcji i dokumentacji.

**Demo 3 – implementacja przypadku użycia:**

```text
Zaimplementuj przypadek użycia zmiany terminu prelekcji zgodnie z zatwierdzoną dokumentacją projektu. Zmiana powinna zachować wszystkie obowiązujące reguły harmonogramu. Nie implementuj jeszcze REST API ani interfejsu użytkownika. Jeśli brakuje zatwierdzonych reguł niezbędnych do realizacji zadania, wskaż je i nie wymyślaj ich samodzielnie.
```

**Demo 4 – kolejne zadanie z tymi samymi instrukcjami:**

```text
Zaimplementuj przypadek użycia odwołania zaplanowanej prelekcji zgodnie z dokumentacją projektu. Zachowaj istniejące zachowanie pozostałych przypadków użycia. Nie dodawaj REST API ani UI. Jeżeli dokumentacja nie przewiduje odwołania prelekcji, zgłoś brak wymagania zamiast rozszerzać zakres domeny.
```

Sprawdź po obu zadaniach: podział odpowiedzialności, nazwy, zależności, testy i spójność stylu. Jeżeli repozytorium jest puste, najpierw potrzebny jest działający szkielet projektu z narzędziem budowania; same instrukcje go nie tworzą.

### 13.3. Path-specific Instructions – różne zasady dla różnych warstw

Upewnij się, że pliki instructions mają poprawne applyTo i obejmują rzeczywiste ścieżki projektu. Na czas tej demonstracji nie korzystaj ze skilli.

**Demo 5 – warstwa REST:**

```text
Udostępnij istniejący przypadek użycia zmiany terminu prelekcji przez REST API. Odszukaj jego rzeczywistą implementację i wykorzystaj istniejący kontrakt. Nie zmieniaj reguł biznesowych ani modelu domenowego. Jeżeli przypadek użycia nie istnieje, przerwij zadanie i wskaż brak.
```

**Demo 6 – warstwa persystencji:**

```text
Zaimplementuj trwały zapis i odczyt harmonogramu konwentu, wykorzystując istniejący port repozytorium domenowego i technologię persystencji zatwierdzoną w projekcie. Nie zmieniaj publicznego kontraktu repozytorium ani reguł domeny. Jeżeli port lub technologia nie zostały jeszcze ustalone, zgłoś brak zamiast wybierać je samodzielnie.
```

**Demo 7 – warstwa UI:**

```text
Przygotuj formularz zmiany terminu prelekcji, korzystający z istniejącego REST API i przyjętej w projekcie technologii interfejsu użytkownika. Umożliw wybór prelekcji oraz wprowadzenie danych wymaganych przez kontrakt zmiany terminu. Pokaż użytkownikowi wynik operacji i błędy zwracane przez API. Nie zmieniaj backendu. Jeśli API lub technologia UI nie są dostępne, zgłoś brak.
```

### 13.4. Prompt Files – gotowe wywołania wszystkich siedmiu promptów

Wybierz zapisany prompt z interfejsu Copilot Chat. Jeżeli używana wersja IntelliJ udostępnia go jako polecenie slash, można wkleić poniższą komendę. W przeciwnym razie wybierz plik z listy i wklej tekst po nazwie komendy jako dane wejściowe. Nazwy poleceń i sposób przekazywania argumentów należy sprawdzić po wygenerowaniu plików przez Codexa. Jeśli prompt nie jest dostępny w interfejsie, można jawnie dołączyć jego plik i polecić wykonanie jego treści – nie jest to jednak demonstracja natywnego wywołania Prompt File.

**Demo 8 – create-aggregate:**

```text
/create-aggregate Zaimplementuj agregat odpowiedzialny za harmonogram konwentu zgodnie z zatwierdzonym modelem domenowym. Uwzględnij planowanie prelekcji oraz niezmienniki dotyczące konfliktów terminów, jeżeli są przypisane do tego agregatu. Użyj nazwy i granic agregatu z dokumentacji.
```

**Demo 9 – create-use-case:**

```text
/create-use-case Zaimplementuj przypadek użycia zmiany terminu prelekcji (RescheduleTalkUseCase lub jego odpowiednik w projekcie). Wykorzystaj istniejący model domenowy i zatwierdzone reguły harmonogramowania. Nie twórz adaptera REST.
```

**Demo 10 – create-rest-endpoint:**

```text
/create-rest-endpoint Udostępnij istniejący przypadek użycia zmiany terminu prelekcji (RescheduleTalkUseCase lub jego odpowiednik) przez REST API. Wykorzystaj jego rzeczywisty kontrakt wejścia i wyjścia. Nie implementuj ponownie logiki domenowej.
```

**Demo 11 – create-persistence:**

```text
/create-persistence Zaimplementuj adapter persystencji dla istniejącego repozytorium harmonogramu konwentu. Zastosuj technologię bazy danych przyjętą w dokumentacji. Zapewnij zapis i odczyt agregatu bez zmiany jego publicznego kontraktu.
```

**Demo 12 – create-ui-form:**

```text
/create-ui-form Przygotuj formularz zmiany terminu prelekcji. Oprzyj pola formularza na istniejącym kontrakcie REST API, obsłuż powodzenie oraz błędy walidacji i konflikty harmonogramu. Nie zmieniaj backendu.
```

**Demo 13 – create-domain-tests:**

```text
/create-domain-tests Przygotuj testy jednostkowe reguł dotyczących konfliktów czasowych prelekcji w tej samej sali. Uwzględnij zmianę terminu powodującą konflikt oraz zmianę do wolnego przedziału. Sprawdź w dokumentacji, czy przylegające przedziały czasowe są dozwolone, zanim zapiszesz oczekiwanie testu. Nie zmieniaj kodu produkcyjnego.
```

**Demo 14 – review-ddd:**

```text
/review-ddd Przejrzyj model domenowy harmonogramu oraz implementację zmiany terminu prelekcji. Zweryfikuj granice agregatów, ochronę niezmienników, Ubiquitous Language i kierunek zależności. Podaj konkretne miejsca w kodzie i zaproponuj poprawki. Nie modyfikuj plików.
```

**Awaryjne wywołanie przykładowego Prompt File, gdy slash nie działa:**

```text
Odczytaj plik .github/prompts/create-rest-endpoint.prompt.md i wykonaj zapisane w nim polecenie dla istniejącego przypadku użycia zmiany terminu prelekcji. Użyj rzeczywistej nazwy klasy i kontraktu z projektu. Jeśli przypadek użycia nie istnieje, zgłoś brak.
```

### 13.5. Agent Skills – naturalne polecenia bez wskazywania nazwy skilla

Włącz skille, rozpocznij nową sesję Copilota i korzystaj ze zwykłych poleceń. Najpierw nie wskazuj konkretnego SKILL.md, aby sprawdzić automatyczny dobór umiejętności. Dla każdej implementacji zapewnij wymagany stan bazowy.

**Demo 15 – spring-rest-api:**

```text
Udostępnij istniejący przypadek użycia zmiany terminu prelekcji przez REST API. Nie zmieniaj istniejącej logiki biznesowej.
```

**Demo 16 – spring-persistence:**

```text
Zapewnij trwały zapis i odczyt harmonogramu konwentu za pomocą istniejącego repozytorium domenowego. Wykorzystaj technologię persystencji przyjętą w projekcie.
```

**Demo 17 – ui-form-generator:**

```text
Przygotuj formularz zmiany terminu prelekcji korzystający z istniejącego REST API. Nie modyfikuj backendu.
```

**Demo 18 – domain-testing:**

```text
Przygotuj testy jednostkowe wykrywania konfliktów czasowych podczas zmiany terminu prelekcji w tej samej sali. Oprzyj oczekiwania testów na zatwierdzonych regułach domenowych. Nie zmieniaj kodu produkcyjnego.
```

**Demo 19 – ddd-architecture-review:**

```text
Zweryfikuj zgodność implementacji harmonogramu konwentu i zmiany terminu prelekcji z dokumentacją domenową oraz zasadami DDD. Wskaż naruszenia i zaproponuj poprawki bez edytowania plików.
```

**Demo 20 – kontrola wykorzystania skilla (po wykonaniu zadania):**

```text
Wymień instrukcje i zasoby projektowe, z których faktycznie korzystałeś podczas ostatniego zadania. Podaj ścieżki do odczytanych plików SKILL.md, szablonów i dokumentów referencyjnych, jeżeli zostały użyte. Nie deklaruj użycia zasobów, których nie odczytałeś. Nie zmieniaj plików.
```

Odpowiedź agenta jest wskazówką, nie niezależnym dowodem – porównaj ją z dostępnymi informacjami o kontekście i wykonanych akcjach.

**Demo 21 – jawne wykorzystanie skilla, gdy automatyczny dobór nie zadziała:**

```text
Wykorzystaj instrukcje z .github/skills/spring-rest-api/SKILL.md oraz wskazane w nim zasoby, aby udostępnić istniejący przypadek użycia zmiany terminu prelekcji przez REST API. Nie zmieniaj modelu domenowego. Jeśli przypadek użycia nie istnieje, zgłoś brak.
```

Jawne odczytanie pliku pokazuje wykorzystanie procedury i zasobów, ale nie dowodzi automatycznego wykrycia skilla.

### 13.6. AGENTS.md – instrukcje wspólne i lokalne

**Demo 22 – polecenie do Copilota (lub Codexa dla natywnej obsługi AGENTS.md):**

```text
Przejrzyj implementację modelu domenowego harmonogramu konwentu. Wskaż miejsca, które naruszają zasady architektury i kodowania obowiązujące w katalogu domeny. Podaj ścieżkę do każdego problemu, uzasadnienie i propozycję poprawki. Nie modyfikuj plików.
```

W Codexie wykonaj zadanie przy aktywnych AGENTS.md. W Copilocie IntelliJ użyj natywnych instrukcji zależnych od ścieżek, jeśli klient nie obsługuje AGENTS.md. To samo polecenie pozwala porównać efekt obu mechanizmów.

**Demo 23 – jawna analiza AGENTS.md w Copilocie (nie jest to automatyczne zastosowanie):**

```text
Odczytaj główny AGENTS.md oraz pliki AGENTS.md istniejące w katalogach modelu domenowego harmonogramu. Porównaj ich zasady z implementacją domeny. Wskaż naruszenia, rozbieżności lub sprzeczne instrukcje wraz ze ścieżkami do plików. Nie modyfikuj kodu ani instrukcji.
```

### 13.7. Custom Agents – opcjonalna demonstracja

Jeśli klient obsługuje przygotowane Custom Agents, wybierz odpowiedniego agenta przed wklejeniem polecenia. W przeciwnym razie pomiń demonstrację natywną.

**Demo 24 – agent ddd-reviewer:**

```text
Przeprowadź przegląd architektoniczny przypadku użycia zmiany terminu prelekcji i powiązanego modelu domenowego. Wskaż konkretne naruszenia zasad DDD, ich konsekwencje i zalecane poprawki. Nie modyfikuj plików.
```

**Demo 25 – agent rest-api-developer:**

```text
Udostępnij istniejący przypadek użycia zmiany terminu prelekcji przez REST API. Zachowaj istniejący kontrakt przypadku użycia i reguły biznesowe.
```

### 13.8. Porównanie zwykłego prompta, Prompt File i Skill

Przygotuj trzy niezależne kopie stanu bazowego: działająca zmiana terminu prelekcji, brak endpointu. Użyj tego samego modelu, nowych sesji i tego samego kodu. Poniższe polecenia celowo są krótkie.

**Wariant A – zwykły prompt, bez personalizacji:**

```text
Udostępnij istniejący przypadek użycia zmiany terminu prelekcji przez REST API. Nie zmieniaj istniejącej logiki biznesowej.
```

**Wariant B – instrukcje i Prompt File, bez skilla:**

```text
/create-rest-endpoint Udostępnij istniejący przypadek użycia zmiany terminu prelekcji przez REST API. Nie zmieniaj istniejącej logiki biznesowej.
```

**Wariant C – instrukcje i skill, bez wywoływania Prompt File:**

```text
Udostępnij istniejący przypadek użycia zmiany terminu prelekcji przez REST API. Nie zmieniaj istniejącej logiki biznesowej.
```

**Polecenie weryfikujące – po każdym wariancie:**

```text
Przejrzyj zmiany wprowadzone podczas realizacji zadania. Wskaż utworzone i zmodyfikowane pliki, kontrakt HTTP, DTO, walidację, mapowanie błędów oraz testy. Sprawdź, czy zmieniono logikę domenową. Uruchom odpowiednie testy przy użyciu poleceń dostępnych w projekcie i podaj rzeczywiste wyniki. Nie wprowadzaj dodatkowych poprawek.
```

Porównanie A–C ilustruje kolejne poziomy personalizacji. Aby ocenić sam wpływ skilla, powtórz identyczne polecenie ze skillem i bez niego, zachowując identyczne pozostałe instrukcje i stan kodu.

### 13.9. Proponowana kolejność na żywo

| Krok | Demo | Co pokazać |
|---|---|---|
| 1 | 1–2 | Dokumentacja jako źródło kontekstu |
| 2 | 3 | Instrukcje globalne bez powtarzania standardów |
| 3 | 5 | Instrukcje właściwe dla REST API |
| 4 | 10 | Ponowne użycie zapisanego prompta |
| 5 | 15, 20 | Dobór skilla i jego zasobów |
| 6 | 22 | Instrukcje wspólne i lokalne |
| 7 | 24 | Opcjonalny wyspecjalizowany agent |

Do porównania REST API wracaj do tego samego stanu bazowego, zamiast generować endpoint ponownie na już zmienionej gałęzi. Pozostałe polecenia stanowią dodatkowe przykłady dla studentów. Nie trzeba wykonywać wszystkich 25 demonstracji na jednym wykładzie.
