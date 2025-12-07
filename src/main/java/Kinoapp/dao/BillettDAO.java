package kinoapp.dao;

import kinoapp.model.Billett;
import kinoapp.util.DatabaseConnector;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BillettDAO {

    // Lager en unik kode til billetten med 4 store bokstaver og 2 tall
    public String genererUnikBillettkode() {
        String kode;
        Random r = new Random();

        do {
            // Genererer bokstaver A-Z
            String bokstaver = "" + (char)(r.nextInt(26) + 'A') +
                    (char)(r.nextInt(26) + 'A') +
                    (char)(r.nextInt(26) + 'A') +
                    (char)(r.nextInt(26) + 'A');
            // Genererer tall 00-99
            String tall = String.format("%02d", r.nextInt(100));
            kode = bokstaver + tall;
        } while (billettEksisterer(kode)); // Sjekk at koden ikke allerede er brukt

        return kode;
    }

    // Sjekker om billettkoden allerede finnes i databasen
    private boolean billettEksisterer(String kode) {
        String sql = "SELECT COUNT(*) FROM kino.tblbillett WHERE b_billettkode = ?";
        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, kode);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0; // true hvis koden finnes
        } catch (SQLException e) {
            System.err.println("Feil ved sjekk av billettkode: " + e.getMessage());
        }
        return true; // antar koden finnes ved feil
    }

    // Legger til ny billett i databasen med visningsnummer og betalingsstatus
    public Billett opprettBillett(int visningsnr, boolean erBetalt) {
        String kode = genererUnikBillettkode();
        String sql = "INSERT INTO kino.tblbillett (b_billettkode, b_visningsnr, b_erBetalt) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, kode);
            stmt.setInt(2, visningsnr);
            stmt.setBoolean(3, erBetalt);
            stmt.executeUpdate();

            return new Billett(kode, visningsnr, erBetalt);
        } catch (SQLException e) {
            System.err.println("Feil ved oppretting av billett: " + e.getMessage());
            return null;
        }
    }

    // Marker billett som betalt i databasen
    public boolean betalBillett(String billettkode) {
        String sql = "UPDATE kino.tblbillett SET b_erBetalt = true WHERE b_billettkode = ?";

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, billettkode);
            return stmt.executeUpdate() > 0; // return true om oppdatering skjedde
        } catch (SQLException e) {
            System.err.println("Feil ved betaling av billett: " + e.getMessage());
            return false;
        }
    }

    // Sletter billett og plasser knyttet til den i en transaksjon
    public boolean slettBillett(String billettkode) {
        String slettPlassSql = "DELETE FROM kino.tblplassbillett WHERE pb_billettkode = ?";
        String slettBillettSql = "DELETE FROM kino.tblbillett WHERE b_billettkode = ?";

        try (Connection conn = DatabaseConnector.connect()) {
            conn.setAutoCommit(false);

            try (
                    PreparedStatement slettPlass = conn.prepareStatement(slettPlassSql);
                    PreparedStatement slettBillett = conn.prepareStatement(slettBillettSql)
            ) {
                slettPlass.setString(1, billettkode);
                slettPlass.executeUpdate();

                slettBillett.setString(1, billettkode);
                int rows = slettBillett.executeUpdate();

                conn.commit();
                return rows > 0; // return true hvis billetten ble slettet

            } catch (SQLException e) {
                conn.rollback();
                System.err.println("Feil under sletting: " + e.getMessage());
                return false;
            }

        } catch (SQLException e) {
            System.err.println("Feil ved sletting av billett: " + e.getMessage());
            return false;
        }
    }

    // Henter alle billetter fra databasen og returnerer som liste
    public List<Billett> hentAlleBilletter() {
        List<Billett> billetter = new ArrayList<>();
        String sql = "SELECT * FROM kino.tblbillett ORDER BY b_billettkode";

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String kode = rs.getString("b_billettkode");
                int visning = rs.getInt("b_visningsnr");
                boolean betalt = rs.getBoolean("b_erBetalt");
                billetter.add(new Billett(kode, visning, betalt));
            }

        } catch (SQLException e) {
            System.err.println("Feil ved henting av billetter: " + e.getMessage());
        }

        return billetter;
    }

    // Henter en enkelt billett ut fra billettkode
    public Billett hentBillett(String kode) {
        String sql = "SELECT * FROM kino.tblbillett WHERE b_billettkode = ?";

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, kode);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int visningsnr = rs.getInt("b_visningsnr");
                boolean erBetalt = rs.getBoolean("b_erBetalt");
                return new Billett(kode, visningsnr, erBetalt);
            }

        } catch (SQLException e) {
            System.err.println("Feil ved henting av billett: " + e.getMessage());
        }

        return null;
    }

    // Henter alle billetter som ikke er betalt
    public List<Billett> hentUbetalteBilletter() {
        List<Billett> liste = new ArrayList<>();
        String sql = "SELECT * FROM kino.tblbillett WHERE b_erBetalt = false";

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String kode = rs.getString("b_billettkode");
                int visningsnr = rs.getInt("b_visningsnr");
                boolean erBetalt = rs.getBoolean("b_erBetalt");
                liste.add(new Billett(kode, visningsnr, erBetalt));
            }

        } catch (SQLException e) {
            System.err.println("Feil ved henting av ubetalte billetter: " + e.getMessage());
        }

        return liste;
    }

    // Teller totalt antall billetter i databasen
    public int hentAntallBilletter() {
        String sql = "SELECT COUNT(*) FROM kino.tblbillett";
        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Feil ved telling av billetter: " + e.getMessage());
        }
        return 0;
    }

    // Teller totalt antall betalte billetter
    public int hentAntallBetalte() {
        String sql = "SELECT COUNT(*) FROM kino.tblbillett WHERE b_erBetalt = true";
        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Feil ved telling av betalte billetter: " + e.getMessage());
        }
        return 0;
    }

    // Teller totalt antall ubetalte billetter
    public int hentAntallUbetalte() {
        String sql = "SELECT COUNT(*) FROM kino.tblbillett WHERE b_erBetalt = false";
        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Feil ved telling av ubetalte billetter: " + e.getMessage());
        }
        return 0;
    }

    // Skriver ut billettstatistikk i konsollen
    public void visStatistikk() {
        int totalt = hentAntallBilletter();
        int betalt = hentAntallBetalte();
        int ubetalt = hentAntallUbetalte();

        System.out.println("\n=== STATISTIKK ===");
        System.out.println("Totalt antall billetter: " + totalt);
        System.out.println("Betalte billetter: " + betalt);
        System.out.println("Ubetalte billetter: " + ubetalt);

        String sql = """
            SELECT f.f_filmnavn AS filmnavn, COUNT(*) AS antall,
                   SUM(CASE WHEN b.b_erBetalt THEN 1 ELSE 0 END) AS betalte
            FROM kino.tblbillett b
            JOIN kino.tblvisning v ON b.b_visningsnr = v.v_visningnr
            JOIN kino.tblfilm f ON v.v_filmnr = f.f_filmnr
            GROUP BY f.f_filmnavn
            ORDER BY f.f_filmnavn
        """;

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            System.out.println("\nBilletter per film:");
            while (rs.next()) {
                String film = rs.getString("filmnavn");
                int antall = rs.getInt("antall");
                int betalte = rs.getInt("betalte");

                System.out.println("- " + film + ": " + antall + " billetter (" + betalte + " betalt)");
            }

        } catch (SQLException e) {
            System.err.println("Feil ved visning av statistikk: " + e.getMessage());
        }
    }

    // Returnerer billettstatistikk som tekst for bruk i GUI
    public String hentStatistikkTekst() {
        StringBuilder sb = new StringBuilder();

        int totalt = hentAntallBilletter();
        int betalt = hentAntallBetalte();
        int ubetalt = hentAntallUbetalte();

        sb.append("Totalt antall billetter: ").append(totalt).append("\n");
        sb.append("Betalte billetter: ").append(betalt).append("\n");
        sb.append("Ubetalte billetter: ").append(ubetalt).append("\n\n");

        String sql = """
            SELECT f.f_filmnavn AS filmnavn, COUNT(*) AS antall,
                   SUM(CASE WHEN b.b_erBetalt THEN 1 ELSE 0 END) AS betalte
            FROM kino.tblbillett b
            JOIN kino.tblvisning v ON b.b_visningsnr = v.v_visningnr
            JOIN kino.tblfilm f ON v.v_filmnr = f.f_filmnr
            GROUP BY f.f_filmnavn
            ORDER BY f.f_filmnavn
        """;

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            sb.append("Billetter per film:\n");
            while (rs.next()) {
                String film = rs.getString("filmnavn");
                int antall = rs.getInt("antall");
                int betalteFilm = rs.getInt("betalte");

                sb.append("- ").append(film).append(": ").append(antall)
                        .append(" billetter (").append(betalteFilm).append(" betalt)\n");
            }

        } catch (SQLException e) {
            sb.append("Feil ved henting av statistikk: ").append(e.getMessage()).append("\n");
        }

        return sb.toString();
    }
}
