# Definition of Done – Folkemødet Videoer

Fælles aftale for, hvornår noget er **færdigt**. En user story må først flyttes til *Done*, når alle punkter er opfyldt. Er et punkt ikke relevant for en story, skrives det kort i pull requestet.

## User story

**Funktionalitet**
- [ ] Alle acceptkriterier i issuet er opfyldt.
- [ ] Det virker i browseren fra start til slut (Thymeleaf-side → controller → database og tilbage).
- [ ] Fejltilfælde giver en forståelig besked til brugeren, ikke en stacktrace.

**Kode**
- [ ] Følger lagdelingen Controller → Service → Repository, uden forretningslogik i controllere eller skabeloner.
- [ ] Følger konventionerne i `CLAUDE.md` (engelske navne i koden, constructor injection).
- [ ] Ingen hemmeligheder i koden (kodeord og API-nøgler ligger i miljøvariabler).
- [ ] Ingen udkommenteret kode, døde `System.out.println` eller ubrugte imports.

**Sikkerhed og adgang**
- [ ] Adgangsregler tjekkes i backenden, ikke kun ved at skjule knapper i Thymeleaf.
- [ ] Admin-funktioner kræver rollen ADMIN.

**Test**
- [ ] Projektet bygger uden fejl (`./mvnw verify`).
- [ ] Alle tests består.
- [ ] Ny forretningslogik har mindst én unit test (fx `hasAccess()` og købsregler).

**Review og Git**
- [ ] Koden ligger på en feature-branch (`feature/<issue-nr>-navn`).
- [ ] Pull request indeholder `Closes #<issue-nr>` og en kort beskrivelse.
- [ ] Pull request er reviewet og godkendt af en anden end forfatteren.
- [ ] Merget til `main`.

**Dokumentation**
- [ ] Relevante diagrammer i `doc/` er opdateret (ER-diagram, klassediagram, state machine).
- [ ] Ændringer i databasen er afspejlet i ER-diagrammet og stadig i 3NF.

**Board**
- [ ] Issuet er lukket og står som *Done* på boardet med storypoints udfyldt.

## Sprint

Et sprint er færdigt, når:

- [ ] Alle stories i sprintet opfylder Definition of Done ovenfor, eller er flyttet tilbage til backloggen.
- [ ] `main` bygger og kan køre lokalt.
- [ ] Sprint review er holdt, og kundens feedback er skrevet ind som issues eller noter i `doc/`.
- [ ] Retrospektiv er holdt (hvad gik godt, hvad skal vi gøre bedre).
- [ ] Burnup/burndown er gemt som `doc/burndown/sprint-<nr>.png`.

---

*Definition of Done kan ændres ved retrospektivet, hvis teamet er enige.*
