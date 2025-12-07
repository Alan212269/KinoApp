package kinoapp.gui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import kinoapp.dao.BrukerDAO;

public class EndrePinGUI extends Application {

    private String brukernavn;

    // Konstruktør med brukernavn som parameter
    public EndrePinGUI(String brukernavn) {
        this.brukernavn = brukernavn;
    }

    // Standard konstruktør for testing
    public EndrePinGUI() {
        this.brukernavn = "testkunde";
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("Endre PIN-kode");

        PasswordField nyPinFelt = new PasswordField(); // Inputfelt for ny PIN
        Button endreBtn = new Button("Endre PIN");     // Knapp for å bekrefte endring
        Label statusLabel = new Label();                // Label for statusmelding

        // Handling når knappen trykkes
        endreBtn.setOnAction(e -> {
            String nyPin = nyPinFelt.getText();

            // Valider at PIN er nøyaktig 4 sifre
            if (nyPin.length() != 4 || !nyPin.matches("\\d{4}")) {
                statusLabel.setText("PIN må være nøyaktig 4 sifre.");
                return;
            }

            // Oppdater PIN i databasen
            BrukerDAO brukerDAO = new BrukerDAO();
            boolean oppdatert = brukerDAO.oppdaterPin(brukernavn, nyPin);

            // Gi tilbakemelding til bruker
            if (oppdatert) {
                statusLabel.setText("PIN-kode er oppdatert.");
            } else {
                statusLabel.setText("Feil ved oppdatering.");
            }
        });

        // Layout
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(15));
        layout.getChildren().addAll(
                new Label("Ny PIN (4 sifre):"),
                nyPinFelt,
                endreBtn,
                statusLabel
        );

        // Vis vinduet
        stage.setScene(new Scene(layout, 300, 200));
        stage.show();
    }
}
