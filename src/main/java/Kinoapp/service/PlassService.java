package kinoapp.service;

import kinoapp.model.Plass;
import kinoapp.util.DatabaseConnector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PlassService {

    // Henter alle ledige plasser for en gitt visning og kinosal
    public List<Plass> hentLedigePlasserForVisning(int visningsnr, int kinosalnr) {
        List<Plass> ledige = new ArrayList<>();

        // SQL-spørring for å finne plasser som ikke er reservert for visningen
        String sql = """
                SELECT p_radnr, p_setenr, p_kinosalnr
                FROM kino.tblplass
                WHERE p_kinosalnr = ?
                AND NOT EXISTS (
                    SELECT 1 FROM kino.tblplassbillett pb
                    JOIN kino.tblbillett b ON pb.pb_billettkode = b.b_billettkode
                    WHERE pb.pb_radnr = tblplass.p_radnr
                    AND pb.pb_setenr = tblplass.p_setenr
                    AND pb.pb_kinosalnr = tblplass.p_kinosalnr
                    AND b.b_visningsnr = ?
                )
                ORDER BY p_radnr, p_setenr
                """;

        try (Connection conn = DatabaseConnector.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Setter parametere for kinosalnr og visningsnr
            stmt.setInt(1, kinosalnr);
            stmt.setInt(2, visningsnr);

            ResultSet rs = stmt.executeQuery();
            // Legger til hver ledige plass i lista
            while (rs.next()) {
                int rad = rs.getInt("p_radnr");
                int sete = rs.getInt("p_setenr");
                int sal = rs.getInt("p_kinosalnr");
                ledige.add(new Plass(rad, sete, sal));
            }

        } catch (Exception e) {
            System.err.println("Feil ved henting av ledige plasser: " + e.getMessage());
        }

        return ledige;
    }
}
