package kinoapp.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class HashUtil {

    // Metode for å hashe en tekststreng ved hjelp av SHA-256
    public static String hash(String tekst) {
        if (tekst == null) return null; // Returner null hvis input er null

        try {
            // Hent SHA-256 algoritme instans
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            // Utfør hashing på tekstens byte-representasjon
            byte[] hash = md.digest(tekst.getBytes());
            StringBuilder hex = new StringBuilder();
            // Konverter byte-array til hexadesimal streng
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString(); // Returner hash som streng
        } catch (NoSuchAlgorithmException e) {
            // Skriver ut feilmelding dersom SHA-256 ikke støttes
            System.err.println("Feil ved hashing: " + e.getMessage());
            return null;
        }
    }

    // Metode for å sjekke om en input samsvarer med en lagret hash
    public static boolean sjekk(String input, String lagretHash) {
        String inputHash = hash(input); // Hasher input
        // Returner true hvis hashene stemmer overens og inputHash ikke er null
        return inputHash != null && inputHash.equals(lagretHash);
    }
}
