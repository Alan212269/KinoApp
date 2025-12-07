package kinoapp.model;

public class Film {
    private int filmnr;       // Unikt filmnummer/ID
    private String filmnavn;  // Navnet på filmen

    // Konstruktør som setter filmnummer og filmnavn
    public Film(int filmnr, String filmnavn) {
        this.filmnr = filmnr;
        this.filmnavn = filmnavn;
    }

    // Hent filmnummer
    public int getFilmnr() {
        return filmnr;
    }

    // Hent filmnavn
    public String getFilmnavn() {
        return filmnavn;
    }

    // Returner filminformasjon som tekst
    @Override
    public String toString() {
        return "Film #" + filmnr + ": " + filmnavn;
    }
}
