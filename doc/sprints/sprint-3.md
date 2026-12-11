# Sprint 3 – 07/12–13/12

**Sprintmål:** Konsolidering. Systemet er stabilt, dokumentationen i `doc/` passer med koden, og alle i teamet kan forklare løsningen til eksamen.

> **Status:** Afleveringen var fredag 11/12, før sprintet sluttede søndag 13/12. Dokumentet beskriver sprintet frem til afleveringen. Review og retro er holdt internt i teamet (se afsnit 3 og 4).

---

## 1. Sprintplanning

**Dato:** [udfyld – 07/12?] · **Deltagere:** Lucas, Mads, Jan, Damola

**Kapacitet:** Alle 4, men en stor del af ugen gik til at gøre projektet klar til aflevering. Velocity fra sprint 2 var 51 point, men vi planlagde bevidst færre features. Fokus var at samle trådene, ikke at bygge nyt.

**Valgte user stories / opgaver**

| Issue | Opgave | Point | Ansvarlig |
|---|---|---|---|
| #52 | Talerprofiler og taleroversigt (inkl. admin-talere og søgefelt i headeren) | [x] | Mads |
| #56 | Forbedringer af talerprofiler (hover-kort, "Alle videoer"-knap, CVR i footer) | [x] | Mads |
| [#x] | Filtrering på år, så årstallene følger med, når man scroller | [x] | Mads |
| [#x] | Talerkonti: bekræft e-mail, kobling til talerprofil, "Mine foredrag" og kommentarer (`user-stories/mine-foredrag.md`) | [x] | Mads |
| [#x] | Større videokort og CSS-rettelser | [x] | Mads |
| [#x] | ER-diagram v3, klassediagram v4 og state machine for SpeakerClaim | [x] | Mads |
| [#x] | Analyse-, design- og procesartefakter i `doc/` (se afsnit 5) | [x] | Lucas |
| [#x] | Gennemgang af koden, så alle kan forklare den | – | Alle |
| | **I alt** | **[x]** | |

> Ret listen efter boardet med filteret `iteration:"Iteration 3"`. Opgaver uden issue står med [#x]: opret dem, eller skriv "intet issue" (se retro).

**Afhængigheder og risici:**
- Talerkobling (B og C i `mine-foredrag.md`) kræver bekræftet e-mail (story A) først.
- Afleveringen ligger før sprintslut, så sprintet kan ikke lukkes helt (risikoregister).
- Kravet om to repos (frontend og backend) blev opdaget sent. Vi beholdt ét repo, se beslutningslog B1.

---

## 2. Daily standup – noter

| Dato | Blokering / beslutning |
|---|---|
| 07/12 | År-filter, talerprofiler og forbedringer blev merget samme dag (#51, #55, #57). |
| 08/12 | Talerkonti og "Mine foredrag" merget (#59). Diagrammerne opdateret, så de passer med de nye tabeller og klasser (#60). |
| [dato] | Vi opdagede, at opgavebeskrivelsen kræver to repos. Beslutning: beholde ét repo og forklare valget ærligt (beslutningslog B1, mail til underviser). |
| 11/12 | Gennemgang af `doc/`: manglende artefakter lavet, pladsholdere fundet og fordelt i teamet. |

---

## 3. Sprint review

**Dato:** [udfyld] · **Deltagere:** Lucas, Mads, Jan, Damola [+ Henrik, hvis han så det]

**Demonstreret / færdigt:**
- Talerprofiler og taleroversigt, med søgning i headeren
- Filtrering på år
- Talerkonti: e-mailbekræftelse, kobling til talerprofil og "Mine foredrag"
- Opdaterede diagrammer: ER v3, klassediagram v4, state machine for SpeakerClaim
- Nye artefakter: use-case-diagram og -beskrivelser, domænemodel, sekvensdiagram, arkitektur, risikomatrix og -register, testpyramide, velocity, Double Diamond, accessibility-tjek, usability-testplan, beslutningslog, teamkontrakt

**Ikke nået (tilbage i backloggen):**
- Rettelser fra accessibility-tjekket (kontrast på #808080, `role="alert"`, skip link)
- Usability-test med rigtige brugere [ret, hvis I når at køre den]
- Rigtig betaling (Stripe), rigtig videotjeneste og rigtig mail – de kører stadig som test-udgaver bag interfaces (beslutningslog B4)

**Kundens feedback:**
- [udfyld – eller "Ingen kundedemo i sprint 3"]

**Burnup:** [`../burndown/sprint-3.png`](../burndown/sprint-3.png) (øjebliksbillede fra 11/12)

| Planlagt | Færdig (11/12) | Velocity |
|---|---|---|
| [x] point | [x] point | [x] |

Burnup viser ikke hele sprintet. Dokumentation og kodegennemgang var for det meste ikke oprettet som issues, så det arbejde ses ikke på grafen.

---

## 4. Retrospektiv

**Dato:** [udfyld] · **Deltagere:** Lucas, Mads, Jan, Damola

**Hvad gik godt?**
- Vi fik lavet de artefakter, der manglede, og de passer med koden.
- Sprintmålet var realistisk: vi stoppede med at tage store nye features ind og brugte tiden på at forstå og dokumentere systemet.
- Pull requests blev reviewet samme dag (handling fra sprint 2).
- Vi brugte pair programming på de sværeste dele.

**Hvad gik mindre godt?**
- Vi læste opgavebeskrivelsen for sent og missede kravet om to repos.
- Meget arbejde havde intet issue (dokumentation, kodegennemgang), så burnup viser ikke, hvad vi lavede.
- Det meste af koden i sprintet blev skrevet af én person, og nogle commits har uklare beskeder (fx "f").
- Afleveringen lå før sprintslut, så review og retro blev holdt tidligere end planlagt.

**Hvad ville vi gøre anderledes i næste projekt?**

| Handling | Ansvarlig |
|---|---|
| Gennemgå opgavebeskrivelsen og lav en kravtjekliste ved projektstart | Scrum Master |
| Al opgave, også dokumentation og gennemgang, oprettes som issue i sprintet | PO |
| Fordel stories, så alle skriver kode i hvert sprint | Alle |
| Brug `Co-authored-by` i commits ved pair programming | Alle |

**Opfølgning på handlinger fra sidste retrospektiv:**

| Handling | Blev den gjort? Virkede den? |
|---|---|
| Pull requests reviewes samme dag, og linket deles i chatten | [udfyld] |
| "Pull `dev` før ny branch", og merge `dev` ind før PR | Delvist. Vores artefakt-branch var bygget på en gammel `dev` og skulle merges op. |
| Intet arbejde uden et issue i sprintet | Nej. Dokumentationsarbejdet havde intet issue. |
| `dev → staging` før hver kundedemo | [udfyld] |

---

## 5. Opdaterede artefakter i dette sprint

- [x] ER-diagram v3 og klassediagram v4 (talerkonti, e-mailbekræftelse, kommentarer)
- [x] State machine – SpeakerClaim v1
- [x] Use-case-diagram og use-case-beskrivelser (`use-cases.md`)
- [x] Domænemodel v1
- [x] Sekvensdiagram for køb og afspilning
- [x] Arkitekturdiagram
- [x] Risikomatrix og risikoregister
- [x] Testpyramide og velocity-graf
- [x] Branching-diagram og Double Diamond
- [x] Accessibility-tjek (`accessibility.md`)
- [x] Usability-testplan (`usability-test.md`)
- [x] Beslutningslog (`beslutningslog.md`) og teamkontrakt (`teamkontrakt.md`)
- [x] Sprint 2-dokumentation udfyldt
