# Teamkontrakt – Folkemødet Videoer

> **UDKAST.** Det med almindelig tekst er aftaler, der allerede står i vores andre dokumenter (README, DoD, branching-strategi, sprint-1.md). Alt i **[firkantede parenteser]** er forslag, som teamet skal rette eller bekræfte. Fjern denne boks, når alle har godkendt.

**Team:** Lucas, Mads, Jan og Damola
**Periode:** 23/11–13/12 2026 (3 sprints á 1 uge)
**Kunde:** Henrik Jørgensen

## 1. Roller

| Rolle | Hvem | Ansvar |
|---|---|---|
| Product Owner | Mads | Kundekontakt, prioriterer backloggen, accepterer stories ved review |
| Scrum Master | Lucas | Faciliterer ritualerne, fjerner blokeringer, holder øje med boardet |
| DevOps / repo-ansvarlig | Lucas | Rulesets, flytter kode `dev → staging → main`, releases |
| Udviklere | Alle fire | Vælger stories fra sprintet, skriver kode, tests og dokumentation, reviewer hinanden |

## 2. Mødetider og ritualer

| Ritual | Hvornår | Varighed | Indhold |
|---|---|---|---|
| Daily standup | Hver hverdag kl. 10 på Discord | 15 min | Hvad har jeg lavet siden i går? Hvad laver jeg i dag? Er jeg blokeret? |
| Sprint planning | Mandag [kl. 9] | [1 time] | Vælg stories til sprintmålet, opdel i tasks, estimér |
| Backlog refinement | [Torsdag, 30 min] | | Prioritér, del store stories op, estimér nye |
| Sprint review / demo | Sidste dag i sprintet, med kunden | [30 min] | Vis det færdige. Kundens feedback skrives i et kundemødereferat |
| Retrospektiv | Efter review | [30 min] | Hvad gik godt? Hvad skal vi gøre bedre? Højst 2 konkrete tiltag til næste sprint |

**Arbejdstid:** [kl. 9–15 på hverdage]. **Fremmøde:** [fysisk i skolen man–tor, fredag online].
**Kommer man for sent eller bliver forhindret:** skriv på Discord **før** standup.

## 3. Kommunikation

- **Discord** er vores kanal til alt dagligt. [Svar inden for 2 timer i arbejdstiden.]
- **GitHub Projects** er sandheden om, hvem der laver hvad. Flyt dit kort, når status ændrer sig.
- **Pull requests:** skriv i chatten, når en PR er klar til review. Den skal reviewes [samme dag].
- **Beslutninger**, der ændrer flow, arkitektur eller regler, skrives i `CLAUDE.md` eller `doc/beslutningslog.md`, så ingen (og ingen AI-assistent) arbejder ud fra gamle aftaler.

## 4. Arbejdsopgaver og estimering

- **Story points** måler relativ størrelse (kompleksitet + arbejde + usikkerhed) med Fibonacci-tal (1, 2, 3, 5, 8, 13). Vi estimerer sammen [med planning poker].
- **Velocity:** vi planlægger efter det, vi faktisk nåede i forrige sprint, ikke efter, hvad vi håber.
- **Én story ad gangen:** tag kun stories fra det nuværende sprint. Er du færdig, så hjælp de andre eller sig til ved standup, før du tager en ny fra backloggen. (Læring fra sprint 1.)
- **Ikke-funktionelt arbejde** (dokumentation, diagrammer, oprydning) oprettes også som opgaver, så det kan ses på boardet. (Læring fra sprint 3.)
- **Pair programming:** [bruges ved svære eller nye ting, fx sikkerhed og betaling, og når én sidder fast i mere end 30 minutter].

## 5. Kvalitet

- En story er først færdig, når den opfylder **Definition of Done** (`definition-of-done.md`).
- Al kode går via **pull request til `dev` med 1 godkendelse** fra en anden end forfatteren (`branching-strategi.md`).
- Alle tests skal være grønne før merge.
- Commit-beskeder på dansk i bydeform. Branch-navn: `feature/<issue-nr>-kort-navn`.
- **AI-værktøjer** må gerne bruges, men den, der committer, skal kunne forklare koden. `CLAUDE.md` holdes opdateret, så alles assistenter følger de samme regler.

## 6. Når noget går galt

- **Blokeret:** sig det ved standup eller med det samme på Discord. Ingen sidder fast alene i mere end [en halv dag].
- **Uenighed om en teknisk løsning:** den, der har opgaven, foreslår. Teamet beslutter ved standup. Kan vi ikke blive enige, afgør [PO for prioritet / flertal for teknik].
- **Overholdes kontrakten ikke:** det tages op ved retrospektivet. Sker det igen, tager [Scrum Master] en snak med personen. Herefter inddrages underviseren.

## 7. Underskrift

Vi har læst og er enige i kontrakten. Den kan ændres ved et retrospektiv, hvis alle er enige.

| Navn | Dato |
|---|---|
| Lucas | |
| Mads | |
| Jan | |
| Damola | |
