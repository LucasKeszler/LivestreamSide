# Risikoregister – Folkemødet Videoer

Sandsynlighed (S) og konsekvens (K) er vurderet fra 1 (lav) til 5 (høj). Risiko = S × K: **Høj** ≥ 15, **Middel** 8–14, **Lav** < 8.
Placeringen i matricen ses i [`risikomatrix-v1.png`](risikomatrix-v1.png). Registret er sorteret efter risiko.

| ID | Risiko | Type | S | K | Risiko | Tiltag | Ejer | Status |
|---|---|---|---|---|---|---|---|---|
| R11 | Dokumentation halter efter koden (eksamen bedømmer artefakterne) | Projekt | 4 | 4 | **16 – Høj** | DoD kræver opdaterede diagrammer; versionering v1/v2/v3; artefakter samlet i doc/ | Hele teamet | Indtruffet, indhentet i sprint 3 |
| R6 | Lovkrav: fortrydelsesret, GDPR, CVR og handelsbetingelser | Produkt | 3 | 5 | **15 – Høj** | Checkbox for fortrydelsesret før betaling (#12), privatlivs- og betingelsessider, firmaoplysninger i footer | Mads (PO) | Håndteret i MVP, skal gennemgås før lancering |
| R1 | Ny teknologi (Spring Boot 4, Spring Security, Spring-tests) | Projekt | 4 | 3 | **12 – Middel** | CLAUDE.md med faste valg og eksempler, par-programmering, review af alle PR'er | Hele teamet | Indtruffet delvist: tests blev skrevet efter koden |
| R2 | Merge-konflikter, når flere arbejder i de samme klasser (fx Purchase) | Projekt | 4 | 3 | **12 – Middel** | Branching-strategi, PR med review, "pull dev før ny branch", små PR'er | Lucas (DevOps) | Indtruffet i sprint 2 (#28/#29), håndteret |
| R3 | Uklare krav, og kunden har begrænset tid | Projekt | 3 | 4 | **12 – Middel** | Kundemøder med referat, wireframes, demo af hvert sprint | Mads (PO) | Under kontrol |
| R7 | Betalt indhold deles med andre | Produkt | 3 | 4 | **12 – Middel** | Adgang tjekkes i backenden; signerede afspilningslinks, der udløber | Hele teamet | Håndteret |
| R9 | Scope creep: flere features end sprintet kan bære | Projekt | 4 | 3 | **12 – Middel** | Prioriteret backlog, sprintmål, nye stories kun efter aftale | Mads (PO) | Indtruffet i sprint 2 (+16 point) |
| R12 | Teamet forstår ikke kode, som AI-værktøjer har hjulpet med | Projekt | 3 | 4 | **12 – Middel** | Fælles CLAUDE.md, forklaring frem for copy-paste, kodegennemgang i sprint 3 | Hele teamet | Under kontrol |
| R8 | Sikkerhedshul: adgang til andres køb eller konti | Produkt | 2 | 5 | **10 – Middel** | Ejer-tjek, BCrypt, engangslinks gemt som hash, CSRF, samme svar ved ukendt e-mail, tests | Hele teamet | Under kontrol |
| R13 | Afleveringsfrist ligger før sprintslut | Projekt | 5 | 2 | **10 – Middel** | Løbende dokumentation, øjebliksbillede af burnup ved aflevering | Lucas (SM) | Indtruffet i sprint 3 |
| R4 | Betalingsudbyder er ikke valgt | Produkt | 3 | 3 | **9 – Middel** | PaymentProvider-interface + testbetaling; Stripe kan sættes ind senere | Hele teamet | Håndteret i designet |
| R5 | Videotjeneste og driftsomkostninger er ikke valgt | Produkt | 3 | 3 | **9 – Middel** | VideoProvider-interface + testafspiller; prisoverslag til kunden | Hele teamet | Håndteret i designet |
| R10 | Fravær eller ujævn arbejdsfordeling i teamet | Projekt | 3 | 3 | **9 – Middel** | Daily standup kl. 10, synligt board, hjælp hinanden før ny story | Lucas (SM) | Under kontrol |
| R14 | Databaseændringer ødelægger lokale databaser (ddl-auto=update) | Projekt | 3 | 2 | **6 – Lav** | Demodata i data.sql, besked i PR om at nulstille databasen, H2 i tests | Lucas (DevOps) | Under kontrol |

**Projekt** = risici for at nå at levere. **Produkt** = risici for systemet, når det bruges.
