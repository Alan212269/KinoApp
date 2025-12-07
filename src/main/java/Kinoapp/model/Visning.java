package kinoapp.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Visning {
    private int visningnr;    // Unikt nummer for visningen
    private int filmnr;       // Filmnummer som vises
    private int kinosalnr;    // Kinosalnummer hvor visningen skjer
    private LocalDate dato;   // Dato for visningen
    private LocalTime starttid; // Starttidspunkt for visningen
    private double pris;      // Pris for billetten til visningen

    // Konstruktør som setter alle felt
    public Visning(int visningnr, int filmnr, int kinosalnr, LocalDate dato, LocalTime starttid, double pris) {
        this.visningnr = visningnr;
        this.filmnr = filmnr;
        this.kinosalnr = kinosalnr;
        this.dato = dato;
        this.starttid = starttid;
        this.pris = pris;
    }

    // Hent visningsnummer
    public int getVisningnr() {
        return visningnr;
    }

    // Hent filmnummer
    public int getFilmnr() {
        return filmnr;
    }

    // Hent kinosalnummer
    public int getKinosalnr() {
        return kinosalnr;
    }

    // Hent dato for visningen
    public LocalDate getDato() {
        return dato;
    }

    // Hent starttidspunkt
    public LocalTime getStarttid() {
        return starttid;
    }

    // Hent pris for billetten
    public double getPris() {
        return pris;
    }

    // Returner visningsinformasjon som tekst
    @Override
    public String toString() {
        return "Visning #" + visningnr + ": Film " + filmnr + " i sal " + kinosalnr + " den " + dato + " kl " + starttid + ", pris: " + pris + " kr";
    }
}
