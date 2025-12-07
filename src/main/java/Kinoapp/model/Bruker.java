package kinoapp.model;

public class Bruker {
    private String brukernavn; // Brukernavn for brukeren
    private String rolle;      // Rolle til brukeren, f.eks kunde, ansatt, admin

    // Konstruktør som initialiserer brukernavn og rolle
    public Bruker(String brukernavn, String rolle) {
        this.brukernavn = brukernavn;
        this.rolle = rolle;
    }

    // Hent brukernavn
    public String getBrukernavn() {
        return brukernavn;
    }

    // Hent rolle
    public String getRolle() {
        return rolle;
    }

    // Returner brukernavn og rolle som en lesbar tekst
    @Override
    public String toString() {
        return brukernavn + " (" + rolle + ")";
    }
}
