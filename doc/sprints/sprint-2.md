# Sprint 2 – 30/11–06/12

**Sprintmål:** Demo for kunden, hvor en kunde kan se kataloget, oprette en konto, logge ind, købe en video med testbetaling og afspille den.

---

## 1. Sprintplanning

**Dato:** 30/11 · **Deltagere:** Lucas, Jan, Mads, Damola

**Kapacitet:** Alle 4. Velocity fra sprint 1: 20 point. Vi planlagde 35 point, fordi fundamentet (projekt, database, login og katalog) var på plads fra sprint 1, og vi øgede kapaciteten for at nå demoen.

**Valgte user stories**

| Issue | User story | Point  | Ansvarlig    |
|---|---|--------|--------------|
| #30 | Købsstatus og testbetaling (Purchase følger state machine'en) | 8      | Lucas        |
| #12 | Fortrydelsesret: "Bekræft køb" før betaling | 2      | Lucas + Mads |
| #14 | Se mine køb og aktive årspas | 3      | Lucas + Mads |
| #4 | Se en videos detaljer | 2      | Lucas        |
| #13 | Afspille købte videoer | 5      | Mads         |
| #17 | Tilføje en video (admin) | 5      | Damola       |
| #15 | Kvittering på mail | 5      | Mads         |
| #8 | Nulstil adgangskode | 5      | Mads         |
| | **I alt** | **35** |              |

Stories med to navne er lavet med pair programming på én computer, så commits står kun under én person i git.

**Kom ind under sprintet (+16 point):**

| Issue | User story | Point  | Ansvarlig |
|---|---|--------|---|
| #18 | Redigér og skjul videoer (admin) | 3      | Mads |
| #19 | Salgsoversigt (admin) | 5      | Mads |
| #50 | Forbedringer af købsflow og header efter gennemgang af siden | 8      | Mads |
| | **I alt** | **16** | |

**Afhængigheder og risici:**
- #12, #13 og #14 krævede, at `Purchase` først fulgte state machine'en (#30): kun et køb med status PAID giver adgang.
- #13 (afspilning) byggede på videosiden fra #4.
- Betalings- og videotjeneste var ikke valgt. Derfor brugte vi test-udgaver bag interfaces (`PaymentProvider`, `VideoProvider`), se beslutningslog B4.

---

## 2. Daily standup – noter

| Dato | Blokering / beslutning |
|---|---|
| 01/12 | Ny branching-strategi efter forslag fra underviseren: `feature → dev → staging → main` med rulesets (`branching-strategi.md`). |
| 02/12 | Købsflowet besluttet: et køb starter som PENDING, et ufærdigt køb genbruges, og ulovlige statusskift afvises ("alt eller intet"). "Mine køb" viser kun PAID og REFUNDED. |
| 02/12 | Teamet kunne ikke finde PR'en for #30. Beslutning: skriv linket i chatten, når en PR er klar til review. |
| 03/12 | #12 og #14 var lavet før købsflowet kom i `dev` og skulle tilpasses. Beslutning: "Bekræft køb" er eneste vej ind i et køb, så `PurchaseController` blev fjernet. |
| 03/12 | Demodata (`data.sql`) og H2-database til tests tilføjet, og `/search` gjort offentlig, så demoen kan køre. |
| 04/12 | Videosiden er offentlig med `/videos/*` (ikke `/**`), så afspilning stadig kræver login. `NotFoundException` giver 404 i hele systemet. |

---

## 3. Sprint review

**Dato:** 06/12 · **Deltagere:** Mads + Henrik (kunde). Lucas, Jan og Damola deltog ikke, så Mads viste demoen for gruppen.

**Demonstreret:**
- Katalog pr. år, søgning og videodetaljer, også som gæst
- Opret konto og log ind
- Køb af video: "Bekræft køb" med fortrydelsesret → testbetaling → kvittering på mail
- Afspilning af købt video (enkeltkøb og årspas) og låst afspiller uden køb
- Mine køb
- Admin: tilføj, redigér og skjul videoer, og salgsoversigt

**Ikke nået (tilbage i backloggen):**
- Intet – alle 11 stories blev færdige.

**Kundens feedback:**
- Henrik syntes, at de forskellige punkter i demoen var gode, og han kunne godt lide dem. Se [`../kundemoeder/kundemoede-2.md`](../kundemoeder/kundemoede-2.md).

**Ændringer i backloggen som følge af feedback:**

| Ændring | Issue |
|---|---|
| Ingen. Feedbacken bekræftede de funktioner, der var bygget. | – |

**Burnup:** [`../burndown/sprint-2.png`](../burndown/sprint-2.png)

| Planlagt | Færdig | Velocity |
|---|---|---|
| 35 → 51 point | 51 point | 51 |

Scope voksede med 16 point undervejs. Fra 4/12 til 5/12 blev intet lukket (PR'er ventede i review og skulle tilpasses købsflowet), og over halvdelen af sprintet blev lukket det sidste døgn.

---

## 4. Retrospektiv

**Dato:** 06/12 · **Deltagere:** Lucas, Mads, Jan, Damola

**Hvad gik godt?**
- Sprintmålet blev nået: hele flowet fra katalog til afspilning virker.
- Købsflowet følger state machine'en, og adgangsreglen findes kun ét sted (`hasAccessToVideo`).
- Betaling, video og mail ligger bag interfaces, så rigtige tjenester kan sættes ind senere.
- Tests kører på H2 og kræver ikke MySQL, så de virker hos alle.
- Branching med `dev`, `staging` og `main` og review på alle PR'er.

**Hvad gik mindre godt?**
- Arbejdet hobede sig op i review (plateau 4/12–5/12 og slutspurt).
- To PR'er (#28 og #29) var bygget på en gammel `dev` og skulle tilpasses købsflowet.
- Scope voksede med 16 point, og noget arbejde havde intet issue (fx live-søgning og logo).
- Demoen kørte ikke fra `staging`, selvom strategien siger det.
- Flere branches og PR-titler fulgte ikke navnereglen (`feature/<nr>-kort-navn`).

**Hvad gør vi anderledes i næste sprint?**

| Handling | Ansvarlig |
|---|---|
| Pull requests reviewes samme dag, de oprettes, og linket deles i chatten | Lucas (SM) |
| "Pull `dev` før ny branch", og merge `dev` ind i branchen før PR | Alle |
| Intet arbejde uden et issue i sprintet, heller ikke dokumentation | Mads (PO) |
| `dev → staging` før hver kundedemo | Lucas (DevOps) |

**Opfølgning på handlinger fra sidste retrospektiv:**

| Handling | Blev den gjort? Virkede den? |
|---|---|
| Kun stories fra det nuværende sprint | Delvist. Der kom stadig 16 point ind, men nu som bevidste valg for at nå demoen. |
| Daily standup kl. 10 på Discord | Delvist. Standup blev holdt nogle dage, men ikke fast hver dag. |

---

## 5. Opdaterede artefakter i dette sprint

- [x] ER-diagram v2: `status` og `payment_reference` på PURCHASE, unique-constraints fjernet
- [x] State machine – Purchase v2: hver overgang er én metode på `Purchase`
- [x] Klassediagram v2 (køb og betaling) og v3 (checkout, Mine køb, videodetaljer, afspilning)
- [x] Branching-strategi (`branching-strategi.md`)
- [x] `CLAUDE.md`: købsflow, routes og regler, så hele teamet (og deres AI-assistenter) følger de samme aftaler
- [x] Demodata (`data.sql`) og testopsætning på H2
