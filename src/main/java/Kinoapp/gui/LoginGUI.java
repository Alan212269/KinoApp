package kinoapp.gui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import kinoapp.dao.BrukerDAO;
import kinoapp.model.Bruker;

public class LoginGUI extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("Innlogging"); // Sett tittelen på vinduet

        TextField brukernavnFelt = new TextField(); // Inputfelt for brukernavn
        PasswordField pinFelt = new PasswordField(); // Inputfelt for PIN-kode
        Button loggInnBtn = new Button("Logg inn"); // Knapp for å logge inn
        Label status = new Label(); // Label for status- eller feilmeldinger

        // Når loggInn-knappen trykkes
        loggInnBtn.setOnAction(e -> {
            String brukernavn = brukernavnFelt.getText(); // Hent brukernavn
            String pin = pinFelt.getText(); // Hent PIN

            BrukerDAO brukerDAO = new BrukerDAO(); // DAO for brukeroperasjoner
            Bruker bruker = brukerDAO.loggInn(brukernavn, pin); // Forsøk innlogging

            if (bruker != null) { // Hvis bruker finnes og innlogging OK
                String rolle = bruker.getRolle();

                try {
                    // Velg riktig GUI basert på brukerrolle
                    switch (rolle) {
                        case "kunde" -> {
                            KundeMenyGUI.innloggetBrukernavn = bruker.getBrukernavn();
                            new KundeMenyGUI().start(new Stage());
                            stage.close(); // Lukk innloggingsvindu
                        }
                        case "ansatt" -> {
                            new AnsattMenyGUI(bruker.getBrukernavn()).start(new Stage());
                            stage.close();
                        }
                        case "admin" -> {
                            new AdminMenyGUI(bruker.getBrukernavn()).start(new Stage());
                            stage.close();
                        }
                        default -> status.setText("Ugyldig rolle: " + rolle);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    status.setText("Feil ved oppstart av GUI.");
                }

            } else {
                status.setText("Feil brukernavn eller PIN."); // Feilmelding ved feil innlogging
            }
        });

        // Bygg layout med elementer vertikalt med mellomrom
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(15));
        layout.getChildren().addAll(
                new Label("Brukernavn:"), brukernavnFelt,
                new Label("PIN:"), pinFelt,
                loggInnBtn,
                status
        );

        // Sett scenen og vis vinduet
        stage.setScene(new Scene(layout, 300, 200));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args); // Start JavaFX-applikasjonen
    }
}
