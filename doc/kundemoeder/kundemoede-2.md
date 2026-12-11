# Kundemøde 2 – [dato for demoen] (sprint 2-review)

**Deltagere:** Lucas, Mads, Jan, Damola + Henrik Jørgensen (kunde)
**Fravær:** [navne eller "Ingen"]
**Referent:** Mads
**Sted/form:** [fysisk møde eller online]
**Formål:** Første demo for kunden: vise, at en kunde kan se kataloget, oprette en konto, logge ind, købe en video med testbetaling og afspille den (sprintmålet for sprint 2)

---

## Dagsorden

1. Demo af kataloget pr. år, søgning og videodetaljer (også som gæst)
2. Demo af oprettelse af konto og login
3. Demo af køb: "Bekræft køb" med fortrydelsesret → testbetaling → kvittering på mail
4. Demo af afspilning (enkeltkøb og årspas), låst afspiller uden køb og "Mine køb"
5. Demo af admin: tilføj, redigér og skjul videoer, og salgsoversigt
6. Feedback og næste skridt

På dette tidspunkt fandtes talerprofiler, talerkonti, "Mine foredrag", notifikationer og kommentarer endnu ikke. De blev bygget i sprint 3 og vist på [kundemøde 3](kundemoede-3.md).

## Spørgsmål og svar

Der blev ikke stillet faste spørgsmål. Kunden kommenterede undervejs i demoen (se "Feedback").

## Beslutninger

- Funktionerne fra demoen beholdes, som de er.

## Feedback

- **Kunden kunne lide:** Henrik syntes, at de forskellige punkter i demoen var gode, og han kunne godt lide dem.
- **Kunden vil have ændret:** Intet nævnt på mødet.

## Konsekvenser for projektet

Feedbacken bekræftede de funktioner, der allerede var bygget, så den gav ingen nye ændringer i backloggen. Sprint 3 byggede videre med talerprofiler, talerkonti og kommentarer.

## Åbne punkter til næste møde

Punkterne fra [kundemøde 1](kundemoede-1.md) var stadig åbne:

- [ ] Vælge videotjeneste og betalingsudbyder. Indtil da bruger vi test-udgaver bag `VideoProvider` og `PaymentProvider`.
- [ ] Aftale de endelige priser for enkeltkøb og årspas.
- [ ] Bekræfte over for kunden, at videoer, der lægges op senere, automatisk er med i årspasset for det år.
- [ ] Vise wireframes til kunden.

**Næste møde:** Sprint 3-review 11/12 ([kundemøde 3](kundemoede-3.md)).
