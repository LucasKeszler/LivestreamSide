# User stories: Talerkonti og "Mine foredrag"

Formål: En taler (fx Lars Løkke eller Per Olsen), der opretter en konto, skal kunne se sine egne foredrag under **"Mine foredrag"** i profilmenuen. Kontoen skal kobles til den rigtige talerprofil, uden at admin skal sende mails ud til alle talere, og uden at en fremmed kan overtage en profil.

Besluttet af PO (Mads):
- Kobling sker **ikke** ud fra navnet (alle kan skrive "Lars Løkke").
- Er talerens e-mail kendt (fx fra samtykket på Folkemødet), kobles kontoen **automatisk**, når taleren har bekræftet sin e-mail.
- Er e-mailen ukendt, kan taleren **gøre krav på profilen**, og admin godkender med ét klik.
- En koblet taler kan **se sine egne videoer gratis**. Andre videoer skal købes som normalt.

Rækkefølge: Story A skal laves først, fordi B og C bygger på en bekræftet e-mail.

---

## Story A – Bekræft e-mail ved oprettelse af konto

**Som** ny bruger
**vil jeg** bekræfte min e-mail via et link, når jeg opretter en konto,
**så** siden ved, at e-mailen faktisk er min.

**Acceptkriterier**
- [ ] Når jeg opretter en konto, sendes en mail "Bekræft din e-mail" med et personligt link (`/verify-email?token=…`).
- [ ] Linket virker i 24 timer (`email-verification.validity-hours`) og kun én gang. Et nyt link gør ældre ubrugte links ugyldige.
- [ ] Kun en SHA-256-hash af tokenet gemmes i databasen (samme mønster som "Glemt adgangskode").
- [ ] Klikker jeg på linket, bliver min e-mail markeret som bekræftet, og jeg ser en bekræftelsesside.
- [ ] Ugyldigt, brugt eller udløbet link giver en side, der forklarer det, og hvordan jeg får et nyt.
- [ ] Jeg kan stadig logge ind og købe, før jeg har bekræftet (bekræftelsen bruges til talerkobling).
- [ ] På **"Min konto"** (profilmenuen) kan jeg se, om min e-mail er bekræftet, og få tilsendt et nyt link.
- [ ] Linket virker også, selvom jeg ikke er logget ind.

**Teknisk**
- `Account.emailVerifiedAt` + `isEmailVerified()` / `markEmailVerified(...)`.
- `EmailVerificationToken` (entity), `EmailVerificationService` / `Impl`, `EmailVerificationController`, `AccountController` (`/account`).
- `/verify-email` i `permitAll`.

---

## Story B – Kobling mellem konto og talerprofil + "Mine foredrag"

**Som** taler
**vil jeg** automatisk blive koblet til min talerprofil, når jeg opretter en konto med den e-mail, admin har registreret,
**så** jeg kan se mine egne foredrag under "Mine foredrag".

**Acceptkriterier**
- [ ] Admin kan skrive en (valgfri) e-mail på en talerprofil. E-mailen er unik og vises aldrig offentligt.
- [ ] Når en bruger bekræfter sin e-mail, og den matcher en talerprofils e-mail, kobles kontoen automatisk til talerprofilen.
- [ ] Skriver admin e-mailen på profilen **efter** taleren har oprettet og bekræftet sin konto, kobles de også automatisk.
- [ ] En talerprofil kan kun være koblet til én konto, og en konto kun til én talerprofil.
- [ ] En ubekræftet konto bliver **aldrig** koblet automatisk.
- [ ] I profilmenuen er der **"Mine foredrag"** (`/my-talks`). Er jeg koblet, ser jeg min talerprofil, antal foredrag, samlede visninger og mine videoer som kort. Er jeg ikke koblet, forklarer siden, hvordan jeg bliver det.
- [ ] Som koblet taler kan jeg afspille mine egne videoer gratis. Jeg kan ikke købe dem (købsknappen er væk, og backenden afviser købet).
- [ ] I admin kan man se, hvilke talere der har en koblet konto, og fjerne en kobling.

**Teknisk**
- `Speaker.email` (unik), `Account.speaker` (`@OneToOne`, unik).
- `SpeakerAccountService` / `Impl`: `linkIfEmailMatches(account)`, `linkIfAccountExists(speaker)`, `getMyTalks(email)`, `unlink(speakerId)`.
- `PurchaseServiceImpl.hasAccess` og `getVideoAccess` giver adgang til egne videoer (`VideoAccess.ownVideoIds`).
- `MyTalksController` (`/my-talks`).

---

## Story C – "Gør krav på profilen" og admin-godkendelse

**Som** taler, hvis e-mail admin ikke kender,
**vil jeg** kunne gøre krav på min talerprofil,
**så** admin kan godkende, at det er mig, og jeg får adgang til "Mine foredrag".

**Acceptkriterier**
- [ ] På en talerprofil, der ikke er koblet til nogen, står **"Er det dig? Gør krav på profilen"**.
- [ ] Jeg skal være logget ind og have bekræftet min e-mail for at sende en anmodning. Ellers får jeg at vide, hvad jeg mangler.
- [ ] Jeg kan skrive en kort besked (fx hvilket foredrag og hvilken organisation), højst 500 tegn.
- [ ] Jeg kan kun have én åben anmodning pr. profil, og jeg kan ikke gøre krav, hvis min konto allerede er koblet til en taler.
- [ ] Admin ser alle åbne anmodninger på **Admin → Anmodninger** med navn, e-mail, talerprofil og besked.
- [ ] Admin kan **godkende** (kontoen kobles, og min e-mail gemmes på talerprofilen, hvis den var tom) eller **afvise**.
- [ ] En anmodning går fra `PENDING` til `APPROVED` eller `REJECTED` via metoder på entity'en. Ulovlige overgange giver `IllegalStateException`.
- [ ] Er profilen blevet koblet til en anden imens, kan anmodningen ikke godkendes (admin får en besked).
- [ ] Jeg får en mail, når min anmodning er godkendt eller afvist.

**Teknisk**
- `SpeakerClaim` (entity) + `SpeakerClaimStatus` (enum).
- Metoder i `SpeakerAccountService`: `requestClaim(...)`, `getPendingClaims()`, `approveClaim(id)`, `rejectClaim(id)`, `getClaimState(email, speakerId)`.
- `SpeakerClaimController` (`/speakers/{id}/claim`), `AdminSpeakerClaimController` (`/admin/speaker-claims`).

---

## Ikke med nu (senere stories)
- Taleren retter selv sin bio og sit billede.
- Statistik pr. video for taleren (visninger over tid).
- Spærre login for ubekræftede konti.
