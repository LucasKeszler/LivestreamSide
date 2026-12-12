# Folkemødet Videoer – systemudviklingsartefakter

Denne mappe indeholder de artefakter, vi har lavet og brugt til at udvikle Folkemødet Videoer: en hjemmeside, hvor taler og foredrag fra Folkemødet på Bornholm lægges op som videoer, og hvor brugerne køber adgang til enkeltvideoer eller et årspas.

**Team:** Lucas, Mads, Jan og Damola
**Roller:** Product Owner: Mads · Scrum Master: Lucas · DevOps / repo-ansvarlig: Lucas
**Kunde:** Henrik Jørgensen
**Metode:** Scrum med sprints á 1 uge (Iteration 1: 23/11–29/11, Iteration 2: 30/11–06/12, Iteration 3: 07/12–13/12)
**Værktøjer:** GitHub (kode og pull requests), GitHub Projects (backlog, sprints, burnup), draw.io (diagrammer), Figma (wireframes)

---

## Sådan læser du mappen

Artefakterne følger samme tråd fra krav til kode:

```
Kundemøder → Use-cases → User stories → Domænemodel → ER-diagram / Klassediagram / State machine → Kode
```

Et eksempel på tråden er **"Køb video"**: use-casen *Køb adgang* → user story #9 *Købe en enkelt video* → state machine for `Purchase` → tabellen `PURCHASE` i ER-diagrammet → klassen `Purchase` i klassediagrammet.

---

## Team og beslutninger

| Artefakt | Fil | Brugt til |
|---|---|---|
| Teamkontrakt | [`teamkontrakt.md`](teamkontrakt.md) | Forventningsafstemning: roller, mødetider, kommunikation, estimering, kvalitet og konflikter |
| Beslutningslog | [`beslutningslog.md`](beslutningslog.md) | Vigtige valg med alternativer og begrundelse, fx ét repo med Thymeleaf, GitHub Projects og burnup |

---

## Analyse og design

| Artefakt | Fil | Lavet | Brugt til |
|---|---|---|---|
| Use-case-diagram | [`use-case-v1.png`](use-case-v1.png) ([`.drawio`](use-case-v1.drawio)) | Sprint 3 | Afgrænse systemet: aktører (Gæst, Kunde, Taler, Admin), use-cases og eksterne systemer (betaling, video, mail) |
| Use-case-beskrivelser | [`use-cases.md`](use-cases.md) | Sprint 3 | Oversigt over alle 26 use-cases koblet til user stories + fuldt beskrevne hoved- og alternative forløb for de vigtigste |
| Domænemodel | [`domaenemodel-v1.png`](domaenemodel-v1.png) ([`.drawio`](domaenemodel-v1.drawio)) | Sprint 3 | Fælles sprog om begreberne (Folkemøde, Video, Taler, Konto, Køb, Kommentar …) og deres multipliciteter |
| ER-diagram (3NF) | v1 i FigJam, [`er-diagram-v2.png`](er-diagram-v2.png) ([`.drawio`](er-diagram-v2.drawio)), [`er-diagram-v3.png`](er-diagram-v3.png) ([`.drawio`](er-diagram-v3.drawio)) – nyeste | Sprint 1 → v2 i sprint 2 → v3 i sprint 3 | Grundlag for databasen og entity-klasserne |
| Klassediagram | [`klassediagram-v1.png`](klassediagram-v1.png) (hele systemet), [`klassediagram-v2.png`](klassediagram-v2.png) (køb og betaling), [`klassediagram-v3.png`](klassediagram-v3.png) (køb, betaling og visning), [`klassediagram-v4.png`](klassediagram-v4.png) (talerkonti, e-mailbekræftelse, notifikationer og kommentarer – nyeste) | Sprint 1 → v2 og v3 i sprint 2 → v4 i sprint 3 | Overblik over klasser, lag og relationer |
| State machine – Purchase | [`state-machine-purchase-v1.png`](state-machine-purchase-v1.png), [`state-machine-purchase-v2.png`](state-machine-purchase-v2.png) | Sprint 1 → v2 i sprint 2 | Tilstandene for et køb og hvornår kunden har adgang |
| State machine – SpeakerClaim | [`state-machine-speaker-claim-v1.png`](state-machine-speaker-claim-v1.png) ([`.drawio`](state-machine-speaker-claim-v1.drawio)) | Sprint 3 | Tilstandene for "Gør krav på profilen": hvornår en konto bliver koblet til en talerprofil |
| Sekvensdiagram – køb og afspilning | [`sekvensdiagram-koeb-v1.png`](sekvensdiagram-koeb-v1.png) ([`.drawio`](sekvensdiagram-koeb-v1.drawio)) | Sprint 3 | Viser hele forløbet fra "Bekræft køb" over testbetaling til afspilning – hvilke klasser kalder hvad, og hvornår status skifter |
| Arkitekturdiagram | [`arkitektur-v1.png`](arkitektur-v1.png) ([`.drawio`](arkitektur-v1.drawio)) | Sprint 3 | Lagene (controller → service → repository), sikkerhed og de udskiftelige tjenester bag interfaces (Strategy, Dependency Inversion, Observer) |
| Accessibility-tjek | [`accessibility.md`](accessibility.md) | Sprint 3 | WCAG 2.1 AA-gennemgang af skabeloner og CSS: hvad der er opfyldt, og hvad der skal rettes |
| Usability-test | [`usability-test.md`](usability-test.md) | Sprint 3 | Testplan med opgaver og spørgsmål til kunden/brugere + skema til resultater og fund |
| Wireframes (MVP) | Figma ([Folkemødet Videoer](https://www.figma.com/design/IVYszglIYj2rOCohsvBOGD)). Eksport til `wireframes/` mangler | Sprint 1 | Afklare flow og skærmbilleder med kunden før kodning |

### Ændringer undervejs
Diagrammerne er opdateret, når strukturen ændrede sig. Ældre versioner ligger med versionsnummer i filnavnet.

| Artefakt | Version | Sprint | Hvad ændrede sig og hvorfor |
|---|---|---|---|
| ER-diagram | v1 → v2 | 2 (issue #30) | `PURCHASE` fik `status` (følger state machine'en) og `payment_reference` (unik, kobler købet til betalingen). `UNIQUE(account_id, video_id)` og `UNIQUE(account_id, event_id)` blev fjernet, så en kunde kan købe igen efter en annulleret eller udløbet betaling. Reglen "kun ét betalt køb" håndhæves nu i `PurchaseService`. Talere ligger i deres egen tabel med en koblingstabel, fordi én video kan have flere talere (3NF). |
| Klassediagram | v1 → v2 | 2 (issue #30) | v2 viser køb og betaling: `Purchase` har `status` og `paymentReference`, og status skiftes kun via overgangsmetoder. Betaling ligger bag `PaymentProvider` med `FakePaymentProvider`, så Stripe senere kan erstatte den uden at ændre `PurchaseServiceImpl`. Resten af systemet er uændret og står i v1. |
| Klassediagram | v2 → v3 | 2 (issue #4, #12, #13, #14) | `PurchaseController` er fjernet: købet starter nu i `CheckoutController`, først når fortrydelsesretten er accepteret (#12), så der kun er én vej ind i et køb. Nye dele: "Mine køb" (`MyPurchasesService`, kun betalte køb, #14), videodetaljer (`VideoController` + `VideoDetails`, åben for gæster, #4) og afspilning (`VideoPlaybackService`, #13). Afspilning genbruger `hasAccessToVideo`, så adgangsreglen kun findes ét sted, og videotjenesten ligger bag `VideoProvider` – samme Strategy-mønster som `PaymentProvider`. |
| ER-diagram | v2 → v3 | 3 | Nye tabeller: `SPEAKER_CLAIM` ("Gør krav på profilen"), `EMAIL_VERIFICATION_TOKEN` og `PASSWORD_RESET_TOKEN` (gemmer kun en SHA-256-hash), `NOTIFICATION`, `VIDEO_COMMENT` (med `parent_id` til svar), `COMMENT_LIKE` og `COMMENT_REPORT` (UNIQUE pr. bruger pr. kommentar). `USERS` fik `email_verified_at` og `speaker_id` (unik, så én konto ↔ én talerprofil), `SPEAKER` fik `photo_url` og `email`, og `VIDEO` fik `hidden`, `published_at` og `view_count`. `PURCHASE` er uændret. |
| Klassediagram | v3 → v4 | 3 | v4 viser de nye funktioner som kolonner (controller → service → implementering → entities): talerkonti og "Mine foredrag" (`SpeakerAccountService`), bekræft e-mail før login (`EmailVerificationService`), notifikationer (`NotificationService` + `NotificationAdvice`) og kommentarer (`CommentService`). Kommentarer genbruger `PurchaseService.hasAccessToVideo`, så adgangsreglen stadig kun findes ét sted. Køb og betaling står fortsat i v3. |
| State machine – SpeakerClaim | ny (v1) | 3 | `PENDING` → `APPROVED`/`REJECTED` via `approve()`/`reject()`. Ligesom `Purchase` findes der ingen `setStatus()`, og en afgjort anmodning kan ikke ændres (`IllegalStateException`). |
| State machine – Purchase | v1 → v2 | 2 (issue #30) | v2 matcher koden: hver pil er én metode på `Purchase` (der findes ingen `setStatus()`), og en ulovlig overgang giver `IllegalStateException`, så købet beholder sin status. |
| Velocity | v1 → v2 | 3 | Sprint 1 rettet fra "16 → ca. 27, ca. 20 færdige" til 16 → 20 og 20 færdige, som burnup-grafen viser. Sprint 3 tilføjet (37 → 48, 48 færdige, øjebliksbillede 11/12). |

---

## Scrum

| Artefakt | Fil | Brugt til |
|---|---|---|
| Definition of Done | [`definition-of-done.md`](definition-of-done.md) | Fælles aftale om, hvornår en user story er færdig |
| Branching-strategi | [`branching-strategi.md`](branching-strategi.md), tegnet i [`branching-v1.png`](branching-v1.png) ([`.drawio`](branching-v1.drawio)) | Hvordan koden går fra feature-branch til `dev`, `staging` og `main` |
| User stories | GitHub Projects ("Folkemøde – Scrum") | Prioriteret backlog med acceptkriterier og storypoints |
| Sprint-dokumentation | [`sprints/sprint-1.md`](sprints/sprint-1.md) (skabelon: [`sprints/_skabelon-sprint.md`](sprints/_skabelon-sprint.md)) | Planning, sprint review og retrospektiv for hvert sprint |
| Burnup | `burndown/sprint-1.png`, `sprint-2.png`, `sprint-3.png` (sprint 3 er et øjebliksbillede, da afleveringen er før sprintslut) | Fremdrift i hvert sprint. GitHub Projects laver kun burnup, som også viser scope-ændringer (se beslutningslog B3) |
| Velocity | [`velocity-v2.png`](velocity-v2.png) ([`.drawio`](velocity-v2.drawio)) – nyeste, v1: [`velocity-v1.png`](velocity-v1.png) | Planlagte og færdige story points pr. sprint (software metrics) |
| Kundemøder | [`kundemoeder/kundemoede-1.md`](kundemoeder/kundemoede-1.md), [`kundemoeder/kundemoede-2.md`](kundemoeder/kundemoede-2.md), [`kundemoeder/kundemoede-3.md`](kundemoeder/kundemoede-3.md) (skabelon: [`kundemoeder/_skabelon-kundemoede.md`](kundemoeder/_skabelon-kundemoede.md)) | Krav, afklaringer og feedback fra kunden |

### Sprintoversigt

| Sprint | Periode | Sprintmål | Planlagt | Færdig | Vigtigste læring |
|---|---|---|---|---|---|
| 1 | 23/11–29/11 | Fundamentet er på plads, og en gæst kan se videoerne pr. år, oprette en konto og logge ind | 16 → 20 point | 20 point | Stories blev taget ind uden for planen, og intet blev færdigt efter 26/11. Fremover tager vi kun stories fra det nuværende sprint og holder daily standup kl. 10 på Discord |
| 2 | 30/11–06/12 | Demo for kunden: katalog, konto, login, køb (testbetaling) og afspilning | 35 → 51 point | 51 point | Scope voksede med 16 point, og arbejdet hobede sig op i review (plateau 4.–5/12, halvdelen lukket sidste døgn). Fremover: mindre PR'er, review med det samme og "pull dev før ny branch" |
| 3 | 07/12–13/12 | Konsolidering: systemet er stabilt, dokumentationen afspejler koden, og alle kan forklare løsningen | 37 → 48 point | 48 point (øjebliksbillede 11/12) | Dokumentation og gennemgang var ikke oprettet som opgaver, så burnup viser ikke arbejdet. Ikke-funktionelt arbejde skal også på boardet. Afleveringen lå før sprintslut |

---

## Kvalitet, risiko og proces

| Artefakt | Fil | Brugt til |
|---|---|---|
| Testpyramide | [`testpyramide-v1.png`](testpyramide-v1.png) ([`.drawio`](testpyramide-v1.drawio)) | Hvilke tests vi har på hvert niveau (unit, web-lag, integration), og hvad de dækker |
| Risikoregister | [`risikoregister.md`](risikoregister.md) | Projekt- og produktrisici med sandsynlighed, konsekvens, tiltag, ejer og status |
| Risikomatrix | [`risikomatrix-v1.png`](risikomatrix-v1.png) ([`.drawio`](risikomatrix-v1.drawio)) | Overblik over, hvilke risici der er højest |
| Double Diamond | [`double-diamond-v1.png`](double-diamond-v1.png) ([`.drawio`](double-diamond-v1.drawio)) | Vores forløb fra kundens idé til levering, set som design thinking |

---

## Arkitektur kort

- Spring Boot + Thymeleaf + MySQL, lagdelt: Controller → Service → Repository
- Spring Security med rollerne USER og ADMIN
- Video-hosting, betaling og mail ligger bag interfaces (`VideoProvider`, `PaymentProvider`, `EmailSender`), så tjenesten kan skiftes uden at ændre resten af systemet (Strategy-mønster / Dependency Inversion)
- Tests kører på en H2-database i hukommelsen og kræver ikke MySQL
- Detaljerede konventioner står i `CLAUDE.md` i roden af repoet
