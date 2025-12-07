package kinoapp.dao;

import kinoapp.model.Visning;
import kinoapp.util.DatabaseConnector;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class VisningDAO {

    // Henter alle visninger fra databasen
    public List<Visning> hentAlleVisninger() {
        List<Visning> visninger = new ArrayList<>();

        String sql = "SELECT v_visningnr, v_filmnr, v_kinosalnr, v_dato, v_starttid, v_pris FROM kino.tblvisning";

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                // Leser ut data for hver visning
                int visningnr = rs.getInt("v_visningnr");
                int filmnr = rs.getInt("v_filmnr");
                int salnr = rs.getInt("v_kinosalnr");
                LocalDate dato = rs.getDate("v_dato").toLocalDate();
                LocalTime tid = rs.getTime("v_starttid").toLocalTime();
                double pris = rs.getDouble("v_pris");

                // Legger til visningen i listen
                visninger.add(new Visning(visningnr, filmnr, salnr, dato, tid, pris));
            }

        } catch (SQLException e) {
            System.err.println("Feil ved henting av visninger: " + e.getMessage());
        }

        return visninger; // Returnerer listen med visninger
    }
}
