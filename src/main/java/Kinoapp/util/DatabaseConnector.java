package kinoapp.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnector {

    // URL til PostgreSQL-databasen
    private static final String URL = "jdbc:postgresql://localhost:5432/kino";
    // Databasebruker
    private static final String USER = "Case";
    // Passord for databasebruker
    private static final String PASSWORD = "Esac";

    // Metode for å opprette og returnere en databaseforbindelse
    public static Connection connect() {
        try {
            // Forsøker å koble til databasen med angitte parametere
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            // Skriver ut feilmelding ved feil i tilkobling
            System.err.println("Feil ved tilkobling til databasen: " + e.getMessage());
            return null; // Returnerer null hvis tilkobling feiler
        }
    }
}
