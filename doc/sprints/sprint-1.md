# Sprint 1 – 23/11–29/11

**Sprintmål:** Fundamentet er på plads, og en gæst kan se videoerne pr. år, oprette en konto og logge ind.

---

## 1. Sprintplanning

**Dato:** 24/11 · **Deltagere:** [navne]

**Kapacitet:** Første sprint, så velocity var ukendt. Vi planlagde forsigtigt, fordi opsætning (repo, Spring Boot, database, GitHub Projects) også skulle laves.

**Valgte user stories**

| Issue | User story | Point | Ansvarlig |
|---|---|---|---|
| #6 | Oprette en konto | 5 | [navn] |
| #7 | Logge ind og ud | 3 | [navn] |
| #16 | Oprette et event | 3 | [navn] |
| #3 | Se videoer grupperet pr. år | 3 | [navn] |
| #4 | Se en videos detaljer | 2 | [navn] |
| | **I alt** | **16** | |

**Rækkefølge efter afhængigheder:** Konto → login → event → katalog → videodetaljer. Fundamentet (entities, repositories, databaseopsætning) blev lavet først af [navn], så resten af gruppen kunne bygge videre på det.

---

## 3. Sprint review

**Dato:** [dato] · **Deltagere:** [teamet + kunden?]

**Færdigt:**
- Fundament: entities (`Account`, `Event`, `Speaker`, `Video`), repositories og MySQL-opsætning
- #6 Oprette en konto
- #7 Logge ind og ud
- #16 Oprette et event (admin)
- #3 Se videoer grupperet pr. år
- [Tilføjet undervejs: #5 Søgning, #20 Handelsbetingelser/CVR, købslogik til #9–#11 – ret listen]

**Ikke nået (tilbage i backloggen / videre til sprint 2):**
- #4 Se en videos detaljer – [grund]
- [andre]

**Kundens feedback:**
- [Hvis kunden så sprintet – ellers: "Ingen demo i sprint 1. Første demo planlagt til slutningen af sprint 2."]

**Burnup:** `../burndown/sprint-1.png`

| Planlagt (start) | Omfang (slut) | Færdig | Velocity |
|---|---|---|---|
| 16 point | ca. 27 point | ca. 20 point | ca. 20 |

**Hvad viser grafen?**
- Omfanget steg fra 16 til ca. 27 point den 23.–24. november, fordi stories, der ikke var planlagt, blev lavet og flyttet ind i sprintet.
- Der blev ikke færdiggjort noget efter den 26. november (den færdige linje er flad).

---

## 4. Retrospektiv

**Dato:** [dato] · **Deltagere:** [teamet]

**Hvad gik godt?**
- [fx Fundamentet blev lavet først, så alle byggede på samme entities]
- [fx Fælles CLAUDE.md og Definition of Done gav ensartet kode]
- [fx Pull requests med `Closes #` holdt boardet opdateret automatisk]

**Hvad gik mindre godt?**
- [fx Et teammedlem lavede stories uden for sprintet i stedet for de planlagte]
- [fx Intet blev færdigt de sidste dage af sprintet – hvorfor?]
- [fx Purchase blev bygget uden status, så koden afviger fra state machine'en og ER-diagrammet]
- [fx Problemer med branch-reglerne på GitHub forsinkede merges]

**Hvad gør vi anderledes i sprint 2?**

| Handling | Ansvarlig |
|---|---|
| [fx Kun stories fra det nuværende sprint; er man færdig, hjælper man de andre først] | Alle |
| [fx Pull requests reviewes samme dag] | [navn] |
| [fx Afvigelser mellem kode og diagrammer aftales i gruppen, før der kodes videre] | Alle |

---

## 5. Opdaterede artefakter i dette sprint

- [x] Klassediagram (første version)
- [x] State machine for Purchase
- [x] Definition of Done
- [ ] [ER-diagram – SPEAKER-tabel og event_year]
