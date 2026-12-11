# Beslutningslog – Folkemødet Videoer

Vigtige beslutninger om arkitektur og proces: hvad vi valgte, hvilke alternativer vi overvejede, og hvorfor. Hvis en beslutning ændres, tilføjes en ny række i stedet for at rette i den gamle.

## Oversigt

| Nr. | Beslutning | Hvornår | Status |
|---|---|---|---|
| B1 | Ét repo med Spring Boot + Thymeleaf (ingen separat frontend) | Projektstart (uge 47) | Gældende |
| B2 | GitHub Projects i stedet for Jira | Projektstart (uge 47) | Gældende |
| B3 | Burnup i stedet for burndown | Sprint 1 | Gældende |
| B4 | Betaling, video og mail bag interfaces med test-udgaver | Sprint 2 | Gældende |
| B5 | Branching `feature → dev → staging → main` med rulesets | Sprint 2 (01/12) | Gældende |

---

## B1 – Ét repo med Spring Boot + Thymeleaf

**Kontekst:** Projektbeskrivelsen forventer 2 GitHub-repos (frontend og backend). Det forudsætter en arkitektur med en separat frontend (fx React), der taler med et REST-API.

**Beslutning:** Vi bygger siderne på serveren med Thymeleaf i ét Spring Boot-projekt. Derfor er der kun ét repo, men det er stadig opdelt i lag: controller (præsentation), service (forretningslogik) og repository (data). Se `arkitektur-v1.png`.

**Alternativer:**

| Alternativ | Fordele | Ulemper |
|---|---|---|
| **A. React/Vue-frontend + REST-API (2 repos)** | Tydelig adskillelse, kan genbruges af en app senere | To teknologier at lære på 3 uger, API'et skal sikres separat (CORS, tokens), mere opsætning og deployment |
| **B. Spring Boot + Thymeleaf (1 repo) ✔** | Én teknologi, som hele teamet kender (Java). Sikkerhed og adgang styres ét sted (Spring Security). Formularer med CSRF uden ekstra arbejde. Hurtigt i gang fra dag ét | Ingen separat frontend. En mobilapp senere ville kræve et API |

**Begrundelse:** Vi talte med vores programmeringslærer om løsningen og fik opfattelsen af, at den var fin, så vi fortsatte med den. Med 3 uger og et team, hvor alle er stærkest i Java, gav B mest værdi til kunden hurtigst og den laveste risiko. Adgangsreglerne for betalt indhold er systemets vigtigste regel, og de ligger kun i backenden. Der findes intet åbent API, de kan omgås via.

**Konsekvens:** Kravet om 2 repos er ikke opfyldt bogstaveligt, og det gør vi opmærksom på her. Vi valgte arkitekturen ved projektstart og blev først opmærksomme på kravet om to repos lige før afleveringen. Det var for sent at dele projektet op: det ville have været en stor ændring med høj risiko og ingen gevinst for kunden. Adskillelsen mellem præsentation og forretningslogik findes stadig, bare som lag i samme projekt i stedet for to repos. Skal der senere laves en app, kan der tilføjes et REST-API oven på de samme services uden at ændre forretningslogikken.

**Læring:** Næste gang gennemgår vi projektbeskrivelsens krav sammen ved projektstart og laver en tjekliste, som vi følger op på ved hvert sprint review.

---

## B2 – GitHub Projects i stedet for Jira

**Beslutning:** Backlog, sprints (iterationer), story points og burnup ligger i GitHub Projects ("Folkemøde – Scrum").
**Begrundelse:** Issues, pull requests og boardet ligger samme sted. `Closes #<nr>` i en PR lukker issuet og flytter kortet automatisk. Ét værktøj mindre at holde opdateret. Projektbeskrivelsen tillader "Jira eller anden projektværktøj".

---

## B3 – Burnup i stedet for burndown

**Beslutning:** Fremdrift pr. sprint vises som burnup (`doc/burndown/`).
**Begrundelse:** GitHub Projects kan kun lave burnup. Burnup viser det samme som burndown (hvor meget der er tilbage), men viser *også*, når scope ændrer sig undervejs. Det skete i både sprint 1 og 2.

---

## B4 – Betaling, video og mail bag interfaces med test-udgaver

**Beslutning:** `PaymentProvider`, `VideoProvider` og `EmailSender` er interfaces. I dag bruges `FakePaymentProvider` (testbetaling), `FakeVideoProvider` (testafspiller med signerede links) og `FakeEmailSender` (testindbakke).
**Alternativer:** integrere Stripe, Bunny/Mux og en mailtjeneste med det samme.
**Begrundelse:** Kunden har ikke valgt udbydere endnu, og det koster penge og opsætning. Med interfaces (Strategy / Dependency Inversion) kan hele flowet bygges og demonstreres nu, og en rigtig tjeneste kan sættes ind senere ved at skrive én ny klasse.

---

## B5 – Branching `feature → dev → staging → main`

**Beslutning:** Se `branching-strategi.md` og `branching-v1.png`.
**Begrundelse:** Efter forslag fra underviseren i sprint 2. Det svarer til projektbeskrivelsens "dev-test-production": `dev` = udvikling, `staging` = test og kundedemo, `main` = den afleverede version. Alle ændringer går gennem pull requests med review.
