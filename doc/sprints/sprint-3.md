# Sprint 3 – 07/12–13/12

**Sprintmål:** Konsolidering. Systemet er stabilt, dokumentationen i `doc/` passer med koden, og alle i teamet kan forklare løsningen til eksamen.

---

## 1. Sprintplanning

**Dato:** 07/12 · **Deltagere:** Lucas, Mads, Jan, Damola

**Kapacitet:** Alle 4. Velocity fra sprint 2: 51 point. Afleveringen lå fredag 11/12, før sprintet sluttede søndag 13/12, så en stor del af ugen gik til at gøre projektet klar til aflevering. Vi planlagde bevidst færre features. Fokus var at samle trådene, ikke at bygge nyt.

**Valgte user stories**

| Issue | User story | Point | Ansvarlig |
|---|---|---|---|
| #52 | Talerprofil og talerside (PR #55) | 8 | Mads |
| #53 | Admin opretter talere og vælger dem ved videoer (PR #55) | 8 | Mads |
| #54 | Søgefelt i headeren med forslag (PR #55) | 5 | Mads |
| #56 | Forbedringer af talerprofiler: hover-kort, "Alle videoer"-knap, CVR i footer (PR #57) | 5 | Mads |
| intet issue (PR #51) | Filtrering på år, så årstallene følger med, når man scroller | 5 | Mads |
| #66 (PR #60) | ER-diagram v3, klassediagram v4 og state machine for SpeakerClaim | 3 | Mads |
| #67 (PR #62) | Analyse-, design- og procesartefakter i `doc/` (se afsnit 5) | 3 | Lucas |
| – | Gennemgang af koden, så alle kan forklare den | – | Alle |
| | **I alt** | **37** | |

**Kom ind under sprintet (+11 point):**

| Issue | User story | Point | Ansvarlig |
|---|---|---|---|
| #64 (PR #59) | Talerkonti: bekræft e-mail, kobling til talerprofil, "Mine foredrag", notifikationer og kommentarer (`user-stories/mine-foredrag.md`) | 8 | Mads |
| #65 (PR #58) | Større videokort og CSS-rettelser | 3 | Mads |
| | **I alt** | **11** | |

Issue-kolonnen viser issuet og den pull request, der lukkede det. Issue #64–#67 blev først oprettet 11/12, efter at arbejdet var merget, så det kan følges på boardet. År-filteret står kun med PR-nummer, og kodegennemgangen har intet issue. Det hænger sammen med læringen i retroen om, at alt arbejde skal oprettes som issue ved sprint planning.

**Afhængigheder og risici:**
- Talerkobling (B og C i `mine-foredrag.md`) krævede bekræftet e-mail (story A) først.
- Diagrammerne (#66) kunne først laves, når talerkonti og kommentarer (#64) var merget.
- Afleveringen lå før sprintslut, så sprintet kunne ikke lukkes helt (risikoregister).
- Kravet om to repos (frontend og backend) blev opdaget sent. Vi beholdt ét repo, se beslutningslog B1.

---

## 2. Daily standup – noter

| Dato | Blokering / beslutning |
|---|---|
| 07/12 | År-filter (PR #51), talerprofiler (PR #55, lukker #52–#54) og forbedringer (PR #57, lukker #56) blev merget samme dag. |
| 08/12 | Større videokort (PR #58) og talerkonti med "Mine foredrag" og kommentarer (PR #59) merget lige efter midnat. Diagrammerne opdateret, så de passer med de nye tabeller og klasser (PR #60). `dev` flyttet til `staging` (PR #61). |
| 11/12 | Vi opdagede, at opgavebeskrivelsen kræver to repos. Beslutning: beholde ét repo og forklare valget ærligt (beslutningslog B1, mail til underviser). |
| 11/12 | Gennemgang af `doc/`: manglende artefakter lavet, pladsholdere fundet og fordelt i teamet. |
| 11/12 | Vi opdagede, at flere opgaver aldrig havde fået et issue. Issue #64–#67 blev oprettet og lukket med henvisning til deres PR, så arbejdet kan følges på boardet. |

---

## 3. Sprint review

**Dato:** 11/12 · **Deltagere:** Lucas, Mads, Jan, Damola + Henrik (kunde)

**Demonstreret:**
- Talerprofiler og taleroversigt, med søgning i headeren og hover-kort på talernavne
- Filtrering på år og knappen "Alle videoer"
- Talerkonti: e-mailbekræftelse, kobling til talerprofil, blåt flueben og "Mine foredrag"
- Notifikationer og kommentarer på videoer (svar, likes og rapportering med admin-fanen "Rapporteringer")
- Større videokort og CSS-rettelser
- Opdaterede diagrammer: ER v3, klassediagram v4, state machine for SpeakerClaim
- Nye artefakter: use-case-diagram og -beskrivelser, domænemodel, sekvensdiagram, arkitektur, risikomatrix og -register, testpyramide, velocity, Double Diamond, accessibility-tjek, usability-testplan, beslutningslog, teamkontrakt

**Ikke nået (tilbage i backloggen):**
- Rettelser fra accessibility-tjekket (kontrast på #808080, `role="alert"`, skip link)
- Usability-test med rigtige brugere. Planen er skrevet (`usability-test.md`), men testen blev ikke kørt før afleveringen
- Rigtig betaling (Stripe), rigtig videotjeneste og rigtig mail – de kører stadig som test-udgaver bag interfaces (beslutningslog B4)

**Kundens feedback:**

Henrik var positiv over for de nye funktioner, men ville have én ting fjernet:
- **Talerprofiler:** Han kunne godt lide talersiden, og at en taler har en profil med oplysninger om, hvem personen er, og hvilke videoer vedkommende har talt i.
- **Talerkonti:** Han synes, det er en god idé, at talere kan koble deres konto til profilen og se deres egne foredrag gratis.
- **Kommentarer:** Han synes, det er godt, at man kan skrive kommentarer under hver video.
- **Antal visninger:** Han vil ikke have, at antal visninger pr. video vises, fordi man så kan regne ud, hvor meget vi har tjent på en video.

**Ændringer i backloggen som følge af feedback:**

| Ændring | Issue |
|---|---|
| Fjern antal visninger fra videokortene (forsiden, talerprofilen og søgningen) | Ikke oprettet endnu |

Se også [`../kundemoeder/kundemoede-3.md`](../kundemoeder/kundemoede-3.md).

**Burnup:** [`../burndown/sprint-3.png`](../burndown/sprint-3.png) (øjebliksbillede fra 11/12)

| Planlagt | Færdig (11/12) | Velocity |
|---|---|---|
| 37 → 48 point | 48 point | 48 |

Scope voksede med 11 point undervejs (talerkonti og større videokort). Burnup viser ikke hele sprintet:
- Grafen ender på 43 point, ikke 48, fordi år-filteret (5 point) ikke har et issue og derfor ikke er på boardet.
- Issue #64–#67 blev først oprettet 11/12, så deres 17 point ses først på grafen den dag, selvom arbejdet blev lavet 07/12–11/12.
- Kodegennemgangen har ingen point.

---

## 4. Retrospektiv

**Dato:** 11/12 · **Deltagere:** Lucas, Mads, Jan, Damola

**Hvad gik godt?**
- Vi fik lavet de artefakter, der manglede, og de passer med koden.
- Sprintmålet var realistisk: vi stoppede med at tage store nye features ind og brugte tiden på at forstå og dokumentere systemet.
- Pull requests blev reviewet samme dag (handling fra sprint 2).
- Vi brugte pair programming på de sværeste dele.

**Hvad gik mindre godt?**
- Vi læste opgavebeskrivelsen for sent og missede kravet om to repos.
- Flere opgaver fik først et issue bagefter (#64–#67), og kodegennemgangen fik aldrig et, så burnup viser ikke, hvornår arbejdet blev lavet.
- Scope voksede med 11 point, selvom sprintet skulle handle om konsolidering.
- Det meste af koden i sprintet blev skrevet af én person, og nogle commits har uklare beskeder (fx "f").
- Afleveringen lå før sprintslut, så review og retro blev holdt tidligere end planlagt.

**Hvad gør vi anderledes i næste projekt?**

| Handling | Ansvarlig |
|---|---|
| Gennemgå opgavebeskrivelsen og lav en kravtjekliste ved projektstart | Lucas (SM) |
| Alt arbejde, også dokumentation og gennemgang, oprettes som issue i sprintet | Mads (PO) |
| Fordel stories, så alle skriver kode i hvert sprint | Alle |
| Brug `Co-authored-by` i commits ved pair programming | Alle |

**Opfølgning på handlinger fra sidste retrospektiv:**

| Handling | Blev den gjort? Virkede den? |
|---|---|
| Pull requests reviewes samme dag, og linket deles i chatten | Ja. Alle PR'er i sprint 3 (#51, #55, #57–#60, #62, #63) blev reviewet af en anden og merget inden for et døgn, de fleste samme dag (#59 på 6 minutter, #62 på 7 minutter). |
| "Pull `dev` før ny branch", og merge `dev` ind før PR | Delvist. Vores artefakt-branch var bygget på en gammel `dev` og skulle merges op. |
| Intet arbejde uden et issue i sprintet | Nej. Talerkonti, videokort, diagrammer og artefakter fik først et issue bagefter (#64–#67), og år-filteret fik aldrig et. |
| `dev → staging` før hver kundedemo | Nej. `dev` blev først flyttet til `staging` 08/12 (PR #61), efter at sprint 2 sluttede 06/12. |

---

## 5. Opdaterede artefakter i dette sprint

- [x] ER-diagram v3: talerkonti, tokens, notifikationer og kommentarer
- [x] Klassediagram v4: talerkonti, e-mailbekræftelse, notifikationer og kommentarer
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
- [x] `CLAUDE.md`: talerkonti, notifikationer og kommentarer, så hele teamet (og deres AI-assistenter) følger de samme aftaler
