# CLAUDE.md – Fælles retningslinjer for LivestreamSide (Folkemødet Videoer)

Denne fil beskriver projektets faste valg. Alle i gruppen (og deres AI-assistenter) skal følge dem, så koden forbliver ensartet.

**Til AI-assistenter:** Følg valgene i denne fil. Foreslå ikke andre værktøjer, frameworks eller strukturer, medmindre brugeren selv beder om det. Svar på dansk. Skriv kode, klassenavne og kommentarer på engelsk, men al tekst, som brugeren ser på siden (overskrifter, knapper, fejlbeskeder), på dansk. Læs eksisterende klasser i samme lag, før du laver nye, og følg deres mønster.

---

## Projektet

En hjemmeside, hvor taler og foredrag fra Folkemødet på Bornholm lægges op som videoer, og hvor brugerne betaler for adgang. **Sidens navn er "DemokratipiloterneTV"** (logo i headeren og sidetitler, fx "Talere – DemokratipiloterneTV").

- **Event** = ét Folkemøde (ét år). Det er en "mappe" med alle videoer fra det år.
- **Enkeltkøb** = adgang til én video.
- **Årspas** = adgang til alle videoer i ét event, også videoer der lægges op senere. Det gælder kun det event, det er købt til.
- Ingen rabat på årspas, selvom man har købt enkeltvideoer fra samme år.
- Har brugeren allerede adgang, skjules købsknappen, og backenden afviser købet.

Skoleprojekt med 4 personer, udviklet med Scrum. Backlog, sprints og burnup ligger i GitHub Projects ("Folkemøde – Scrum").

## Roller

| Rolle | Kan |
|---|---|
| Gæst | Se kataloget og søge, men ikke afspille videoer |
| USER | Oprette konto, logge ind, købe enkeltvideoer og årspas, se købte videoer |
| ADMIN | Oprette events og videoer, sætte priser, se salg. Ser alle videoer gratis |

## Teknologier (fastlagt)

| Del | Valg |
|---|---|
| Backend | Java 25 + Spring Boot 4 (Maven) |
| Visning | Thymeleaf (server-side), ingen separat frontend |
| Sikkerhed | Spring Security, BCrypt, `thymeleaf-extras-springsecurity6` |
| Database | MySQL (H2 i tests) |
| Video-hosting | `VideoProvider`-interface. Nu: `FakeVideoProvider` + testafspiller (`/test-stream`). Senere: Bunny Stream eller Mux som ny implementering |
| E-mail | `EmailSender`-interface. Nu: `FakeEmailSender` + testindbakke (`/test-mailbox`). Senere: rigtig mailtjeneste (fx SMTP) som ny implementering |
| Betaling | `PaymentProvider`-interface. Nu: `FakePaymentProvider` + testbetalingsside. Senere: Stripe som ny implementering |
| IDE | IntelliJ IDEA |
| Diagrammer | draw.io (`.drawio` + eksporteret `.png` i `doc/`) |
| Wireframes | Figma |

## Mappestruktur

```
LivestreamSide/
├── CLAUDE.md
├── README.md
├── doc/                         ← al dokumentation og alle diagrammer
└── LivestreamBackend/
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── java/com/example/livestreambackend/
        │   │   ├── config/        ← SecurityConfig, PasswordConfig, MethodSecurityConfig
        │   │   ├── controller/    ← @Controller-klasser (returnerer Thymeleaf-skabeloner)
        │   │   ├── dto/           ← formularer (*Form) og visningsobjekter til siderne
        │   │   ├── exception/     ← egne exceptions (RuntimeException)
        │   │   ├── mail/          ← EmailSender + FakeEmailSender (testindbakke), ReceiptMailListener
        │   │   ├── model/         ← @Entity-klasser og enums
        │   │   ├── payment/       ← PaymentProvider + FakePaymentProvider (Stripe senere)
        │   │   ├── repository/    ← JpaRepository-interfaces
        │   │   ├── security/      ← AccountUserDetailsService
        │   │   ├── service/       ← interface + *Impl pr. service
        │   │   └── streaming/     ← VideoProvider, FakeVideoProvider, PlaybackUrlSigner
        │   └── resources/
        │       ├── application.properties
        │       ├── data.sql                 ← demodata (events, videoer, talere, admin + testkunde)
        │       ├── templates/
        │       │   ├── fragments/           ← header, footer, auth
        │       │   ├── admin/               ← admin-sider
        │       │   └── *.html
        │       └── static/css/style.css
        └── test/
            ├── java/...                     ← samme pakker som main
            └── resources/application.properties   ← H2
```

## Datamodel

| Entity | Tabel | Vigtigt |
|---|---|---|
| `Account` | `users` | `email` unik og normaliseret med `Account.normalizeEmail()`. Rollen sættes altid i servicen, aldrig fra en formular. `emailVerifiedAt` (null = ikke bekræftet, `markEmailVerified`) og `speaker` (`@OneToOne`, kolonne `speaker_id`, unik): den talerprofil, kontoen er koblet til (`linkToSpeaker` kræver bekræftet e-mail, `unlinkSpeaker`). |
| `Event` | `event` | `year` (kolonne `event_year`) og `title` er unikke. `yearPassPrice` er prisen på årspasset. |
| `Speaker` | `speaker` | `name` er påkrævet og unik. **Ingen alder eller fødselsdato** (besluttet af PO: alderen vises ingen steder og udfyldes ikke). `photoUrl` (valgfri); uden billede vises en standardfigur. Rettes via `editDetails(...)`. `email` (valgfri, unik, normaliseret, `changeEmail`) vises aldrig offentligt; den bruges til automatisk kobling til en konto. |
| `Video` | `video` | `@ManyToOne` til `Event`, `@ManyToMany` til `Speaker` via `video_speaker`. `videoReference` er ID'et hos videotjenesten og må være null, indtil filen er uploadet (`isAvailable()`). `hidden` (#18) skjuler videoen fra katalog, søgning og køb via `hide()`/`show()`. Rettelser sker via `editDetails(...)` og `replaceSpeakers(...)`. |
| `Purchase` | `purchase` | Enten `video` eller `event` er sat, afhængigt af `type`. Prisen kopieres til `amount` ved køb. Har `status` (`PurchaseStatus`) og `paymentReference` (unik). Oprettes kun via `Purchase.ofVideo(...)` og `Purchase.ofYearPass(...)` og starter altid som `PENDING`. |
| `SpeakerClaim` | `speaker_claim` | "Gør krav på profilen": `account`, `speaker`, valgfri `message` (500), `status` (`PENDING` → `APPROVED`/`REJECTED` via `approve`/`reject`, ellers `IllegalStateException`). |
| `Notification` | `notification` | Besked til én bruger under "Notifikationer": `title`, `message`, valgfrit `link`, `createdAt`, `readAt` (null = ulæst, `markAsRead`). |
| `Comment` | `video_comment` | Kommentar under en video: `video`, `account`, `text` (1–1000 tegn, trimmes i constructoren, ellers `IllegalArgumentException`), `createdAt`, `parent` (null = hovedkommentar). Svar laves med `Comment.reply(...)` og er kun ét niveau dybe: et svar på et svar lægges under hovedkommentaren. `isWrittenBy(account)`. |
| `CommentLike` | `comment_like` | "Synes godt om" på en kommentar. Unik pr. (comment, account). |
| `CommentReport` | `comment_report` | "Rapportér kommentar": `reason` (`ReportReason` med danske `label`s), unik pr. (comment, account). Fjernes, når admin afviser eller sletter. |
| `EmailVerificationToken` | `email_verification_token` | Som `PasswordResetToken`: kun SHA-256-hash, udløber (`email-verification.validity-hours`, standard 24), kan bruges én gang. |

**Penge:** altid `BigDecimal` med `precision = 10, scale = 2`. Priser er inkl. moms.

### Purchase – state machine (besluttet i sprint 2)
Koden følger `doc/state-machine-purchase-v2.png`. Et køb er ikke længere "købt med det samme". Det går gennem disse tilstande:

```
            markAsPaid()            refund()
PENDING ───────────────▶ PAID ───────────────▶ REFUNDED
   │
   ├── cancel()  ─────▶ CANCELLED
   └── expire()  ─────▶ EXPIRED
```

| Metode på `Purchase` | Fra → til | Ekstra regel |
|---|---|---|
| `attachPaymentReference(ref)` | kun i `PENDING` | Sættes lige efter `startPayment` |
| `markAsPaid()` | `PENDING` → `PAID` | Kræver at `paymentReference` er sat |
| `cancel()` | `PENDING` → `CANCELLED` | Kunden fortryder på betalingssiden |
| `expire()` | `PENDING` → `EXPIRED` | Til et senere oprydningsjob (ikke bygget) |
| `refund()` | `PAID` → `REFUNDED` | Kun admin/Stripe – ikke kunden selv (ikke i MVP) |

- Alle metoder kalder `requireStatus(...)`. En ulovlig overgang kaster `IllegalStateException`, og status er uændret ("alt eller intet").
- **Kun `PAID` giver adgang** – undtagen for `ADMIN`, som ser alle videoer gratis. `hasAccessToVideo` giver adgang, hvis kontoen er `ADMIN`, **eller** har et køb af videoen med status `PAID`, **eller** et årspas til videoens event med status `PAID`, **eller** kontoen er koblet til en taler i videoen (talere ser deres egne foredrag gratis og kan ikke købe dem). En admin kan derfor ikke købe video eller årspas (`AlreadyPurchasedException`).
- **"Mine køb"** viser `PAID` og `REFUNDED`. `PENDING`, `CANCELLED` og `EXPIRED` er ikke rigtige køb og vises ikke.
- Der er **ingen** unique constraint på (account, video) / (account, event) længere, fordi en kunde godt kan have fx et `CANCELLED` og senere et `PAID` køb af samme video. Reglen "kun ét betalt køb" håndhæves i servicen.

### Købsflowet – hele vejen igennem
Betaling er skjult bag `PaymentProvider` (Strategy-mønster / Dependency Inversion). Servicen kender kun interfacet, så `FakePaymentProvider` kan skiftes ud med en `StripePaymentProvider` uden at røre servicen.

```
Kunde (video.html)            CheckoutController            PurchaseService              PaymentProvider
  │ klik "Køb video" (link)          │                            │                             │
  │ GET /checkout/video/{id} ───────▶│ ordreoversigt + checkbox (fortrydelsesret, #12)          │
  │ POST /checkout/video/{id} ──────▶│ checkbox ikke sat? → vis siden igen med fejl (intet købes)
  │   (acceptWithdrawalWaiver=true)  │ buyVideo(email, id) ──────▶│                             │
  │                                  │                            │ 1. har PAID adgang? → AlreadyPurchasedException
  │                                  │                            │ 2. findes PENDING? → returnér den (fortsæt)
  │                                  │                            │ 3. save(Purchase.ofVideo) (PENDING)
  │                                  │                            │ 4. startPayment(purchase) ─▶│ "fakePayment_<uuid>"
  │                                  │                            │ 5. attachPaymentReference(ref)
  │◀── redirect:/test-payment/{ref} ◀┤◀─────── purchase ──────────│
  │
  │ GET /test-payment/{ref}  ──▶ TestPaymentController ─▶ getPendingPurchase(email, ref)  (ejer-tjek)
  │◀── test-payment.html (ordreoversigt + "Betal (test)" / "Annullér")
  │
  │ POST /test-payment/{ref}/pay     ─▶ (ejer-tjek) confirmPurchase(ref) ─▶ markAsPaid()  ─▶ video: redirect:/videos/{id}/watch?paid
  │                                                                                   årspas: redirect:/my-purchases?paid
  │ POST /test-payment/{ref}/cancel  ─▶ (ejer-tjek) cancelPurchase(ref)  ─▶ cancel()      ─▶ redirect:/?cancelled
  │
  │   confirmPurchase udsender PurchasePaidEvent ─▶ ReceiptMailListener + PurchaseNotificationListener (efter commit)
  │     ─▶ ReceiptService.sendReceipt ─▶ EmailSender: kvittering med beløb inkl. moms og CVR (#15)
  │   GET /test-mailbox ─▶ TestMailboxController: viser mails til den indloggede bruger
  │
  │ GET /my-purchases  ──▶ MyPurchasesController ─▶ MyPurchasesService (kun PAID-køb)
```

**Routes**

| Metode | URL | Controller → service | Resultat |
|---|---|---|---|
| GET | `/checkout/video/{videoId}` | `CheckoutController` → `CheckoutService.getVideoSummary` | View `checkout/confirm` (ordreoversigt + checkbox) |
| POST | `/checkout/video/{videoId}` | `CheckoutController` → `buyVideo(email, videoId)` | `redirect:/test-payment/{ref}`; uden checkbox eller ved allerede købt: siden igen med besked |
| GET/POST | `/checkout/year-pass/{eventId}` | Samme som ovenfor med `buyYearPass` | Samme som ovenfor |
| GET | `/test-payment/{ref}` | `TestPaymentController` → `getPendingPurchase(email, ref)` | View `test-payment` med model-attribut `purchase` |
| POST | `/test-payment/{ref}/pay` | `TestPaymentController` → `confirmPurchase(ref)` | Video: `redirect:/videos/{id}/watch?paid` (direkte til afspilleren). Årspas: `redirect:/my-purchases?paid` |
| POST | `/test-payment/{ref}/cancel` | `TestPaymentController` → `cancelPurchase(ref)` | `redirect:/?cancelled` |
| GET | `/my-purchases` | `MyPurchasesController` → `MyPurchasesService.getOverview(email)` | View `my-purchases` (aktive årspas + alle betalte køb) |

- **Der er kun én vej ind i et køb: checkout-siden.** Fortrydelsesretten skal accepteres (tjekkes på serveren med `@AssertTrue` i `CheckoutForm`), før `buyVideo`/`buyYearPass` overhovedet kaldes. Den tidligere `PurchaseController` er fjernet, så der ikke findes en vej uden om checkboksen.
- E-mailen hentes fra den indloggede bruger (`Principal.getName()`), **aldrig** fra en formular eller URL.
- Alle routes kræver login (de står ikke i `permitAll()`).
- **Gæster:** "Log ind for at købe" (detaljesiden og årspasset på forsiden) linker direkte til `/checkout/...`. Spring Security viser login-siden og sender bagefter brugeren tilbage til checkout-siden (`defaultSuccessUrl("/", false)` husker den side, man prøvede at åbne). Testet i `LoginRedirectFlowTest`.
- `video-playback.html` og `my-purchases.html` viser `?paid`-beskeden, `index.html` viser `?cancelled`. Købsknapperne er links til `/checkout/...` (videoen købes fra detaljesiden, årspasset fra forsiden eller detaljesiden).
- Detaljesiden (`video.html`) tilbyder både videoen og årspasset til videoens event (`VideoDetails.eventId`/`yearPassPrice`).
- Forsidens videokort viser **ingen pris** (heller ikke på låste videoer). Prisen ses først på detaljesiden, når man har klikket på videoen. Årspassets pris står stadig ved årets overskrift. På "Mine køb" linker hver række til det købte (video → afspilleren, årspas → året på forsiden, `/?year=2026`). Siden viser tre tal øverst (videoer du kan se, aktive årspas, brugt i alt), årspas som mørke "billetter", **"Dine videoer"** som billeder og købshistorikken som en tabel, der kan foldes ud. "Dine videoer" (`PurchaseOverview.videos`, `LibraryVideo`) er alle videoer, kunden kan se: enkeltkøb **plus alle synlige videoer i hvert betalt årspas** (også dem, der lægges op senere). En video, der både er købt og med i et årspas, vises én gang som "Købt". Kortene ser ud som på forsiden: titel, talere (links til profilen) og beskrivelse, plus "Købt <dato>" eller "Via årspas <år>". Længden står i hjørnet af billedet.
- **Forsidens videokort har ingen knapper** (lidt som YouTube). Kan kunden ikke se videoen, er der en lås midt på billedet, og kortet linker til detaljesiden, hvor man kan købe. Kan kunden se den (køb, årspas eller admin), er der ingen lås, og kortet linker direkte til afspilleren (eller detaljesiden, hvis videoen "kommer snart"). Kun billedet er et link (titlen er almindelig tekst), og billedet zoomer lidt ved hover. **Længden står i nederste højre hjørne af billedet** som på YouTube (`.duration-badge`, fx "45:00" eller "1:30:00" via `VideoDuration.label(...)` / `getDurationLabel()` på `CatalogVideo` og `LibraryVideo`), ikke under videoen. Forsidens kort viser ikke beskrivelsen; den står kun på detaljesiden. **Under titlen står "Talere: Anna Holm, Jonas Berg • 1,2 t. visninger • for 33 uger siden"** som på YouTube (fragmentet `fragments/video-stats :: stats(video)`, bruges på forsiden, talerprofilen og søgesiden; "Taler:" ved én taler). Visninger og tidspunkt vises kun for videoer, der er lagt op. `Video.publishedAt` sættes, første gang filen kobles på (constructor eller `attachVideo`), og `Video.viewCount` tælles op med `registerView()`, når en med adgang åbner afspilleren (`VideoPlaybackService.getPlayback`). Teksterne laves af `TimeAgo.label(...)` (minutter, timer, dage, uger under et år, derefter år) og `ViewCount.label(...)` ("Ingen visninger", "1 visning", "1,2 t.", "3,4 mio."). Demodataene sætter tidspunkt og visninger med `UPDATE` i `data.sql`, så også eksisterende databaser får dem. Når musen er over billedet på en låst video (forsiden og talerprofilen), skifter låsen til en "Køb video"-knap (`.lock-badge-buyable` / `.lock-badge-buy`, kun CSS); klikket åbner detaljesiden med prisen. "(kommer snart)" står til højre for titlen (`.coming-soon`) på kort og søgeresultater, ikke i en linje under. **Søgesiden (`/search`) følger samme regel:** lås på billedet, ingen pris og link til afspilleren for videoer, man kan se (`VideoSearchResult.eventId` bruges til at tjekke årspas). Årspasset vises som "✓ Du har årspas" i stedet for "Køb årspas". Forsiden bruger `PurchaseService.getVideoAccess(email)` (ét opslag for alle videoer, `VideoAccess`), videosiden bruger `hasAccessToVideo`. Begge følger samme regel, og købet afvises stadig i backenden.
- Servicemetoderne er `@Transactional`. Ændringer på en hentet entity (fx `markAsPaid()`) gemmes automatisk ved transaktionens slutning (dirty checking), så der skal ikke kaldes `save` igen.

**Ejer-tjek:** `TestPaymentController` kalder `getPendingPurchase(email, ref)` i alle tre metoder (også før `pay` og `cancel`), så man kun kan se, betale og annullere sine egne køb. Er købet en andens, gives samme `NotFoundException` som hvis referencen ikke findes. `confirmPurchase(ref)` tjekker selv ikke ejeren, fordi Stripes webhook senere skal kalde den uden en indlogget bruger.

**Kendt genvej (MVP):** `test-payment.html` får `Purchase`-entity'en direkte i stedet for en DTO (afviger fra regel 3 nedenfor). Det virker, fordi `@ManyToOne` hentes med det samme. Kan laves om til en DTO senere.

**Efter merge af købsflowet:** `ddl-auto=update` sletter ikke gamle kolonner eller constraints. Drop din lokale `purchase`-tabel én gang (`DROP TABLE purchase;` i MySQL Workbench), så Hibernate laver den forfra.

### Forsiden: ét år ad gangen

| Metode | URL | Controller → service | Resultat |
|---|---|---|---|
| GET | `/` eller `/?year=2025` | `CatalogController` → `VideoCatalogService.getCatalogPage(year)` | View `index` med `catalog` (`CatalogPage`) og `access` (`VideoAccess`) |
| GET | `/?all=true` | `CatalogController` → `VideoCatalogService.getAllVideosPage()` | Samme view med alle år under hinanden, nyeste først |

- **Forsiden, "Mine køb" og talerlisten (`/speakers`) er bredere end de andre sider** (`<main class="main-wide">`, `--page-width-wide: 1800px`), og videokortene er mindst 360px brede, så billederne bliver store og går længere ud i siderne som på YouTube. Header og footer har samme bredde, så de flugter med videoerne. På "Mine køb" er kortene under "Dine videoer" mindre (`.videos-compact`, mindst 220px).
- **Forsiden har ingen synlig overskrift eller introtekst** (kun en skjult `<h1 class="visually-hidden">` til skærmlæsere), så årsknapperne står lige under headeren og videoerne starter højt oppe. `.hero` viser kun beskederne efter køb (`?paid`, `?cancelled`).
- **Årets overskrift er "Folkemødet Allinge 2025"** (`YearVideoGroup.getHeading()`: stedet før året; uden sted bruges eventets titel). Under overskriften står kun antallet af videoer.
- Forsiden viser **kun ét år ad gangen**, fordi der med tiden kommer mange videoer. Uden `year` vises det nyeste år.
- **"Alle videoer"** står til venstre for årsknapperne og viser alle år på én gang (`CatalogPage.all(...)`, `isShowingAll()`), hvert år med sin egen overskrift og sit årspas. Knappen er mørk, når den er valgt, og ingen årsknap er valgt imens. Skabelonen løber `catalog.groups` igennem, så den samme kode viser ét år eller alle. To forespørgsler: alle events og `findAllByHiddenFalse`, som deles op efter år.
- `CatalogPage` indeholder alle år (til årsknapperne) og den valgte `YearVideoGroup`. Den valgte knap er mørk og har `aria-current="page"`.
- **Rækkefølgen:** videoer, man kan se, står først, derefter de låste, og "kommer snart" står altid sidst (`YearVideoGroup.watchableFirst(access)`). Inden for hver del står **nyeste upload først** som på YouTube (`Video.publishedAt`, sorteret i `VideoCatalogServiceImpl.toGroup`; samme tidspunkt sorteres efter titel). Ikke alfabetisk.
- Kun det valgte års videoer hentes (`VideoRepository.findByEventAndHiddenFalse(event)`). Søgningen bruger stadig `findAllByHiddenFalse`.
- Et år uden event giver `NotFoundException` (404). `year=abc` giver 400.
- Årsknapperne er almindelige links (`@{/(year=${year})}`), så siden virker uden JavaScript, og man kan dele et link til et bestemt år.

### Søgning (søgefelt i headeren)

| Metode | URL | Controller → service | Resultat |
|---|---|---|---|
| GET | `/search?suggest&q=klima` | `VideoSearchController.suggestions` → `searchSpeakers(q)` + `search(q, null)` | Kun fragmentet `fragments/search-suggestions :: suggestions` (forslag under søgefeltet) |
| GET | `/search?q=klima&year=2025` | `VideoSearchController.search` → `search(q, year)` | View `search` med alle resultater og årsfilter |

- **Søgefeltet ligger midt i headeren på alle sider** (`fragments/header.html`), et langt, afrundet felt med en søgeknap til højre. Der er ikke længere et "Søg"-link i menuen.
- Mens man skriver, viser `static/js/header-search.js` forslag i en liste under feltet, delt i grupper: **Talere** (op til 5, `VideoSearchService.searchSpeakers`: rundt billede eller standardfigur, navn og antal videoer; klik åbner `/search?q=<navn>`) og **Videoer** (op til 8, lille billede med samme låseregel som forsiden). Der er intet "Se alle"-link – Enter åbner alle resultater. Pil op/ned vælger, Enter åbner det valgte, Escape lukker listen (og beholder teksten).
- Enter uden valgt forslag (eller søgeknappen) åbner `/search?q=...` med alle resultater. Siden har ikke sit eget søgefelt, men et årsfilter, som sendes, når året skiftes. Uden JavaScript virker formularerne stadig.
- Både forslag og resultatside bruger `VideoAccess` til låsen (`VideoSearchResult.eventId` bruges til årspas).
- **Talernavne er links til talerens profil (`/speakers/{id}`)** overalt (forsidens kort, søgeresultater, detaljesiden, "Talere"-kolonnen på "Mine køb" og talerforslagene i søgefeltet) via fragmentet `fragments/speakers :: links(speakers)`. Navnene er blå (`--color-link`) uden streg, så man kan se, at de kan klikkes. Når musen er over, bliver de mørkere blå (`--color-link-hover`), men får ingen streg. Det gælder også admin-tabellerne (Videoer og Talere). Listerne bruger `SpeakerRef` (id + navn) i `CatalogVideo`, `VideoSearchResult` og `PurchaseRow`; `getSpeakerNames()` findes stadig til ren tekst. På søgesiden er hele boksen klikbar, fordi titel-linket strækkes over boksen med CSS (`::after`), så talerlinks ikke ligger inde i et andet link.

### Talerprofil

| Metode | URL | Controller → service | Resultat |
|---|---|---|---|
| GET | `/speakers` eller `/speakers?letter=A` | `SpeakerController` → `VideoSearchService.getSpeakerDirectory(letter)` | View `speakers` med `directory` (`SpeakerDirectory` med `SpeakerListItem`) |
| GET | `/speakers/{id}` | `SpeakerController` → `VideoSearchService.getSpeakerProfile(id)` | View `speaker` med `speaker` (`SpeakerProfile`) og `access` (`VideoAccess`) |

- **Offentlig** (`/speakers` og `/speakers/*` i `permitAll`). Ukendt taler giver `NotFoundException` (404).
- **Hover-kort på talernavne** (inspireret af HLTV): når musen er over et talernavn (`.speaker-link`, `.admin-speaker-link`) i 0,3 sek., viser `static/js/speaker-card.js` et lille hvidt kort under navnet med billede (eller standardfigur), navn, titel og nøgletal (videoer, folkemøder, første gang, senest). Kortet hentes fra `GET /speakers/{id}?card` (`SpeakerController.card` → fragmentet `fragments/speaker-hovercard :: card`) og gemmes i browseren, så det kun hentes én gang pr. side. Det forsvinder, når musen går væk, eller ved Escape, og et klik på kortet åbner profilen. Virker også med tastaturfokus; på touchskærme vises intet kort.
- **"Talere" i headeren** (mellem "Videoer" og "Mine køb") åbner `/speakers`, lavet som et spillerarkiv på en sportsside: øverst et filter med "Alle" og hele alfabetet (A–Z, Æ, Ø, Å, #) som almindelige links (`?letter=A`), hvor bogstaver uden talere er grå. Derunder et gitter af hvide kort på grå baggrund med navn, titel og antal videoer til venstre og billedet (eller en sort silhuet) nederst til højre. Sorteret i dansk rækkefølge. Alle talerprofiler vises, også nye uden videoer endnu ("Ingen videoer endnu").
- Inspireret af en spillerprofil på en sportsside: hvidt kort med billede (eller standardfigur), navn, titel/organisation (`Speaker.getRoleText()`) og nøgletal (videoer, folkemøder, første gang, senest), en række "trofæer" pr. Folkemøde (hopper ned til året), bio og videoerne grupperet pr. år (`SpeakerYear`), nyeste først.
- Kun synlige videoer (`findAllByHiddenFalse`). Videokortene følger samme låseregel som forsiden.

### Se og afspille videoer

```
Gæst/kunde              VideoController            VideoCatalogService
  │ klik på titel i kataloget
  │ GET /videos/{id} ─────▶ videoDetails ─────────▶ getVideoDetails(id) → VideoDetails
  │◀── video.html (titel, event, talere, pris; "Se video" hvis man har adgang, ellers "Køb video")
  │
  │ GET /videos/{id}/watch ─▶ VideoPlaybackController ─▶ VideoPlaybackService.getPlayback(email, id)
  │                                                       1. hasAccessToVideo(email, id)  (PurchaseService – samme regel som alle andre steder)
  │                                                       2. kun ved adgang: VideoProvider.createPlaybackUrl(videoReference)
  │◀── video-playback.html: afspiller (via enkeltkøb / via årspas) ELLER låst afspiller med køb-links
  │
  │ iframe: GET /test-stream/{ref}?expires=…&token=… ─▶ TestStreamController (testafspiller)
  │                                                     tjekker signatur og udløb → 403 hvis ugyldig
```

| Metode | URL | Controller → service | Adgang |
|---|---|---|---|
| GET | `/videos/{videoId}` | `VideoController` → `VideoCatalogService.getVideoDetails` | **Offentlig** (`/videos/*` i `permitAll`) |
| GET | `/videos/{videoId}/watch` | `VideoPlaybackController` → `VideoPlaybackService.getPlayback(email, videoId)` | Login. Afspiller kun ved `PAID` køb/årspas |
| GET | `/test-stream/{reference}` | `TestStreamController` → `PlaybackUrlSigner.isValid` | Login + gyldigt signeret link. Fjernes, når en rigtig videotjeneste kobles på |

- **Videofilen (`videoReference`) sendes aldrig til en side uden adgangstjek.** `VideoDetails` har den bevidst ikke med; `VideoPlayback` har kun et signeret link, når kunden har adgang.
- **Signerede links** (`PlaybackUrlSigner`, HMAC-SHA256) indeholder udløbstid og token, så et link ikke kan genbruges til en anden video eller forlænges. Nøglen læses fra miljøvariablen `VIDEO_SIGNING_KEY`. Standardværdien er kun til lokal udvikling.
- Afspilleren vises i en iframe fra vores eget site. Derfor sætter `SecurityConfig` `X-Frame-Options: SAMEORIGIN` (Spring Securitys standard `DENY` gav en sort afspiller). Andre sites kan stadig ikke vise vores sider i en iframe.
- `/videos/*` (én stjerne) åbner **kun** detaljesiden. Alt under den (fx `/watch`) kræver login. Brug aldrig `/videos/**` i `permitAll`.
- `VideoProvider` er samme Strategy-mønster som `PaymentProvider`: når en videotjeneste vælges, laves fx `BunnyVideoProvider`, og `FakeVideoProvider`, `TestStreamController` og test-stream-skabelonerne fjernes. Intet andet skal ændres.
- I `data.sql` er `video_reference` simple id'er (`demo-video-1` …), fordi testafspilleren bruger referencen i URL'en.

### Kommentarer på videoer (som YouTube)

| Metode | URL | Controller → service | Resultat |
|---|---|---|---|
| GET | `/videos/{id}/watch` | `VideoPlaybackController` → `CommentService.getComments(email, id)` | Afsnittet `#comments` under afspilleren (`CommentSection` med `CommentView` og svar) |
| POST | `/videos/{id}/comments` (`text`, valgfri `parentId`) | `VideoCommentController` → `addComment(email, id, parentId, tekst)` | `redirect:/videos/{id}/watch#comment-{nyt id}`; tom eller for lang tekst: siden igen med fejlen ved den formular, der blev brugt |
| POST | `/videos/{id}/comments/{commentId}/like` | → `toggleLike(email, commentId)` | Synes godt om / fjern igen → `#comment-{id}` |
| POST | `/videos/{id}/comments/{commentId}/report` (`reason`) | → `reportComment(email, commentId, reason)` | `?reported#comment-{id}` ("Tak! Vi har modtaget …"); uden grund `?reportMissingReason` |
| POST | `/videos/{id}/comments/{commentId}/delete` | → `deleteComment(email, commentId)` | `redirect:/videos/{id}/watch#comments` |
| GET | `/admin/comment-reports` | `AdminCommentReportController` → `getReportedComments()` | Fanen "Rapporteringer" (`ReportedComment`, mest rapporterede først) |
| POST | `/admin/comment-reports/{commentId}/delete` / `dismiss` | → `deleteReportedComment` / `dismissReports` | `?deleted` / `?dismissed` |

- **Kun brugere med adgang til videoen** (køb, årspas, egen tale eller admin, samme regel som afspilleren: `hasAccessToVideo`) kan se, skrive, svare, like og rapportere. Uden adgang giver `getComments` `CommentSection.locked(...)`, og de andre metoder kaster `AccessDeniedException` (403). Kræver login (ikke i `permitAll`).
- Hovedkommentarer står nyest først, **svar ældst først** under kommentaren (rykket ind). Antallet ("3 kommentarer") tæller svarene med. Hver kommentar er fragmentet `fragments/comment :: item(comment, section)`. Alle handlinger er almindelige POST-formularer (svar og rapportér er `<details>`), så det virker uden JavaScript. **Enter sender** kommentaren eller svaret, og Shift+Enter giver en ny linje (`static/js/comment-enter.js`; et tomt felt sendes ikke).
- **En verificeret taler skriver under talerens navn** med det blå flueben, og står taleren i videoen, vises mærket "Taler i videoen" (som YouTubes skaber-mærke). Andre skriver under kontoens navn.
- **Likes:** tommelfinger med antal; er den trykket, er den i logofarven (`aria-pressed`). Et nyt tryk fjerner den.
- **Rapportér:** kun på andres kommentarer; vælg en grund (`ReportReason`). Efter rapportering står der "Rapporteret". Én rapportering pr. bruger pr. kommentar.
- **Admin "Rapporteringer":** rød prik på fanen, i profilmenuen og på profilikonet (`reportedCommentCount` fra `NotificationAdvice`, antal rapporterede kommentarer). "Slet kommentar" sletter den med svar, likes og rapporteringer; "Afvis" fjerner kun rapporteringerne.
- **Slet:** forfatteren kan slette sin egen kommentar, admin kan slette alle. En hovedkommentar slettes med sine svar, og likes og rapporteringer slettes først (`deleteWithReplies`).
- **Notifikationer:** forfatteren til den kommentar, der svares på, får "X svarede på din kommentar". Talerne i videoen med en konto får "Ny kommentar på \"<titel>\"". Ingen får besked om sin egen kommentar eller to beskeder om samme kommentar. Linket går til `#comment-{id}`, og teksten forkortes til 120 tegn.

### Talerkonti og "Mine foredrag" (user stories A–C, `doc/user-stories/mine-foredrag.md`)

| Metode | URL | Controller → service | Resultat |
|---|---|---|---|
| POST | `/register` | `RegistrationController` → `AccountService.register` (sender linket) | `redirect:/register/check-email` ("Tjek din indbakke", e-mailen som flash-attribut). **Offentlig** |
| GET | `/verify-email?token=…` | `EmailVerificationController` → `EmailVerificationService.verify` | `email-verified` eller `email-verification-invalid`. **Offentlig** |
| GET / POST | `/verify-email/resend` | `EmailVerificationController` → `resendVerification(email)` | "Få et nyt link"; svarer altid det samme (`?sent`), uanset om kontoen findes. **Offentlig** |
| GET / POST | `/account`, `/account/resend-verification` | `AccountController` → `SpeakerAccountService.getAccountOverview` / `resendVerification` | "Min konto"; nyt link → `redirect:/account?sent` |
| GET | `/my-talks` | `MyTalksController` → `getMyTalks(email)` | "Mine foredrag" (`MyTalks`); uden kobling en forklaring |
| GET / POST | `/speakers/{id}/claim` | `SpeakerClaimController` → `getClaimState` / `requestClaim` | Formular; efter afsendelse `redirect:/speakers/{id}?claimed` |
| GET / POST | `/admin/speaker-claims`, `/{id}/approve`, `/{id}/reject` | `AdminSpeakerClaimController` | Fanen "Anmodninger" (kun admin) |
| POST | `/admin/speakers/{id}/unlink` | `AdminSpeakerController` → `unlinkSpeaker` | `redirect:/admin/speakers/{id}/edit?unlinked` |

- **Bekræft e-mail før login:** ved oprettelse sendes et link (`EmailVerificationService.sendVerification`), og man kommer til "Tjek din indbakke". **Man kan ikke logge ind, før e-mailen er bekræftet**: `AccountUserDetails` er *disabled* indtil da, Spring Security kaster `DisabledException`, og `SecurityConfig.loginFailureHandler` sender til `/login?unverified` med et link til "Få et nyt link". Så kan ingen bruge en andens e-mail. Demo-logins er bekræftede i `data.sql`. **Lokale testkonti oprettet før denne ændring er ikke bekræftede**: brug "Få et nyt link" på login-siden (mailen ligger i testindbakken) eller sæt `email_verified_at` i MySQL.
- **Testindbakken (`/test-mailbox`) er offentlig**, fordi en ny bruger ikke kan logge ind og finde bekræftelsesmailen. En gæst ser kun mails til den e-mail, der er oprettet i samme browser (`TestMailboxController.REGISTERED_EMAIL_SESSION_KEY` i sessionen), aldrig andres. Fjernes sammen med `FakeEmailSender`.
- **Kobling sker aldrig på navn**, kun på to måder: (1) automatisk, når en bekræftet konto har samme e-mail som talerprofilen (`linkIfEmailMatches` ved bekræftelse, `linkIfAccountExists`, når admin giver taleren en e-mail), eller (2) når admin godkender en "Gør krav på profilen"-anmodning (`approveClaim`; taleren får kontoens e-mail, hvis profilen ingen havde). Admin-konti kobles aldrig. Én konto ↔ én profil.
- `ClaimState` styrer boksen "Er det dig?" på talerprofilen (`LOGIN_REQUIRED`, `CAN_CLAIM`, `VERIFY_EMAIL`, `PENDING`, `OWN_PROFILE`; `HIDDEN`/`ALREADY_SPEAKER` viser intet). `requestClaim` tjekker de samme regler igen. Brugeren får en mail ved godkendelse og afvisning.
- Admin ser i talerlisten kolonnen "Konto" (Koblet / Venter på konto / –) og på redigeringssiden den koblede konto med knappen "Fjern kobling".
- `VideoAccess.ownVideoIds` gør, at talerens egne videoer ingen lås har på forsiden, talerprofilen og søgningen.
- **Blåt flueben ("Verificeret taler"):** en talerprofil, der er koblet til en konto, får et blåt ✓ ved navnet på talerprofilen, i talerlisten, på hover-kortet og i talerforslagene i søgefeltet (fragmentet `fragments/verified :: check`, flaget `verified` på `SpeakerProfile`, `SpeakerListItem` og `SpeakerSuggestion`, sat i `VideoSearchServiceImpl` via `AccountRepository.existsBySpeaker` / `findBySpeakerIsNotNull`). "Min konto" viser mærket "Verificeret taler". `Account.isVerifiedSpeaker()` er klar til fx et forum senere. "Fjern kobling" fjerner også fluebenet. Fluebenet er kun så troværdigt som admins godkendelse af anmodningen.

### Notifikationer

| Metode | URL | Controller → service | Resultat |
|---|---|---|---|
| GET | `/notifications` | `NotificationController` → `NotificationService.openNotifications(email)` | View `notifications` (nyeste først, nye fremhævet). Kræver login |

- **Rød prik:** `NotificationAdvice` lægger `unreadNotificationCount` på alle sider (én `count`-forespørgsel pr. side for en indlogget bruger). Tallet står i en rød cirkel i hjørnet af profilikonet og ved "Notifikationer" i menuen; over 9 vises "9+".
- **Admin:** `NotificationAdvice` lægger også `pendingClaimCount` (ventende "Gør krav på profilen"-anmodninger, kun for admin) på siderne. Den vises som rød cirkel ved "Anmodninger" i profilmenuen og på admin-fanerne (`.tab-badge`), og cirklen på profilikonet viser summen af ulæste notifikationer og ventende anmodninger. Den forsvinder først, når anmodningerne er godkendt eller afvist.
- **At åbne siden tæller som at læse dem**, så prikken forsvinder. Rækkerne viser stadig, hvilke der var nye.
- Notifikationer oprettes med `NotificationService.notify(account, title, message, link)`. I dag: talerprofil godkendt, anmodning afvist og automatisk kobling via e-mail (`SpeakerAccountServiceImpl`) samt **betalt køb** ("Tak for dit køb" / "Tak for dit årspas" med link til afspilleren eller året): `PurchaseNotificationListener` lytter på `PurchasePaidEvent` efter commit ligesom `ReceiptMailListener`, og `NotificationService.notifyPurchasePaid` kører i sin egen transaktion (`REQUIRES_NEW`), ellers bliver notifikationen ikke gemt. Mails sendes stadig ved siden af.
- `NotificationAdvice` henter servicen via `ObjectProvider`, så `@WebMvcTest`-tests uden `NotificationService`-mock bare får 0.

### Glemt adgangskode (#8)
- `GET/POST /forgot-password` → `PasswordResetService.requestReset(email)`: sender et link via `EmailSender`, hvis kontoen findes. Siden svarer det samme, uanset om e-mailen findes (ingen afsløring af konti).
- `GET/POST /reset-password?token=…` → `resetPassword(token, ny kode)` → `redirect:/login?reset`. Ugyldigt, brugt eller udløbet link giver siden `reset-password-invalid`.
- `PasswordResetToken` gemmer kun en SHA-256-hash af tokenet, udløber efter `password-reset.validity-minutes` (standard 60) og kan kun bruges én gang (`markAsUsed`). Et nyt link gør ældre ubrugte links ugyldige.
- Linket bygges med `app.base-url` (standard `http://localhost:8080`). Begge sider står i `permitAll`.

### Admin: redigere og skjule videoer (#18)

| Metode | URL | Controller → service | Resultat |
|---|---|---|---|
| GET | `/admin/videos/{id}/edit` | `AdminVideoController` → `VideoService.getEditForm` + `getAdminRow` | View `admin/video-edit` |
| POST | `/admin/videos/{id}/edit` | → `updateVideo(...)` | `redirect:/admin/videos?updated`, ved fejl siden igen med fejl ved feltet |
| POST | `/admin/videos/{id}/hide` / `show` | → `setHidden(id, true/false)` | `redirect:/admin/videos?hidden` / `?shown` |

- **Knapperne ligger på redigeringssiden** til højre for "Gem ændringer" og "Annullér": rød "Skjul video" (`button-danger`) eller grøn "Vis video" (`button-success`), hvis videoen er skjult. De sender til hide/show med `formaction` og `formnovalidate`. Listen viser kun "Rediger" og mærket "Skjult".

- **Eventet kan ikke ændres** ved redigering (videoen ville flytte til et andet årspas). En ny pris gælder kun nye køb, fordi prisen kopieres til `Purchase.amount`.
- **Skjult video:** vises ikke i kataloget eller søgningen (`findAllByHiddenFalse`), kan ikke købes (`buyVideo` og checkout-siden giver `NotFoundException`), og detalje-/afspillersiden giver 404 for alle **uden** adgang (`VideoDetails.isVisibleTo`). Kunder med adgang (køb, årspas eller admin) kan stadig se den, fx via "Mine køb".
- Kolonnen har `@ColumnDefault("false")`, så `ddl-auto=update` og `data.sql` virker uden ændringer på eksisterende databaser.

### Admin: talerprofiler

| Metode | URL | Controller → service | Resultat |
|---|---|---|---|
| GET/POST | `/admin/speakers` | `AdminSpeakerController` → `SpeakerService.findAllForAdmin` / `createSpeaker(form)` | View `admin/speakers` (formular + liste); efter oprettelse `redirect:/admin/speakers?created` |
| GET/POST | `/admin/speakers/{id}/edit` | → `getEditForm` / `updateSpeaker(id, form)` | View `admin/speaker-edit`; efter gem `redirect:/admin/speakers?updated` |

- **En taler oprettes først som profil** (navn, titel, organisation, bio, billedlink – `SpeakerForm`). Navnet er unikt (tjek med `existsByNameIgnoreCase` + `UNIQUE`-constraint), og fejlen vises ved feltet.
- **Når admin tilføjer eller retter en video, vælges talerne i et søgefelt** (`admin/speaker-picker :: picker` + `static/js/speaker-picker.js`) i stedet for at skrive navne. Valgte profiler vises som mørke "chips" med et ×, og hver har et skjult felt `speakerIds`. Uden JavaScript vises en almindelig flervalgsliste. `VideoForm.speakerIds` kræver mindst én (`@NotEmpty`), og `VideoService` opretter **aldrig** nye talere – et ukendt id giver `IllegalArgumentException`, som vises ved talerfeltet.
- Talere vises kun med navn (ingen alder) på profilen, i talerlisten, i hover-kortet og i søgefeltet i videoformularen. Lokale MySQL-databaser beholder den gamle kolonne `birth_date` (ddl-auto sletter ikke kolonner); den bruges ikke og kan ignoreres eller droppes.

### Admin: salgsoversigt (#19)

| Metode | URL | Controller → service | Resultat |
|---|---|---|---|
| GET | `/admin/sales` | `AdminSalesController` → `SalesService.getSalesOverview()` | View `admin/sales` (`SalesOverview` med én `EventSales` pr. event + totaler) |

- **Kun `PAID`-køb tæller.** `PENDING`, `CANCELLED` og `EXPIRED` er aldrig betalt, og `REFUNDED` er ikke længere omsætning.
- Omsætningen er `Purchase.amount` (det, kunden faktisk betalte), ikke videoens nuværende pris.
- Et enkeltkøb hører til videoens event, et årspas til sit eget event. Events uden salg vises med 0.
- To forespørgsler i alt: `PurchaseRepository.findByStatus(PAID)` (med `@EntityGraph` på video, video.event og event) og alle events.

### Demodata og logins (`data.sql`)
- `admin@folkemoedet.dk` / `admin123` (ADMIN), `kunde@folkemoedet.dk` / `test1234` (USER) og `anna@folkemoedet.dk` / `test1234` (USER, koblet til talerprofilen Anna Holm, ser "Mine foredrag"). Demo-logins er bekræftede (`UPDATE` i `data.sql`).
- Bruger `INSERT IGNORE`, så appen kan genstartes. Den **opdaterer ikke** rækker, der allerede findes: ændres `data.sql`, skal de berørte tabeller tømmes lokalt.
- Tests bruger den ikke (`spring.sql.init.mode=never` i `src/test/resources/application.properties`).

## Arkitektur og konventioner

### Lag
1. **Controller → Service → Repository.** Controllere indeholder ingen forretningslogik og kalder aldrig repositories direkte.
2. **Hver service er et interface + en `*Impl`-klasse** (fx `EventService` / `EventServiceImpl`). Controllere afhænger kun af interfacet.
3. **Entities sendes ikke til skabelonerne.** Brug DTO'er i `dto/` (fx `CatalogVideo`, `YearVideoGroup`). `spring.jpa.open-in-view=false`, så lazy-felter kan ikke læses i Thymeleaf.
4. **Formularer** er `*Form`-klasser i `dto/` med Bean Validation (`@NotBlank`, `@Size` osv.) og danske fejlbeskeder.
5. **Logik, der kun bruger objektets egne felter, ligger i modellen** (fx `Video.isAvailable()`). Logik, der kræver flere objekter eller databasen, ligger i en service (fx `hasAccessToVideo`).
6. **Lav kun setters, som en user story kræver.** Brug metoder med sigende navne (fx `attachVideo(...)`) frem for generelle setters.
7. **Tilstandsskift** (fx købsstatus) sker via metoder på entity'en, der tjekker, om overgangen er lovlig – aldrig via `setStatus(...)`.

### Fejlhåndtering
- Forretningsfejl kastes som egne exceptions i `exception/` (fx `EmailAlreadyInUseException`, `AlreadyPurchasedException`, `NotFoundException`).
- Controlleren fanger dem og viser fejlen ved det rigtige felt med `bindingResult.rejectValue(...)`.
- Dobbeltoprettelse håndteres to steder: et `existsBy...`-tjek før gem **og** `saveAndFlush` med `catch (DataIntegrityViolationException)`, som fanger samtidige requests via databasens `UNIQUE`-constraint. Undtagelse: `Purchase` har ingen sådan constraint (se state machine-afsnittet); her tjekker servicen `PAID`/`PENDING` i stedet.
- Ulovlige tilstandsskift giver `IllegalStateException` fra entity'en.
- `NotFoundException` har `@ResponseStatus(HttpStatus.NOT_FOUND)` og giver derfor 404 overalt uden ekstra kode. En controller kan vise sin egen side med en lokal `@ExceptionHandler` (fx `CheckoutController`, `VideoPlaybackController`), som går forud for den globale.
- Exception-beskeder, der vises for brugeren, skrives på dansk.

### Sikkerhed
- **Offentlige sider** står i `permitAll()` i `SecurityConfig`: `/`, `/search`, `/videos/*`, `/register`, `/login`, `/forgot-password`, `/reset-password`, `/register/check-email`, `/verify-email`, `/verify-email/resend`, `/test-mailbox`, `/speakers`, `/speakers/*`, `/error`, `/terms`, `/privacy` og statiske filer. Alt andet kræver login. Åbn så lidt som muligt: brug `*` (ét led) frem for `**` (alt under), så nye undersider ikke bliver offentlige ved et uheld.
- **Rækkefølgen af regler** i `authorizeHttpRequests` betyder noget: den første regel, der matcher, vinder. Specifikke regler øverst, `anyRequest()` altid sidst. Inden for ét `requestMatchers(...)`-kald er rækkefølgen ligegyldig.
- **Admin-sider** ligger under `/admin/...` og beskyttes med `@PreAuthorize("hasRole('ADMIN')")` på controller-klassen (aktiveret i `MethodSecurityConfig`).
- **Adgangsregler tjekkes altid i backenden**, ikke kun ved at skjule knapper i Thymeleaf.
- Login bruger e-mail som brugernavn (`usernameParameter("email")`), og `AccountUserDetailsService` normaliserer e-mailen.
- Logout er en POST-formular (CSRF). Formularer bruger `th:action`, som tilføjer CSRF-token automatisk.

### Thymeleaf og layout
- **Alle sider bruger de fælles fragmenter:** header (logo, søgefelt, menu (Videoer, Talere, Admin), `fragments/auth :: authLinks`) øverst og `fragments/footer :: footer` nederst. Footeren viser firmanavn, CVR og links til betingelser og privatlivspolitik, og yderst til højre Thetas logo (et sort, håndskrevet θ, `.footer-theta`), der åbner vores gruppe på Theta (`https://app.theta.dk/grupper/747435116168433`) i et nyt vindue.
- Hver side har `<link rel="icon" type="image/svg+xml" th:href="@{/images/logo.svg}">` lige under stylesheet-linket, så logoet vises i browserfanen. Husk den på nye sider.
- Firmaoplysninger kommer fra `company.*` i `application.properties` via `CompanyInfoAdvice`.
- **Tekstlinks er blå** (`--color-link`, mørkere blå `--color-link-hover`, når musen er over) og har aldrig en streg under. Det står på `a` i `style.css`, så nye links automatisk bliver blå. Knapper, menuen, admin-fanerne og kort (videokort, talerkort, årspas) sætter deres egen farve.
- Links skrives med `@{/...}`. Priser formateres med `#numbers.formatDecimal(pris, 1, 'POINT', 2, 'COMMA')` + `' kr.'`.
- Synlighed efter login/rolle styres med `sec:authorize`.
- **Profilmenu øverst til højre:** når man er logget ind, erstattes "Mine køb", navnet og "Log ud" af et rundt profilikon (`fragments/auth.html`, `.profile-menu`) med forbogstavet i navnet (`currentUserName` fra `CurrentUserAdvice`; navnet ligger i `AccountUserDetails`, så der er intet databaseopslag pr. side). Et klik åbner en lille menu med navn og e-mail, i denne rækkefølge "Min konto", "Notifikationer" (med rød prik ved ulæste), "Mine køb" (ikke admin), "Mine foredrag" (ikke admin), "Mine e-mails (test)" (`/test-mailbox`), admin-siderne inkl. "Anmodninger" og "Rapporteringer" (kun admin) og "Log ud" (POST-formular med CSRF). Menuen er et `<details>`-element, så den virker uden JavaScript; `static/js/profile-menu.js` lukker den ved klik udenfor eller Escape. Admin ser ikke "Mine køb" (admin køber aldrig noget). Gæster ser stadig "Log ind" og "Opret konto".

### Kode
- Klasser, metoder, variabler og kommentarer i koden skrives på **engelsk**. Tekst, brugeren ser, på **dansk**.
- Constructor injection, ikke `@Autowired` på felter.
- Id'er er `Long`, ikke `long`.
- Hemmeligheder (databasekodeord, API-nøgler, signeringsnøgler) må **aldrig** committes. Brug miljøvariabler, fx `${DB_PASSWORD}` og `VIDEO_SIGNING_KEY`.
- Formatér med **Code → Reformat Code** og ryd imports med **Ctrl + Alt + O**, før der committes.

### Repositories
- Afledte metodenavne: `findBy...`, `existsBy...`, `countBy...`, evt. `OrderBy...Asc/Desc`. Metodenavn og parametertype skal passe sammen (`findByEventId(Long)` eller `findByEvent(Event)`).
- Hent relationer, der skal vises, med `@EntityGraph`, så der ikke opstår lazy-loading-fejl.

### Tests
- Tests kører på H2 via `src/test/resources/application.properties` og må ikke kræve MySQL.
- Ny forretningslogik i services skal have unit tests. Controllere testes med `@WebMvcTest` / MockMvc.

## Git-arbejdsgang

Fuld beskrivelse: `doc/branching-strategi.md`.

```
feature/... og fix/...  ─▶  dev  ─▶  staging  ─▶  main
```

- **`dev` er default branch.** Nye branches laves altid fra `dev`, og pull requests går til `dev`.
- **`staging`** er den testede version, der vises for kunden. **`main`** er den officielle version, der afleveres og deployes. Kun DevOps-ansvarlig flytter kode `dev → staging → main`.
- Ingen pusher direkte til `dev`, `staging` eller `main`.
- Én branch pr. issue: `feature/<issue-nr>-kort-navn` (fx `feature/12-vod-arkiv`) eller `fix/<issue-nr>-kort-navn`.
- Commit-beskeder skrives på dansk i bydeform, fx `Tilføj søgning på talere`.
- Pull requests skal have `Closes #<issue-nr>` i beskrivelsen (ét nøgleord pr. issue), så issuet lukkes ved merge til `dev`.
- En anden end forfatteren reviewer og godkender pull requestet.
- Hent altid den nyeste `dev` (**Git → Pull** på `dev`), før du laver en ny branch.
- Tag kun stories fra det nuværende sprint. Er du færdig, så hjælp de andre eller sig til ved standup, før du tager en ny story fra backloggen.

## Dokumentation (`doc/`)

Alle diagrammer laves i **draw.io**. Gem både `.drawio`-filen og en eksporteret `.png`.

| Artefakt | Filnavn |
|---|---|
| Use-case-diagram | `doc/use-case.drawio` / `.png` |
| Domænemodel | `doc/domaenemodel.drawio` / `.png` |
| ER-diagram (3NF) | v1 i FigJam, `doc/er-diagram-v2.*`, `-v3.*` (talerkonti, tokens, notifikationer og kommentarer – nyeste) |
| Klassediagram | `doc/klassediagram-v1.*` (hele systemet), `-v2.*` (køb og betaling), `-v3.*` (køb, betaling og visning af videoer), `-v4.*` (talerkonti, e-mailbekræftelse, notifikationer og kommentarer – nyeste) |
| State machine (Purchase) | `doc/state-machine-purchase-v1.*` + `-v2.*` |
| State machine (SpeakerClaim) | `doc/state-machine-speaker-claim-v1.*` |
| Definition of Done | `doc/definition-of-done.md` |
| Wireframes | Figma + eksport til `doc/wireframes/` |
| Burnup/burndown | `doc/burndown/sprint-<nr>.png` |
| Kundemøder | `doc/kundemoeder/kundemoede-<nr>.md` |
| Sprint-dokumentation | `doc/sprints/sprint-<nr>.md` |
| Branching-strategi | `doc/branching-strategi.md` |
| Indholdsfortegnelse | `doc/README.md` |

Diagrammerne er levende dokumentation og opdateres, når strukturen ændrer sig. **Gamle versioner slettes ikke:** de omdøbes til `-v1`, og den nye gemmes som `-v2`, `-v3` osv. med en note i diagrammet om, hvad der er ændret. Så kan man se, hvordan vores forståelse har udviklet sig (vigtigt til eksamen). Afviger koden fra et diagram, rettes enten koden eller diagrammet – efter aftale i gruppen.

## Definition of Done (kort)

En user story er færdig, når:
- [ ] Acceptkriterierne i issuet er opfyldt, og det virker i browseren fra start til slut
- [ ] Koden følger denne fil (lag, sikkerhed, layout, sprog)
- [ ] Projektet bygger, og alle tests består
- [ ] Ny forretningslogik har tests
- [ ] Pull request er reviewet af en anden og merget til `dev`
- [ ] Relevante diagrammer i `doc/` er opdateret
- [ ] Issuet står som *Done* på boardet

Den fulde version står i `doc/definition-of-done.md`.
