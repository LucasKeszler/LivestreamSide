# Use-case-beskrivelser – Folkemødet Videoer

Hører til [`use-case-v1.png`](use-case-v1.png). Oversigten viser alle use-cases. De fem vigtigste er beskrevet fuldt ud nedenfor (aktør, forudsætninger, hovedforløb, alternative forløb og resultat).

## Oversigt

| Nr. | Use-case | Primær aktør | Kort beskrivelse | User story |
|---|---|---|---|---|
| UC1 | Se katalog pr. år | Gæst | Se alle videoer grupperet pr. Folkemøde, nyeste år først | – |
| UC2 | Søg og filtrér videoer | Gæst | Søg i titel, beskrivelse og talere, filtrér på år | #5 |
| UC3 | Se videodetaljer | Gæst | Se titel, event, talere, varighed og pris for én video | #4 |
| UC4 | Se talerprofil | Gæst | Se en talers profil og vedkommendes videoer | #52–#54, #56 |
| UC5 | Opret konto | Gæst | Opret konto og få et bekræftelseslink på mail | – |
| UC6 | Log ind | Gæst | Log ind med e-mail og adgangskode | – |
| UC7 | Bekræft e-mail | Kunde | Klik på linket i mailen, så kontoen kan bruges | – |
| UC8 | Nulstil adgangskode | Kunde | Få et nulstillingslink på mail og vælg ny adgangskode | #8 |
| UC9 | Køb enkeltvideo | Kunde | Køb adgang til én video | #9 |
| UC10 | Køb årspas | Kunde | Køb adgang til alle videoer fra ét Folkemøde, også senere videoer | – |
| UC11 | Bekræft køb (acceptér fortrydelsesret) | Kunde | Se ordreoversigten og acceptér, at fortrydelsesretten bortfalder | #12 |
| UC12 | Betal | Kunde | Betal hos betalingsudbyderen (i dag testbetaling) | #30 |
| UC13 | Send kvittering | – (system) | Kvittering sendes på mail, når købet er betalt | #15 |
| UC14 | Afspil købt video | Kunde | Se en video, man har adgang til | #13 |
| UC15 | Tjek adgang | – (system) | Afgør, om kunden har et betalt enkeltkøb eller årspas | #13 |
| UC16 | Se mine køb | Kunde | Se aktive årspas og betalte køb | #14 |
| UC17 | Kommentér, like og anmeld kommentarer | Kunde | Skriv og svar på kommentarer, like og anmeld | – |
| UC18 | Se notifikationer | Kunde | Se beskeder, fx om betalt køb og afgjort profilkrav | – |
| UC19 | Gør krav på talerprofil | Taler | Bed om at få sin konto koblet til sin talerprofil | – |
| UC20 | Se mine foredrag | Taler | Se de videoer, man selv medvirker i | – |
| UC21 | Administrér events | Admin | Opret Folkemøder med år, sted og årspaspris | – |
| UC22 | Tilføj, redigér og skjul videoer | Admin | Vedligehold videoer og deres talere | #17, #18 |
| UC23 | Administrér talere | Admin | Redigér talerprofiler og fjern kobling til en konto | – |
| UC24 | Behandl profilkrav | Admin | Godkend eller afvis "Gør krav på talerprofil" | – |
| UC25 | Behandl anmeldte kommentarer | Admin | Slet en anmeldt kommentar eller afvis anmeldelsen | – |
| UC26 | Se salgsoversigt | Admin | Se salg pr. video, årspas og i alt | #19 |

"–" betyder, at use-casen ikke har ét bestemt issue-nummer, vi kan henvise til.

---

## UC9 – Køb enkeltvideo

| | |
|---|---|
| **Primær aktør** | Kunde |
| **Sekundær aktør** | Betalingsudbyder, Mailtjeneste |
| **Forudsætninger** | Kunden er logget ind med bekræftet e-mail. Videoen er lagt op (har en videofil). |
| **Udløser** | Kunden trykker "Køb video" på forsiden eller på videosiden. |

**Hovedforløb**
1. Systemet viser "Bekræft køb" med video, Folkemøde og pris inkl. moms.
2. Kunden markerer, at fortrydelsesretten bortfalder, når videoen er tilgængelig (UC11), og trykker "Gå til betaling".
3. Systemet tjekker, at kunden ikke allerede har betalt adgang, og opretter et køb med status **PENDING**.
4. Systemet starter betalingen hos betalingsudbyderen og gemmer betalingsreferencen.
5. Kunden betaler (UC12).
6. Systemet markerer købet som **PAID**.
7. Systemet sender en kvittering på mail (UC13) og en notifikation.
8. Kunden kan nu afspille videoen (UC14).

**Alternative forløb**
- **2a. Checkboksen er ikke markeret:** systemet viser siden igen med en fejl. Der oprettes intet køb.
- **3a. Kunden har allerede betalt for videoen eller har årspas til Folkemødet:** systemet viser "Du har allerede adgang", og der oprettes intet køb.
- **3b. Kunden har et ufærdigt køb (PENDING) af videoen:** systemet genbruger det i stedet for at oprette et nyt.
- **5a. Kunden annullerer betalingen:** købet får status **CANCELLED** og giver ingen adgang. Kunden kan købe igen senere.

**Resultat:** Kunden har et betalt køb af videoen og adgang til den.
**Regler:** Kun et køb med status PAID giver adgang. En status kan kun skifte via de lovlige overgange i state machine'en (`state-machine-purchase-v2.png`).

---

## UC14 – Afspil købt video

| | |
|---|---|
| **Primær aktør** | Kunde |
| **Sekundær aktør** | Videotjeneste |
| **Forudsætninger** | Kunden er logget ind. |
| **Udløser** | Kunden trykker "Se video" på videosiden. |

**Hovedforløb**
1. Systemet tjekker kundens adgang (UC15): et betalt enkeltkøb af videoen *eller* et betalt årspas til videoens Folkemøde.
2. Systemet beder videotjenesten om et signeret afspilningslink, der udløber efter kort tid.
3. Systemet viser afspilleren og hvordan kunden har adgang ("via enkeltkøb" / "via årspas").
4. Kunden ser videoen.

**Alternative forløb**
- **1a. Kunden har ikke adgang:** systemet viser en låst afspiller med "Køb video" og "Køb årspas".
- **1b. Kunden er admin:** admin har altid adgang, uden at købe.
- **2a. Videoen er ikke lagt op endnu:** systemet viser "kommer snart".
- **4a. Linket er udløbet eller ændret:** videotjenesten afviser det, og kunden genindlæser siden for at få et nyt link.

**Resultat:** Kun kunder med betalt adgang kan se videoen. Linket kan ikke deles eller genbruges i lang tid.

---

## UC5 + UC7 – Opret konto og bekræft e-mail

| | |
|---|---|
| **Primær aktør** | Gæst |
| **Sekundær aktør** | Mailtjeneste |
| **Forudsætninger** | Ingen. |
| **Udløser** | Gæsten trykker "Opret konto". |

**Hovedforløb**
1. Gæsten udfylder navn, e-mail, adgangskode og gentaget adgangskode.
2. Systemet tjekker felterne og at e-mailen ikke allerede er i brug.
3. Systemet opretter kontoen (rolle USER, adgangskoden gemmes kun som BCrypt-hash).
4. Systemet sender et bekræftelseslink på mail. Linket gælder i 24 timer og kan kun bruges én gang.
5. Kunden klikker på linket (UC7), og systemet markerer e-mailen som bekræftet.
6. Kunden kan nu logge ind.

**Alternative forløb**
- **2a. Ugyldige felter, adgangskoderne er forskellige, eller e-mailen er i brug:** systemet viser fejlen ved det rigtige felt.
- **5b. Admin har givet en talerprofil samme e-mail:** kontoen kobles automatisk til talerprofilen, og kunden får en notifikation (UC19 er så ikke nødvendig).
- **5a. Linket er udløbet eller brugt:** kunden kan bede om et nyt link.
- **6a. Kunden prøver at logge ind før bekræftelse:** login afvises med en besked om at bekræfte e-mailen.

**Resultat:** En konto med bekræftet e-mail. Ingen kan oprette en konto med en e-mail, de ikke selv har adgang til.

---

## UC8 – Nulstil adgangskode

| | |
|---|---|
| **Primær aktør** | Kunde (som ikke kan logge ind) |
| **Sekundær aktør** | Mailtjeneste |
| **Forudsætninger** | Ingen. |
| **Udløser** | Kunden trykker "Glemt adgangskode" på login-siden. |

**Hovedforløb**
1. Kunden skriver sin e-mail.
2. Systemet viser altid den samme besked: "Hvis e-mailen findes, har vi sendt et link".
3. Findes kontoen, sender systemet et nulstillingslink. Linket gælder i 60 minutter og kan kun bruges én gang.
4. Kunden åbner linket og vælger en ny adgangskode.
5. Systemet gemmer den nye adgangskode og gør linket ugyldigt.

**Alternative forløb**
- **3a. E-mailen findes ikke:** der sendes intet, men kunden ser samme besked som i trin 2.
- **4a. Linket er udløbet eller brugt:** systemet beder kunden om at starte forfra.

**Resultat:** Kunden har en ny adgangskode.
**Regler:** Linket gemmes kun som en hash i databasen. Den ens besked i trin 2 forhindrer, at nogen kan finde ud af, hvilke e-mails der har en konto.

---

## UC19 + UC24 – Gør krav på talerprofil

| | |
|---|---|
| **Primær aktør** | Taler (en kunde, der er taler) |
| **Sekundær aktør** | Admin |
| **Forudsætninger** | Taleren er logget ind med bekræftet e-mail, og der findes en talerprofil, som ikke er koblet til en konto. |
| **Udløser** | Taleren trykker "Gør krav på profilen" på sin talerprofil. |

**Hovedforløb**
1. Taleren skriver en kort besked og sender kravet.
2. Systemet opretter et profilkrav med status **PENDING**.
3. Admin ser kravet og godkender det (UC24).
4. Systemet sætter status til **APPROVED** og kobler kontoen til talerprofilen.
5. Taleren får en notifikation og kan se "Mine foredrag" (UC20).

**Alternative forløb**
- **1a. Taleren har allerede et krav, der venter, kontoens e-mail er ikke bekræftet, eller kontoen er allerede koblet til en talerprofil:** systemet viser en forklaring, og der oprettes intet krav.
- **3a. Admin afviser kravet:** status bliver **REJECTED**, kontoen kobles ikke, og taleren får en notifikation.
- **3b. Profilen eller kontoen er blevet koblet til noget andet imens:** godkendelsen afvises, og admin skal afvise kravet.

**Resultat:** Én konto er koblet til én talerprofil.
**Regler:** Et afgjort krav kan ikke ændres (`state-machine-speaker-claim-v1.png`).
