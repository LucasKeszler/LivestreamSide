# Sprint 1 – 23/11–29/11

**Sprintmål:** Fundamentet er på plads, og en gæst kan se videoerne pr. år, oprette en konto og logge ind.

---

## 1. Sprintplanning

**Dato:** 24/11 · **Deltagere:** Lucas, Mads, Jan og Damola

**Kapacitet:** Første sprint, så velocity var ukendt. Vi planlagde forsigtigt, fordi opsætning (repo, Spring Boot, database, GitHub Projects) også skulle laves.

**Valgte user stories**

| Issue | User story | Point | Ansvarlig |
|---|---|---|---|
| #6 | Oprette en konto | 5 | Mads |
| #7 | Logge ind og ud | 3 | Mads |
| #16 | Oprette et event | 3 | Mads |
| #3 | Se videoer grupperet pr. år | 3 | Jan |
| #4 | Se en videos detaljer | 2 | Lucas |
| | **I alt** | **16** | |

**Rækkefølge efter afhængigheder:** Konto → login → event → katalog → videodetaljer. Fundamentet (entities, repositories, databaseopsætning) blev lavet først af Lucas, så resten af gruppen kunne bygge videre på det.

---

## 2. Intern sprint review

**Dato:** 30/11 · **Deltagere:** Lucas, Mads, Jan og Damola

**Færdigt:**
- Fundament: entities (`Account`, `Event`, `Speaker`, `Video`), repositories og MySQL-opsætning
- #6 Oprette en konto
- #7 Logge ind og ud
- #16 Oprette et event (admin)
- #3 Se videoer grupperet pr. år
- Tilføjet undervejs (ikke planlagt): #5 Søgning og filtrering (PR #24), #20 Handelsbetingelser, privatlivspolitik og CVR (PR #23) og købslogik til #9–#11 (PR #22)

**Ikke nået (tilbage i backloggen / videre til sprint 2):**
- #4 Se en videos detaljer – Vi overvurderede, hvor meget tid vi havde

**Kundens feedback:**
- Ingen demo i sprint 1. Første demo planlagt til slutningen af sprint 2.

**Burnup:** `../burndown/sprint-1.png`

| Planlagt (start) | Omfang (slut) | Færdig | Velocity |
|---|---|---|---|
| 16 point | 20 point | 20 point | 20 |

**Hvad viser grafen?**
- Omfanget steg fra 16 til 20 point den 23.–24. november, fordi stories, der ikke var planlagt, blev lavet og flyttet ind i sprintet (og #4 blev flyttet til sprint 2).
- Der blev ikke færdiggjort noget efter den 26. november (den færdige linje er flad).

---

## 3. Retrospektiv

**Dato:** 30/11/26 · **Deltagere:** Lucas, Mads, Jan og Damola

**Hvad gik godt?**
- Fundamentet blev lavet først, så alle byggede på samme entities
- Fælles CLAUDE.md og Definition of Done gav ensartet kode
- Pull requests med `Closes #` holdt boardet opdateret automatisk
- Lavede merge process så kode skulle godkendes før det kom på main
- Lærte at gøre brug af github projects hvilke gjorde uddelegering af opgaver nemmere

**Hvad gik mindre godt?**
- Et teammedlem lavede stories uden for sprintet i stedet for de planlagte
- Intet blev færdigt de sidste dage af sprintet – Scrum master fejlede i kommunikation på grund manglende tid
- Purchase blev bygget uden status, så koden afviger fra state machine'en og ER-diagrammet
- Problemer med branch-reglerne på GitHub forsinkede merges

**Hvad gør vi anderledes i sprint 2?**

| Handling | Ansvarlig |
|---|---|
| Kun stories fra det nuværende sprint; er man færdig, hjælper man de andre først | Alle |
| Pull requests reviewes samme dag | Lucas |
| Afvigelser mellem kode og diagrammer aftales i gruppen, før der kodes videre | Alle |
| Sprede opgaver mere ud i løbet af ugen | Alle |
| Hver person har mindst én story i gang fra dag 1 | Alle |
| Daily standup kl 10 på discord | Alle |

---

## 4. Opdaterede artefakter i dette sprint

- [x] Klassediagram (første version)
- [x] State machine for Purchase
- [x] Definition of Done
