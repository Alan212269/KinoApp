package kinoapp;

import kinoapp.util.DatabaseConnector;
import kinoapp.dao.*;
import kinoapp.model.*;
import kinoapp.service.*;

import java.sql.Connection;
import java.util.List;
import java.util.Scanner;
import java.io.BufferedReader;
import java.io.FileReader;

public class Main {
    public static void main(String[] args) {
        // Koble til databasen
        Connection conn = DatabaseConnector.connect();
        if (conn == null) {
            System.out.println("Kunne ikke koble til databasen.");
            return;
        }

        System.out.println("Tilkobling til database vellykket!");

        Scanner scanner = new Scanner(System.in);

        // Be om brukernavn og PIN
        System.out.println("\n=== INNLOGGING ===");
        System.out.print("Brukernavn: ");
        String brukernavn = scanner.next();
        System.out.print("PIN: ");
        String pin = scanner.next();
        scanner.nextLine(); // Rydd opp i scanner-buffer

        BrukerDAO brukerDAO = new BrukerDAO();
        Bruker innlogget = brukerDAO.loggInn(brukernavn, pin);

        // Sjekk om innlogging var vellykket
        if (innlogget == null) {
            System.out.println("Feil brukernavn eller PIN.");
            return;
        }

        System.out.println("Logget inn som: " + innlogget.getBrukernavn() + " (" + innlogget.getRolle() + ")");

        // Kjøre meny basert på brukerrolle
        switch (innlogget.getRolle()) {
            case "kunde" -> kjørKundeDel(scanner, brukernavn);
            case "ansatt" -> kjørAnsattDel(scanner, brukernavn);
            case "admin" -> kjørAdminDel(scanner);
            default -> System.out.println("Ukjent rolle.");
        }

        scanner.close();
    }

    // Admin-meny valg
    public static void kjørAdminDel(Scanner scanner) {
        BrukerDAO brukerDAO = new BrukerDAO();

        while (true) {
            System.out.println("\n=== ADMINMENY ===");
            System.out.println("1. Opprett ny bruker");
            System.out.println("2. Vis slettinger");
            System.out.println("0. Logg ut");
            System.out.print("Valg: ");
            int valg = scanner.nextInt();
            scanner.nextLine(); // Rydd scanner-buffer

            switch (valg) {
                case 1 -> {
                    System.out.print("Brukernavn: ");
                    String nyttBrukernavn = scanner.next();
                    System.out.print("PIN (4 siffer): ");
                    String nyPin = scanner.next();
                    System.out.print("Rolle (kunde / ansatt / admin): ");
                    String nyRolle = scanner.next().toLowerCase();
                    scanner.nextLine();

                    boolean ok = brukerDAO.opprettBruker(nyttBrukernavn, nyPin, nyRolle);
                    if (ok) {
                        System.out.println("Bruker opprettet!");
                    } else {
                        System.out.println("Kunne ikke opprette bruker.");
                    }
                }
                case 2 -> visSlettinger();
                case 0 -> {
                    System.out.println("Logger ut...");
                    return;
                }
                default -> System.out.println("Ugyldig valg.");
            }
        }
    }

    // Viser loggfil med slettinger
    public static void visSlettinger() {
        System.out.println("\n=== LOGG: slettinger.dat ===");
        try (BufferedReader reader = new BufferedReader(new FileReader("slettinger.dat"))) {
            String linje;
            while ((linje = reader.readLine()) != null) {
                System.out.println(linje);
            }
        } catch (Exception e) {
            System.out.println("Kunne ikke lese loggfil: " + e.getMessage());
        }
    }

    // Kundemeny med valg
    public static void kjørKundeDel(Scanner scanner, String brukernavn) {
        BrukerDAO brukerDAO = new BrukerDAO();

        System.out.println("\n=== KUNDEMENY ===");
        System.out.println("1. Bestill billett");
        System.out.println("2. Endre PIN-kode");
        System.out.print("Valg: ");
        int valg = scanner.nextInt();
        scanner.nextLine();

        switch (valg) {
            case 1 -> bestillBillett(scanner, brukernavn);
            case 2 -> {
                System.out.print("Skriv inn ny PIN: ");
                String nyPin = scanner.nextLine();
                if (brukerDAO.oppdaterPin(brukernavn, nyPin)) {
                    System.out.println("PIN er endret.");
                } else {
                    System.out.println("Kunne ikke endre PIN.");
                }
            }
            default -> System.out.println("Ugyldig valg.");
        }
    }

    // Bestilling av billett med validering og ledige plasser
    public static void bestillBillett(Scanner scanner, String brukernavn) {
        FilmDAO filmDAO = new FilmDAO();
        List<Film> filmer = filmDAO.hentAlleFilmer();

        System.out.println("\nFilmer i databasen:");
        for (Film f : filmer) {
            System.out.println(f);
        }

        VisningDAO visningDAO = new VisningDAO();
        List<Visning> visninger = visningDAO.hentAlleVisninger();

        System.out.println("\nAlle visninger:");
        for (Visning v : visninger) {
            System.out.println(v);
        }

        System.out.print("\nSkriv inn visningsnummer du ønsker billett til: ");
        int valgtVisningsnr = scanner.nextInt();
        scanner.nextLine();

        int valgtSal = 0;
        for (Visning v : visninger) {
            if (v.getVisningnr() == valgtVisningsnr) {
                valgtSal = v.getKinosalnr();
                break;
            }
        }

        if (valgtSal == 0) {
            System.out.println("Ugyldig visning.");
            return;
        }

        PlassService plassService = new PlassService();
        List<Plass> ledigePlasser = plassService.hentLedigePlasserForVisning(valgtVisningsnr, valgtSal);

        System.out.println("\nLedige plasser for visning " + valgtVisningsnr + ":");
        for (Plass p : ledigePlasser) {
            System.out.println(p);
        }

        System.out.print("\nSkriv inn radnummer: ");
        int radnr = scanner.nextInt();
        System.out.print("Skriv inn setenummer: ");
        int setenr = scanner.nextInt();
        scanner.nextLine();

        BillettDAO billettDAO = new BillettDAO();
        Billett billett = billettDAO.opprettBillett(valgtVisningsnr, false);

        if (billett != null) {
            PlassDAO plassDAO = new PlassDAO();
            boolean ok = plassDAO.leggTilPlassTilBillett(radnr, setenr, valgtSal, billett.getBillettkode());

            if (ok) {
                System.out.println("\nBillett reservert:");
                System.out.println(billett);
                System.out.println("Plass: Rad " + radnr + ", Sete " + setenr + ", Sal " + valgtSal);

                System.out.print("\nVil du betale for billetten nå? (ja/nei): ");
                String svar = scanner.nextLine().toLowerCase();

                if (svar.equals("ja")) {
                    boolean betalt = billettDAO.betalBillett(billett.getBillettkode());
                    if (betalt) {
                        System.out.println("Billetten er nå betalt!");
                    } else {
                        System.out.println("Betaling feilet.");
                    }
                } else {
                    System.out.println("Billetten er fortsatt ubetalt.");
                }

            } else {
                System.out.println("Kunne ikke legge til plass.");
            }
        } else {
            System.out.println("Klarte ikke opprette billett.");
        }
    }

    // Ansattmeny med flere funksjoner
    public static void kjørAnsattDel(Scanner scanner, String ansattBrukernavn) {
        BillettDAO billettDAO = new BillettDAO();
        BrukerDAO brukerDAO = new BrukerDAO();

        while (true) {
            System.out.println("\n=== ANSATTMENY ===");
            System.out.println("1. Vis alle billetter");
            System.out.println("2. Slett billett");
            System.out.println("3. Søk etter billettkode");
            System.out.println("4. Vis ubetalte billetter");
            System.out.println("5. Vis statistikk");
            System.out.println("6. Endre PIN-kode");
            System.out.println("0. Logg ut");
            System.out.print("Valg: ");
            int valg = scanner.nextInt();
            scanner.nextLine();

            switch (valg) {
                case 1 -> visAlleBilletter();
                case 2 -> {
                    System.out.print("Skriv inn billettkode som skal slettes: ");
                    String kode = scanner.next();
                    scanner.nextLine();
                    System.out.print("Er du sikker på at du vil slette billett " + kode + "? (ja/nei): ");
                    String bekreft = scanner.nextLine().toLowerCase();
                    if (bekreft.equals("ja")) {
                        boolean slettet = billettDAO.slettBillett(kode);
                        if (slettet) {
                            System.out.println("Billett slettet: " + kode);
                            LoggService.loggSletting(kode, ansattBrukernavn);
                        } else {
                            System.out.println("Kunne ikke slette billett. Sjekk om koden eksisterer.");
                        }
                    } else {
                        System.out.println("Sletting avbrutt.");
                    }
                }
                case 3 -> {
                    System.out.print("Skriv inn billettkode: ");
                    String kode = scanner.next();
                    Billett b = billettDAO.hentBillett(kode);
                    if (b != null) {
                        System.out.println("Funnet: " + b);
                    } else {
                        System.out.println("Fant ingen billett med kode: " + kode);
                    }
                }
                case 4 -> {
                    List<Billett> ubetalte = billettDAO.hentUbetalteBilletter();
                    if (ubetalte.isEmpty()) {
                        System.out.println("Ingen ubetalte billetter.");
                    } else {
                        System.out.println("\n=== UBETALTE BILLETTER ===");
                        for (Billett b : ubetalte) {
                            System.out.println(b);
                        }
                    }
                }
                case 5 -> billettDAO.visStatistikk();
                case 6 -> {
                    System.out.print("Skriv inn ny PIN: ");
                    String nyPin = scanner.nextLine();
                    if (brukerDAO.oppdaterPin(ansattBrukernavn, nyPin)) {
                        System.out.println("PIN er endret.");
                    } else {
                        System.out.println("Kunne ikke endre PIN.");
                    }
                }
                case 0 -> {
                    System.out.println("Logger ut...");
                    return;
                }
                default -> System.out.println("Ugyldig valg.");
            }
        }
    }

    // Viser alle billetter til ansatt
    public static void visAlleBilletter() {
        BillettDAO billettDAO = new BillettDAO();
        List<Billett> billetter = billettDAO.hentAlleBilletter();

        if (billetter.isEmpty()) {
            System.out.println("Ingen billetter funnet.");
        } else {
            System.out.println("\n=== ALLE BILLETTER ===");
            for (Billett b : billetter) {
                System.out.println(b);
            }
        }
    }
}
