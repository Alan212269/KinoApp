# KinoApp system - Objektorientert programmering 2
Dette er en konsollbasert kinoapp system som er utviklet til hjemmeeksamen i faget OBJ2100 ved USN-Ringerike. Systemet er utviklet i Java med tilkobling til PostgreSQL database, og den støtter ulike brukerroller som "Kunde", "Ansatt" og "Admin".

## Funksjonalitet:

### Generell Funksjonalitet:
- Innlogging via brukernavn og PIN kode
- Hash kryptering av PIN kode (SHA-256)
- JDBC tilkobling til PostgreSQL
- Robust feilhåndteringe
- Grafisk brukergrensesnitt JavaFX GUI for alle brukerroller

### Kunde Funksjonalitet:
- Velge film/visning, sete og rad
- Reservere/bestille billett og betale den
- Endre PIN-kode dersom kunde ønsker ja/nei
- GUI for bestilling og PIN-endring som er brukervennlig

### Ansatt Funksjonalitet:
- Utskrift av alle billetter som er til salgs
- Sletting av billetter med ja/nei bekreftelse
- Søke på billett med bilettkode
- Utskrift av billetter som er ubetalt
- Utskrift av billett statistikk som totale, betalte, ubetalte og per film
- Endirng av PIN-kode dersom det ønskes ja/nei
- Gui for enkel navigering og funksjonsvalg

### Admin Funksjonalitet:
- Opprettelse av en ny bruker med valg av: Kunde, Ansatt og Admin
- Utskrift av alle slettinger fra "slettinger.dat"
- Mulighet for endring av PIN-kode ja/nei
- GUI for administrasjon

## Teknologier som er brukt:
- Java 21
- PostgreSQL
- JDBC via "postgresql-42.7.2.jar"
- IntelliJ IDEA Community Edition
- SHA-256 hashing med "MessageDigest"
- JavaFX for GUI

## Databasen som er brukt:
- Database navn: "Kino"

### Tabeller som er brukt:
- "tblbruker (b_brukernavn, b_pin, b_rolle)"
- "tblfilm (f_filmnr, f_filmnavn)"
- "tblvisning (v_visningnr, v_filmnr, v_kinosalnr)"
- "tblplass (p_radnr, p_setenr, p_kinosalnr)"
- "tblbillett (b_billettkode, b_visningsnr, b_erBetalt)"
- "tblplassbillett (pb_billettkode, pb_radnr, pb_setenr, pb_kinosalnr)"

## Komme i gang med programmet:

### 1. Klone eller åpne prosjektet i intelliJ / VS Code.

### 2. Sette opp databse:
- Oprette databasen "Kino" i PostgreSQL
- Kjøre SQL-scripten for å lage tabellene og legge inn eksempeldata

### 3. Kjøre prosjektet:
- Kjør "LoginGUI" filen
- Logge inn med en av tesbrukerene som er oppgitt

## Tilgjengelige testbrukere:
Brukernavn: PIN:    Rolle:
"admin1"    "9999"  "Admin"
"ansatt1"   "5555"  "Ansatt"
"kunde1"    "1234"  "Kunde"

## Eksempler på "slettinger.dat" utskrifter:
- 2025-05-19 14:43:12 - Ansatt: ansatt1 slettet billett: XABC42
- 2025-05-19 15:07:55 - Ansatt: ansatt1 slettet billett: ZZZ99

## Prosjektstrukturen:
1. Kinoapp/
2. dao/
3. model/
4. service/
5. util/
7. gui/
6. Main.java/

## Forbedringer implementert utover minimumskravet:
- Endring av PIN-kode for bruker som er innlogget.
- Loggføring av billetter som er slettet "slettinger.dat"
- En ja/nei bekreftelse på sletting av billett
- Statistikk for antall biletter og visninger
- Søk etter billett med billettkode
- Utskrift av kun ubetalte billetter
- Brukervennlig struktur av menyer og feilmeldinger
- Innlogging via GUI
- Klikkbar navigasjon for visning og reservasjon
- Validering av input i GUI
- Navigasjon mellom menyer og funksjoner i GUI

## Utvikler:
Alan Jan Urban 
Fag: Objektorientert Programmering 2
USN Ringerike, 2025

## Lisens
- Dette er et eksamensprosjekt ved USN-Ringerike og blir ikke offentlig.