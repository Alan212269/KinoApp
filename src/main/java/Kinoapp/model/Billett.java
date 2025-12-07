package kinoapp.model;

public class Billett {
    private String billettkode; // Unik kode for billetten
    private int visningsnr;     // Visningsnummer tilknyttet billetten
    private boolean erBetalt;   // Status om billetten er betalt eller ikke

    // Konstruktør som setter alle feltene ved opprettelse
    public Billett(String billettkode, int visningsnr, boolean erBetalt) {
        this.billettkode = billettkode;
        this.visningsnr = visningsnr;
        this.erBetalt = erBetalt;
    }

    // Hent billettkode
    public String getBillettkode() {
        return billettkode;
    }

    // Hent visningsnummer
    public int getVisningsnr() {
        return visningsnr;
    }

    // Sjekk om billetten er betalt
    public boolean isErBetalt() {
        return erBetalt;
    }

    // Returner en lesbar tekstrepresentasjon av billetten
    @Override
    public String toString() {
        return "Billett [" + billettkode + "] - Visning: " + visningsnr + " - " + (erBetalt ? "Betalt" : "Ubetalt");
    }
}
