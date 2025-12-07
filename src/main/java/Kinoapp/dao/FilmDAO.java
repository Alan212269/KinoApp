package kinoapp.dao;

import kinoapp.model.Film;
import kinoapp.util.DatabaseConnector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class FilmDAO {

    // Henter alle filmer fra databasen og returnerer som liste
    public List<Film> hentAlleFilmer() {
        List<Film> filmer = new ArrayList<>();

        String sql = "SELECT f_filmnr, f_filmnavn FROM kino.tblfilm";

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                // Henter filmnummer og navn fra resultatsettet
                int nr = rs.getInt("f_filmnr");
                String navn = rs.getString("f_filmnavn");
                filmer.add(new Film(nr, navn)); // legger til i listen
            }

        } catch (Exception e) {
            System.err.println("Feil ved henting av filmer: " + e.getMessage());
        }

        return filmer; // returnerer listen med filmer
    }
}
