# Kundemøde 1 – uge 47 (16.–22. november 2026)

**Deltagere:** Mads + Henrik Jørgensen (kunde)
**Fravær:** Lucas, Jan og Damola deltog ikke. Mads repræsenterede gruppen.
**Referent:** Mads
**Sted/form:** Fysisk møde
**Formål:** Afklare kundens krav til hjemmesiden og købsmodellen, før projektet starter

---

## Dagsorden

1. Kundens idé: videoer af taler og foredrag fra Folkemødet
2. Købsmodel: enkeltkøb og årspas
3. Rettigheder og CVR-nummer

## Spørgsmål og svar

| Spørgsmål | Kundens svar |
|---|---|
| Hvad skal siden indeholde? | Taler og foredrag fra Folkemødet på Bornholm som videoer. Der er ét Folkemøde pr. år. |
| Hvordan skal brugerne betale? | Et engangsbeløb. Enten et beløb pr. video (enkeltkøb) eller et årspas til alle videoer fra ét bestemt Folkemøde. |
| Gælder årspasset også de følgende år? | Nej. Årspasset gælder kun det år, det er købt til. Næste års Folkemøde kræver et nyt årspas. |
| Får man rabat på årspasset, hvis man allerede har købt enkeltvideoer fra samme år? | Nej, der gives ingen rabat. |
| Hvad skal der ske, hvis brugeren allerede har adgang til en video? | Så skal køb-knappen ikke vises. |
| Har kunden rettighederne til at lægge videoerne ud og tage betaling for dem? | Ja. |
| Har kunden et CVR-nummer, som kan stå på siden? | Ja. |

## Beslutninger

- Der er ét event pr. år, og videoerne grupperes pr. event.
- Der er to købstyper: enkeltkøb af én video og årspas til ét event.
- Årspasset gælder kun det event, det er købt til.
- Der gives ingen rabat på årspasset.
- Køb-knappen skjules, når brugeren allerede har adgang.
- Kundens CVR-nummer bruges på siden og til moms og bogføring.

## Feedback

- Der var ingen demo på dette møde, fordi det var det første møde før projektstart. Kundens feedback på systemet indsamles ved første demo.

## Konsekvenser for projektet

| Ændring | Påvirker | Issue |
|---|---|---|
| Brugeren skal kunne købe en enkelt video | Backlog, `Purchase` | #9 |
| Brugeren skal kunne købe et årspas til ét event | Backlog, `Purchase`, `Event.yearPassPrice` | #10 |
| Køb af noget, brugeren allerede har adgang til, skal skjules og afvises i backenden | Backlog, `PurchaseService` | #11 |
| Ét Folkemøde pr. år, så året skal være unikt | ER-diagram, `Event` | #16 |
| CVR-nummer, handelsbetingelser og privatlivspolitik skal stå på siden | Footer, `CompanyInfoAdvice` | #20 |

## Åbne punkter til næste møde

- [x] Vise wireframes til kunden og rette flowet til (vist på mødet)
- [x] Fortælle kunden, at videoer, der lægges op senere, automatisk er med i årspasset for det år (forklaret på mødet)
- [ ] Aftale de endelige priser for enkeltkøb og årspas. Vi aftalte at fastsætte priserne, når systemet er færdigt. Indtil da bruger demodataene vores eget bud.
- [ ] Vælge videotjeneste og betalingsudbyder

**Næste møde:** Første demo for kunden ved slutningen af sprint 2 (06/12).
