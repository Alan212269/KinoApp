package kinoapp.dao;

import kinoapp.model.Bruker;
import kinoapp.util.DatabaseConnector;
import kinoapp.util.HashUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class BrukerDAO {

    // Prøver å logge inn bruker med brukernavn og pin
    public Bruker loggInn(String brukernavn, String pin) {
        String sql = "SELECT b_pin, b_rolle FROM kino.tblbruker WHERE b_brukernavn = ?";

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, brukernavn);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                // Henter hashed pin og rolle fra databasen
                String lagretHash = rs.getString("b_pin");
                String rolle = rs.getString("b_rolle");

                // Sjekker om pin stemmer med den lagrede hash
                if (HashUtil.sjekk(pin, lagretHash)) {
                    return new Bruker(brukernavn, rolle);
                }
            }

        } catch (Exception e) {
            System.err.println("Feil ved innlogging: " + e.getMessage());
        }

        return null; // returnerer null om innlogging feiler
    }

    // Lager ny bruker med brukernavn, pin og rolle
    public boolean opprettBruker(String brukernavn, String pin, String rolle) {
        String sql = "INSERT INTO kino.tblbruker (b_brukernavn, b_pin, b_rolle) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String hash = HashUtil.hash(pin); // hasher pin før lagring
            stmt.setString(1, brukernavn);
            stmt.setString(2, hash);
            stmt.setString(3, rolle);
            stmt.executeUpdate();

            return true; // returnerer true om opprettelsen gikk bra

        } catch (SQLException e) {
            System.err.println("Feil ved opprettelse av bruker: " + e.getMessage());
            return false;
        }
    }

    // Oppdaterer PIN for en bruker i databasen
    public boolean oppdaterPin(String brukernavn, String nyPin) {
        String sql = "UPDATE kino.tblbruker SET b_pin = ? WHERE b_brukernavn = ?";

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String hash = HashUtil.hash(nyPin); // hash ny pin før lagring
            stmt.setString(1, hash);
            stmt.setString(2, brukernavn);
            return stmt.executeUpdate() > 0; // true om oppdatering skjedde

        } catch (SQLException e) {
            System.err.println("Feil ved oppdatering av PIN: " + e.getMessage());
            return false;
        }
    }
}
