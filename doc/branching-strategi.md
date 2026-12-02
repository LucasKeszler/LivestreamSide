# Branching-strategi

Indført i sprint 2 (01/12) efter forslag fra vores underviser.

## Formål

Koden bevæger sig gennem flere trin, før den når den version, der afleveres og vises for kunden. Fejl skal opdages i `dev` eller `staging` – ikke i `main`.

```
feature/12-...  ─┐
feature/13-...  ─┼─▶  dev  ──▶  staging  ──▶  main
fix/21-...      ─┘
```

## Branches

| Branch | Formål | Laves fra | Merges ind i |
|---|---|---|---|
| `feature/<issue-nr>-kort-navn` | Én user story | `dev` | `dev` |
| `fix/<issue-nr>-kort-navn` | Én fejlrettelse | `dev` | `dev` |
| `dev` | Alle færdige features samles og testes sammen. **Default branch på GitHub.** | – | `staging` |
| `staging` | Stabil version, der testes som helhed og vises for kunden ved demo | – | `main` |
| `main` | Den officielle, altid virkende version. Det er den, der afleveres og deployes. | – | – |

`dev` er default branch, så nye pull requests automatisk peger på `dev`, og så `Closes #<issue-nr>` lukker issuet, når pull requestet merges ind i `dev`.

## Regler (GitHub rulesets)

| Branch | Krav | Hvem må merge |
|---|---|---|
| `dev` | Pull request med 1 godkendelse fra en anden end forfatteren. Ingen force push, kan ikke slettes. | Alle i teamet efter godkendelse |
| `staging` | Pull request fra `dev`. Ingen force push, kan ikke slettes. | DevOps-ansvarlig (repo-admin) |
| `main` | Pull request fra `staging`. Ingen force push, kan ikke slettes. | DevOps-ansvarlig (repo-admin) |

**Hvorfor sådan?** I hverdagen skal ingen vente på én bestemt person – alle kan reviewe hinanden ind i `dev`. Den DevOps-ansvarlige gennemgår den samlede ændring, når `dev` flyttes til `staging`, og styrer, hvornår en version bliver officiel. Det balancerer kvalitetssikring mod risikoen for flaskehalse, som vi oplevede i sprint 1.

## Arbejdsgang

**Ny user story**
1. Hent nyeste `dev` (**Git → Pull** på `dev`).
2. Opret branch fra `dev`: `feature/<issue-nr>-kort-navn`.
3. Commit og push. Commit-beskeder på dansk i bydeform.
4. Opret pull request til `dev` med `Closes #<issue-nr>` i beskrivelsen.
5. En anden i teamet reviewer og godkender. Derefter merges den.

**Før demo for kunden**
1. Pull request `dev` → `staging`.
2. Start appen fra `staging` og test hele flowet (katalog, konto, login, køb, afspilning).
3. Fejl rettes på en `fix/...`-branch fra `dev` og flyttes op igen.

**Ved sprintslut**
1. Når `staging` er testet og godkendt: pull request `staging` → `main`.
2. `main` deployes (VM'en henter `main` eksplicit, uanset hvad default branch er).

## Deployment

- VM'en kører altid `main`: `git clone -b main ...` og derefter `git checkout main && git pull origin main`.
- Er der plads, kan `staging` køre som en separat udgave (fx på en anden port), så kunden kan se demoen, mens `main` er den afleverede version.
