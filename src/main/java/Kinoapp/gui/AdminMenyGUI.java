package kinoapp.gui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import kinoapp.dao.BrukerDAO;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;

public class AdminMenyGUI extends Application {

    private String brukernavn;

    // Standard konstruktør med fallback brukernavn
    public AdminMenyGUI() {
        this.brukernavn = "admin"; // fallback
    }

    // Konstruktør med spesifisert brukernavn
    public AdminMenyGUI(String brukernavn) {
        this.brukernavn = brukernavn;
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("Adminmeny - " + brukernavn);

        // Knapp for å opprette ny bruker
        Button opprettBrukerBtn = new Button("Opprett ny bruker");
        // Knapp for å vise logg over slettinger
        Button visSlettelogBtn = new Button("Vis slettelog");
        // Knapp for å endre PIN-kode
        Button endrePinBtn = new Button("Endre PIN-kode");
        // Knapp for å lukke vinduet (logg ut)
        Button loggUtBtn = new Button("Logg ut");

        // Sett knapper til å fylle tilgjengelig bredde
        opprettBrukerBtn.setMaxWidth(Double.MAX_VALUE);
        visSlettelogBtn.setMaxWidth(Double.MAX_VALUE);
        endrePinBtn.setMaxWidth(Double.MAX_VALUE);
        loggUtBtn.setMaxWidth(Double.MAX_VALUE);

        // Sett handlinger for knappene
        opprettBrukerBtn.setOnAction(e -> opprettBrukerDialog());
        visSlettelogBtn.setOnAction(e -> visSlettelog());
        endrePinBtn.setOnAction(e -> bekreftOgEndrePin(stage));
        loggUtBtn.setOnAction(e -> stage.close());

        // Opprett layout og legg til knappene
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(20));
        layout.getChildren().addAll(opprettBrukerBtn, visSlettelogBtn, endrePinBtn, loggUtBtn);

        // Sett scenen og vis vinduet
        Scene scene = new Scene(layout, 300, 220);
        stage.setScene(scene);
        stage.show();
    }

    // Dialog for å opprette ny bruker
    private void opprettBrukerDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Opprett ny bruker");

        Label brukernavnLabel = new Label("Brukernavn:");
        TextField brukernavnFelt = new TextField();

        Label pinLabel = new Label("PIN (4 siffer):");
        PasswordField pinFelt = new PasswordField();

        Label rolleLabel = new Label("Rolle (kunde, ansatt, admin):");
        TextField rolleFelt = new TextField();

        VBox dialogVbox = new VBox(10, brukernavnLabel, brukernavnFelt,
                pinLabel, pinFelt,
                rolleLabel, rolleFelt);
        dialogVbox.setPadding(new Insets(10));

        dialog.getDialogPane().setContent(dialogVbox);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // Håndterer når bruker trykker OK i dialogen
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                String brukernavn = brukernavnFelt.getText().trim();
                String pin = pinFelt.getText().trim();
                String rolle = rolleFelt.getText().trim().toLowerCase();

                // Enkel validering av input
                if (brukernavn.isEmpty() || !pin.matches("\\d{4}") ||
                        (!rolle.equals("kunde") && !rolle.equals("ansatt") && !rolle.equals("admin"))) {
                    visMelding("Feil", "Ugyldig input. Sjekk brukernavn, PIN (4 siffer) og rolle.");
                } else {
                    BrukerDAO brukerDAO = new BrukerDAO();
                    boolean ok = brukerDAO.opprettBruker(brukernavn, pin, rolle);
                    if (ok) {
                        visMelding("Suksess", "Bruker opprettet.");
                    } else {
                        visMelding("Feil", "Kunne ikke opprette bruker (kan være duplikat).");
                    }
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    // Viser loggfilen med slettinger
    private void visSlettelog() {
        File loggfil = new File("slettinger.dat");
        if (!loggfil.exists()) {
            visMelding("Slettelog", "Ingen slettinger er loggført ennå.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(loggfil))) {
            String linje;
            while ((linje = reader.readLine()) != null) {
                sb.append(linje).append("\n");
            }
        } catch (Exception e) {
            visMelding("Feil", "Kunne ikke lese loggfil: " + e.getMessage());
            return;
        }

        // Viser loggen i et tekstområde i en dialog
        TextArea tekstOmrade = new TextArea(sb.toString());
        tekstOmrade.setEditable(false);
        tekstOmrade.setWrapText(true);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Slettelog");
        alert.getDialogPane().setContent(tekstOmrade);
        alert.getDialogPane().setMinWidth(400);
        alert.getDialogPane().setMinHeight(300);
        alert.showAndWait();
    }

    // Bekrefter PIN-endring før dialog for ny PIN åpnes
    private void bekreftOgEndrePin(Stage ownerStage) {
        Alert bekreft = new Alert(Alert.AlertType.CONFIRMATION);
        bekreft.setTitle("Bekreft PIN-endring");
        bekreft.setHeaderText(null);
        bekreft.setContentText("Er du sikker på at du vil endre PIN-koden?");

        bekreft.initOwner(ownerStage);

        bekreft.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                visEndrePinDialog(ownerStage);
            }
        });
    }

    // Viser dialog for å skrive inn ny PIN
    private void visEndrePinDialog(Stage ownerStage) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Endre PIN");
        dialog.setHeaderText(null);
        dialog.initOwner(ownerStage);

        PasswordField nyPinFelt = new PasswordField();
        nyPinFelt.setPromptText("Ny PIN (4 sifre)");

        VBox vbox = new VBox(10, new Label("Skriv inn ny PIN (4 sifre):"), nyPinFelt);
        vbox.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(vbox);

        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // Håndterer resultatet fra dialogen
        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK) {
                return nyPinFelt.getText();
            }
            return null;
        });

        // Når ny PIN er skrevet inn og OK trykket
        dialog.showAndWait().ifPresent(nyPin -> {
            if (nyPin == null || !nyPin.matches("\\d{4}")) {
                visMelding("Feil", "PIN må være nøyaktig 4 sifre.");
                return;
            }

            BrukerDAO brukerDAO = new BrukerDAO();
            boolean oppdatert = brukerDAO.oppdaterPin(brukernavn, nyPin);
            if (oppdatert) {
                visMelding("Suksess", "PIN-koden er oppdatert.");
            } else {
                visMelding("Feil", "Kunne ikke oppdatere PIN.");
            }
        });
    }

    // Viser en informasjonsmelding til bruker
    private void visMelding(String tittel, String melding) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(tittel);
        alert.setHeaderText(null);
        alert.setContentText(melding);
        alert.showAndWait();
    }
}
