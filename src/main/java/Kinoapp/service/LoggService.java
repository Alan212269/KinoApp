package kinoapp.service;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.BufferedReader;
import java.io.FileReader;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LoggService {

    // Logger sletting av billett med ansattens navn og tidspunkt
    public static void loggSletting(String billettkode, String ansatt) {
        try (PrintWriter writer = new PrintWriter(new FileWriter("slettinger.dat", true))) {
            String tidspunkt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            writer.println(tidspunkt + " - Ansatt: " + ansatt + " slettet billett: " + billettkode);
        } catch (Exception e) {
            System.err.println("Feil ved loggføring: " + e.getMessage());
        }
    }

    // Leser og skriver ut hele sletteloggen til konsollen
    public static void visLogg() {
        File loggfil = new File("slettinger.dat");

        if (!loggfil.exists()) {
            System.out.println("Ingen slettinger er loggført ennå.");
            return;
        }

        System.out.println("\n=== SLETTINGSHISTORIKK ===");

        try (BufferedReader reader = new BufferedReader(new FileReader(loggfil))) {
            String linje;
            while ((linje = reader.readLine()) != null) {
                System.out.println(linje);
            }
        } catch (Exception e) {
            System.err.println("Feil ved lesing av loggfil: " + e.getMessage());
        }
    }
}
