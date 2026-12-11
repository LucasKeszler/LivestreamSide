# Kundemøde 3 – 11. december 2026 (sprint 3-review)

**Deltagere:** Lucas, Mads, Jan, Damola + Henrik Jørgensen (kunde)
**Fravær:** Ingen
**Referent:** Mads
**Sted/form:** Fysisk møde
**Formål:** Vise kunden de nye funktioner fra sprint 3 (talerprofiler, talerkonti og kommentarer) og få feedback, før projektet afleveres

---

## Dagsorden

1. Demo af talerprofiler og taleroversigten
2. Demo af talerkonti og "Mine foredrag"
3. Demo af kommentarer under videoerne
4. Feedback og næste skridt

## Spørgsmål og svar

| Spørgsmål | Kundens svar |
|---|---|
| Hvad synes du om talersiden og talerprofilerne? | Godt. Det er godt, at en taler har en profil med oplysninger om, hvem personen er, og hvilke videoer vedkommende har talt i. |
| Giver det mening, at talere kan koble deres konto til profilen og se deres egne foredrag gratis? | Ja, det er en god idé. |
| Skal brugerne kunne skrive kommentarer under videoerne? | Ja, det er godt, at man kan kommentere under hver video. |
| (Kundens egen kommentar til videokortene) | Antal visninger pr. video skal ikke vises, fordi man så kan regne ud, hvor meget vi har tjent på en video. |

## Beslutninger

- Talerprofilerne og taleroversigten beholdes, som de er.
- Talere kan koble deres konto til deres profil og se deres egne foredrag gratis.
- Kommentarerne under videoerne beholdes.
- Antal visninger pr. video fjernes fra siden.

## Feedback

- **Kunden kunne lide:** Alle tre nye funktioner: talerprofilerne (hvem taleren er, og hvilke videoer vedkommende har talt i), at talere kan se deres egne foredrag gratis, og at man kan kommentere under hver video.
- **Kunden vil have ændret:** Antal visninger pr. video skal ikke vises. Ganger man visningerne med prisen, kan man regne ud, hvor meget vi har tjent på en video.

Vores spørgsmål var mest ja/nej-spørgsmål, som gør det let at svare "ja". Ved et nyt møde bør vi stille mere åbne spørgsmål (fx "Hvad mangler du?") eller lade kunden prøve siden selv, som i usability-testen.

## Konsekvenser for projektet

Feedbacken bekræftede de nye funktioner, men gav én ændring i backloggen.

| Ændring | Påvirker | Issue |
|---|---|---|
| Fjern antal visninger fra videokortene (forsiden, talerprofilen og søgningen) | Backlog, `fragments/video-stats`, `ViewCount` | Ikke oprettet endnu |

## Åbne punkter til næste møde

Følgende punkter fra kundemøde 1 og 2 blev ikke taget op på dette møde og står stadig åbne:

- [ ] Vælge videotjeneste og betalingsudbyder. Indtil da bruger vi test-udgaver bag `VideoProvider` og `PaymentProvider` (beslutningslog B4).
- [ ] Aftale de endelige priser for enkeltkøb og årspas. Priserne i demodataene er vores eget bud.
- [ ] Bekræfte over for kunden, at videoer, der lægges op senere, automatisk er med i årspasset for det år (sådan virker systemet i dag).
- [ ] Vise wireframes til kunden (fra kundemøde 1). Kunden har i stedet set det færdige system ved to demoer.

Nyt punkt fra dette møde:

- [ ] Køre usability-testen med kunden. Planen står i [`../usability-test.md`](../usability-test.md), men testen blev ikke kørt før afleveringen.

**Næste møde:** Ikke aftalt. Projektet afleveres 11/12, samme dag som dette møde.
