package kinoapp.dao;

import kinoapp.util.DatabaseConnector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PlassDAO {

    // Legger til en plass koblet til en billett i databasen
    public boolean leggTilPlassTilBillett(int radnr, int setenr, int kinosalnr, String billettkode) {
        String sql = "INSERT INTO kino.tblplassbillett (pb_radnr, pb_setenr, pb_kinosalnr, pb_billettkode) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Setter inn verdier for rad, sete, kinosal og billettkode
            stmt.setInt(1, radnr);
            stmt.setInt(2, setenr);
            stmt.setInt(3, kinosalnr);
            stmt.setString(4, billettkode);

            stmt.executeUpdate(); // Utfører innsetting i databasen
            return true; // returnerer true om det gikk bra

        } catch (SQLException e) {
            System.err.println("Feil ved lagring av plass til billett: " + e.getMessage());
            return false; // false ved feil
        }
    }
}
