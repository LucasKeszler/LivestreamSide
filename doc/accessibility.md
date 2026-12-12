# Accessibility-tjek – Folkemødet Videoer

**Hvad:** gennemgang af alle Thymeleaf-skabeloner (48 filer), `style.css` og JavaScript mod WCAG 2.1 niveau AA.
**Hvornår:** 11/12, på `dev` efter sprint 2.
**Metode:** gennemgang af koden plus beregnede kontrastforhold. Testen er ikke lavet med skærmlæser. Den bør suppleres med et Lighthouse- eller WAVE-tjek i browseren (se nederst).

Status: ✅ opfyldt · ⚠️ delvist · ❌ ikke opfyldt

## Resultat

| # | WCAG-krav | Hvad vi tjekkede | Status | Fund og handling |
|---|---|---|---|---|
| A1 | 3.1.1 Sprog på siden | `<html lang="da">` | ✅ | Alle sider har `lang="da"`, så skærmlæsere udtaler dansk korrekt. |
| A2 | 1.1.1 Tekstalternativer | `alt` på billeder, ikoner skjult | ✅ | Alle `<img>` har `alt`. Dekorative SVG-ikoner har `aria-hidden="true"`. Ikonknapper (søg, profilmenu) har `aria-label`, og profilmenuen læser også antal nye beskeder op. |
| A3 | 1.3.1 / 3.3.2 Labels på formularfelter | Hvert input har `<label for>` eller `aria-label` | ✅ | Alle synlige felter i formularerne har en label (login, opret konto, checkout, admin osv.). |
| A4 | 2.4.6 / 1.3.1 Overskrifter | Én `<h1>` pr. side | ✅ | Alle sider har præcis én `<h1>`. Undtagelse: testafspilleren (`test-stream*.html`), der fjernes, når en rigtig videotjeneste kobles på. |
| A5 | 2.4.7 Synligt fokus | `:focus-visible`-styling | ✅ | Links, knapper og menuer har tydelig fokusramme. Søgefeltet bruger en mørk kant i stedet for standardrammen. |
| A6 | 2.1.1 Tastatur | Kan alt bruges uden mus? | ✅ | Søgeforslag kan styres med pil-taster og Escape. Profilmenu og talerkort åbner også ved tastaturfokus og lukker med Escape. |
| A7 | 4.1.2 Navn, rolle, værdi | ARIA på dynamiske elementer | ✅ | Søgefeltet er en `combobox` med `aria-expanded` og `aria-controls`. Menuen har `aria-label="Hovedmenu"` og søgningen `role="search"`. |
| A8 | 2.3.3 / bevægelse | `prefers-reduced-motion` | ✅ | Animationer slås fra, når brugeren har bedt om mindre bevægelse. |
| A9 | 1.4.10 Reflow (mobil) | `<meta name="viewport">` og smal skærm | ✅ | Alle sider (undtagen testafspilleren) har viewport, og CSS'en har mobiltilpasning. |
| A10 | 1.4.3 Kontrast (tekst) | Beregnet kontrast for farverne i `style.css` | ✅ (rettet 12/12) | Brødtekst 17,4:1, links 5,5:1, fejl- og succesbeskeder 6–6,6:1, grå hjælpetekst 5,7:1 ✅. **Men `--color-text-faint` (#808080) giver kun 3,95:1 på hvid** (krav: 4,5:1). Den bruges i footeren, profilmenuens label, `.side-box-footer` og placeholder-tekst. **Rettet 12/12:** skiftet til `#6b6b6b` (5,3:1). |
| A11 | 1.4.11 Kontrast (ikoner) | Ikoner og grafik | ⚠️ | Det blå "verificeret"-flueben (#1D9BF0) giver 3,0:1, lige på grænsen. Låse-ikonet (#8c8c8c) giver 3,4:1. OK, men bør gøres mørkere. |
| A12 | 4.1.3 Statusbeskeder | Bliver beskeder læst op? | ✅ (rettet 12/12) | Beskeder som "Købet er gennemført", "Du har allerede adgang" og fejl ved formularer har ingen `role="alert"`/`aria-live`. En skærmlæser opdager dem ikke. **Rettet 12/12:** succesbeskeder (`.success`) har `role="status"`, og fejl (`.error`, `.error-box`) har `role="alert"`. |
| A13 | 3.3.1 Fejlidentifikation | Er fejl koblet til feltet? | ⚠️ | Fejl vises med tekst ved feltet (`th:errors`), men feltet får ikke `aria-invalid="true"` og `aria-describedby`. Seende brugere ser fejlen, en skærmlæser kobler den ikke til feltet. |
| A14 | 2.4.1 Spring over gentaget indhold | "Spring til indhold"-link | ✅ (rettet 12/12) | Manglede. Header med logo, søgning og menu skal tabbes igennem på hver side. **Rettet 12/12:** "Spring til indhold"-link øverst i headeren (vises ved tastaturfokus) til `<main id="indhold">` på alle sider. |
| A15 | 1.4.4 Tekststørrelse | Små skriftstørrelser | ⚠️ | Mange elementer bruger 12–13 px (metadata, footer). Det er tilladt, men svært at læse. Kombineret med A10 er footeren svær at læse. |
| A16 | 1.2.2 Undertekster | Video med tale | ❌ (indhold) | Foredragene er tale, så de skal have undertekster. Testafspilleren har ingen video. **Handling:** vælg en videotjeneste, der kan lave undertekster (Mux kan fx lave dem automatisk), og husk det i kravene til kunden. |

## Opsummering
- **Godt:** struktur, labels, tastaturbetjening og fokus er på plads. Det skyldes, at vi brugte almindelige HTML-formularer og semantiske elementer (Thymeleaf), og at vi gennemgik det ved code review.
- **Rettet 12/12:** A10 (én farvevariabel), A12 (`role` på beskeder), A14 (spring-til-indhold-link).
- **Kan forbedres:** A11 (ikonkontrast), A13 (`aria-invalid` og `aria-describedby` på felter med fejl), A15 (små skriftstørrelser).
- **Skal med i kravene til produktionen:** A16 (undertekster).

## Næste skridt (for at bekræfte i browseren)
1. Åbn siderne i Chrome → DevTools → **Lighthouse** → kategori *Accessibility* → gem rapporten som `doc/ux/lighthouse-<side>.png`.
2. Prøv én gennemgang kun med tastaturet: forside → video → køb → betal → afspil.
3. Tilføj resultaterne her og ret status i tabellen.
