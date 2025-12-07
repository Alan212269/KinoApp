package kinoapp.model;

public class Plass {
    private int radnr;      // Radnummer i kinosalen
    private int setenr;     // Setenummer i raden
    private int kinosalnr;  // Nummer på kinosalen

    // Konstruktør som setter rad, sete og kinosalnummer
    public Plass(int radnr, int setenr, int kinosalnr) {
        this.radnr = radnr;
        this.setenr = setenr;
        this.kinosalnr = kinosalnr;
    }

    // Hent radnummer
    public int getRadnr() {
        return radnr;
    }

    // Hent setenummer
    public int getSetenr() {
        return setenr;
    }

    // Hent kinosalnummer
    public int getKinosalnr() {
        return kinosalnr;
    }

    // Returner plassbeskrivelse som tekst
    @Override
    public String toString() {
        return "Rad " + radnr + ", Sete " + setenr + " (Sal " + kinosalnr + ")";
    }
}
