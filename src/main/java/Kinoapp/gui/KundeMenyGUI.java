package kinoapp.gui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import kinoapp.dao.BrukerDAO;

public class KundeMenyGUI extends Application {

    public static String innloggetBrukernavn = "testkunde";
    private String brukernavn;

    // Konstruktør som bruker globalt innlogget brukernavn
    public KundeMenyGUI() {
        this.brukernavn = innloggetBrukernavn;
    }

    // Konstruktør med spesifisert brukernavn
    public KundeMenyGUI(String brukernavn) {
        this.brukernavn = brukernavn;
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("Kundemeny - " + brukernavn);

        Button bestillBillettBtn = new Button("Bestill billett");
        Button endrePinBtn = new Button("Endre PIN");

        // Sett knappene til å fylle horisontalt
        bestillBillettBtn.setMaxWidth(Double.MAX_VALUE);
        endrePinBtn.setMaxWidth(Double.MAX_VALUE);

        // Åpner GUI for bestilling av billett
        bestillBillettBtn.setOnAction(e -> {
            try {
                BestillBillettGUI bestillBillettGUI = new BestillBillettGUI(brukernavn);
                bestillBillettGUI.start(new Stage());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // Kjør bekreftelse og endre PIN-dialog
        endrePinBtn.setOnAction(e -> bekreftOgEndrePin(stage));

        // Legg til knappene i vertikal layout med padding og spacing
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        layout.getChildren().addAll(bestillBillettBtn, endrePinBtn);

        // Sett scene og vis vinduet
        Scene scene = new Scene(layout, 300, 150);
        stage.setScene(scene);
        stage.show();
    }

    // Bekreftelse før PIN-endring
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

    // Dialog for å angi ny PIN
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

        // Hent verdi når OK trykkes
        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK) {
                return nyPinFelt.getText();
            }
            return null;
        });

        // Valider og oppdater PIN ved OK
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

    // Vis info-melding
    private void visMelding(String tittel, String melding) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(tittel);
        alert.setHeaderText(null);
        alert.setContentText(melding);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
