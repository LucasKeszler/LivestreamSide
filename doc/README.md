# Folkemødet Videoer – systemudviklingsartefakter

Denne mappe indeholder de artefakter, vi har lavet og brugt til at udvikle Folkemødet Videoer: en hjemmeside, hvor taler og foredrag fra Folkemødet på Bornholm lægges op som videoer, og hvor brugerne køber adgang til enkeltvideoer eller et årspas.

**Team:** [Navn 1], [Navn 2], [Navn 3], [Navn 4]
**Roller:** Product Owner: [Navn] · Scrum Master: [Navn] · DevOps / repo-ansvarlig: [Navn]
**Kunde:** [Navn / rolle]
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

## Analyse og design

| Artefakt | Fil | Lavet | Brugt til |
|---|---|---|---|
| Use-case-diagram | `use-case.png` (`.drawio`) | Sprint [x] | Afgrænse systemet og finde aktører og funktioner sammen med kunden |
| Use-case-beskrivelser | `use-cases.md` | Sprint [x] | Beskrive hovedforløb og alternative forløb for de vigtigste use-cases |
| Domænemodel | `domaenemodel.png` (`.drawio`) | Sprint [x] | Fælles sprog om begreberne (Event, Video, Taler, Køb, Konto) |
| ER-diagram (3NF) | v1 i FigJam, `er-diagram-v2.png` (`.drawio`) | Sprint 1 → v2 i sprint 2 | Grundlag for databasen og entity-klasserne |
| Klassediagram | `klassediagram-v1.png`, `klassediagram-v2.png` (køb og betaling) | Sprint 1 → v2 i sprint 2 | Overblik over klasser, lag og relationer |
| State machine – Purchase | `state-machine-purchase-v1.png`, `-v2.png` | Sprint 1 → v2 i sprint 2 | Tilstandene for et køb og hvornår kunden har adgang |
| Wireframes (MVP) | `wireframes/` | Sprint [x] | Afklare flow og skærmbilleder med kunden før kodning |

### Ændringer undervejs
Diagrammerne er opdateret, når strukturen ændrede sig. Ældre versioner ligger med versionsnummer i filnavnet.

| Artefakt | Version | Sprint | Hvad ændrede sig og hvorfor |
|---|---|---|---|
| [fx ER-diagram] | v1 → v2 | [x] | [fx Talere flyttet til egen SPEAKER-tabel med koblingstabel, da én video kan have flere talere (3NF)] |
| | | | |

---

## Scrum

| Artefakt | Fil | Brugt til |
|---|---|---|
| Definition of Done | `definition-of-done.md` | Fælles aftale om, hvornår en user story er færdig |
| User stories | GitHub Projects + `backlog/` | Prioriteret backlog med acceptkriterier og storypoints |
| Sprint-dokumentation | `sprints/sprint-<nr>.md` | Planning, sprint review og retrospektiv for hvert sprint |
| Burnup | `burndown/sprint-<nr>.png` | Fremdrift i hvert sprint |
| Kundemøder | `kundemoeder/kundemoede-<nr>.md` | Krav, afklaringer og feedback fra kunden |

### Sprintoversigt

| Sprint | Periode | Sprintmål | Planlagt | Færdig | Vigtigste læring |
|---|---|---|---|---|---|
| 1 | 23/11–29/11 | Fundament, konto, login og katalog | 16 → 27 | ca. 20 | [fx Stories blev taget ind uden for planen; intet blev færdigt efter 26/11] |
| 2 | 30/11–06/12 | [Demo til kunden: katalog, konto, køb og afspilning] | [x] | [x] | |
| 3 | 07/12–13/12 | [Finpudsning ud fra kundens feedback] | [x] | [x] | |

---

## Arkitektur kort

- Spring Boot + Thymeleaf + MySQL, lagdelt: Controller → Service → Repository
- Spring Security med rollerne USER og ADMIN
- Video-hosting og betaling ligger bag interfaces (`VideoProvider`, `PaymentProvider`), så tjenesten kan skiftes uden at ændre resten af systemet (Strategy-mønster / Dependency Inversion)
- Detaljerede konventioner står i `CLAUDE.md` i roden af repoet
