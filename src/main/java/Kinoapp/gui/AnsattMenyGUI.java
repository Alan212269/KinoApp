package kinoapp.gui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import kinoapp.dao.BillettDAO;
import kinoapp.dao.BrukerDAO;
import kinoapp.model.Billett;

import java.util.List;

public class AnsattMenyGUI extends Application {

    private String brukernavn;

    // Standard konstruktør med fallback brukernavn
    public AnsattMenyGUI() {
        this.brukernavn = "testansatt"; // fallback
    }

    // Konstruktør som tar inn brukernavn
    public AnsattMenyGUI(String brukernavn) {
        this.brukernavn = brukernavn;
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("Ansattmeny - " + brukernavn);

        // Opprett knapper for de ulike funksjonene
        Button visBilletterBtn = new Button("Vis alle billetter");
        Button slettBillettBtn = new Button("Slett billett");
        Button sokBillettBtn = new Button("Søk etter billettkode");
        Button visUbetalteBtn = new Button("Vis ubetalte billetter");
        Button visStatistikkBtn = new Button("Vis statistikk");
        Button endrePinBtn = new Button("Endre PIN-kode");
        Button loggUtBtn = new Button("Logg ut");

        // Sett knappene til å fylle bredden
        visBilletterBtn.setMaxWidth(Double.MAX_VALUE);
        slettBillettBtn.setMaxWidth(Double.MAX_VALUE);
        sokBillettBtn.setMaxWidth(Double.MAX_VALUE);
        visUbetalteBtn.setMaxWidth(Double.MAX_VALUE);
        visStatistikkBtn.setMaxWidth(Double.MAX_VALUE);
        endrePinBtn.setMaxWidth(Double.MAX_VALUE);
        loggUtBtn.setMaxWidth(Double.MAX_VALUE);

        BillettDAO billettDAO = new BillettDAO();
        BrukerDAO brukerDAO = new BrukerDAO();

        // Vis alle billetter i en dialog
        visBilletterBtn.setOnAction(e -> {
            List<Billett> billetter = billettDAO.hentAlleBilletter();
            if (billetter.isEmpty()) {
                visMelding("Billetter", "Ingen billetter funnet.");
            } else {
                StringBuilder sb = new StringBuilder();
                for (Billett b : billetter) {
                    sb.append(b.toString()).append("\n");
                }
                visMelding("Alle billetter", sb.toString());
            }
        });

        // Slett billett med bekreftelse
        slettBillettBtn.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Slett billett");
            dialog.setHeaderText(null);
            dialog.setContentText("Skriv inn billettkode som skal slettes:");

            dialog.showAndWait().ifPresent(kode -> {
                Alert bekreft = new Alert(Alert.AlertType.CONFIRMATION);
                bekreft.setTitle("Bekreft sletting");
                bekreft.setHeaderText(null);
                bekreft.setContentText("Er du sikker på at du vil slette billett " + kode + "?");

                bekreft.showAndWait().ifPresent(response -> {
                    if (response == ButtonType.OK) {
                        boolean slettet = billettDAO.slettBillett(kode);
                        if (slettet) {
                            visMelding("Sletting", "Billett slettet: " + kode);
                            // Loggføring kan legges til her om ønskelig
                        } else {
                            visMelding("Feil", "Kunne ikke slette billett. Sjekk om koden eksisterer.");
                        }
                    }
                });
            });
        });

        // Søk etter billettkode
        sokBillettBtn.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Søk billett");
            dialog.setHeaderText(null);
            dialog.setContentText("Skriv inn billettkode:");

            dialog.showAndWait().ifPresent(kode -> {
                Billett b = billettDAO.hentBillett(kode);
                if (b != null) {
                    visMelding("Billett funnet", b.toString());
                } else {
                    visMelding("Ikke funnet", "Fant ingen billett med kode: " + kode);
                }
            });
        });

        // Vis alle ubetalte billetter
        visUbetalteBtn.setOnAction(e -> {
            List<Billett> ubetalte = billettDAO.hentUbetalteBilletter();
            if (ubetalte.isEmpty()) {
                visMelding("Ubetalte billetter", "Ingen ubetalte billetter.");
            } else {
                StringBuilder sb = new StringBuilder();
                for (Billett b : ubetalte) {
                    sb.append(b.toString()).append("\n");
                }
                visMelding("Ubetalte billetter", sb.toString());
            }
        });

        // Vis statistikk i en dialog
        visStatistikkBtn.setOnAction(e -> {
            String statistikkTekst = billettDAO.hentStatistikkTekst();

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Statistikk");
            alert.setHeaderText(null);
            alert.setContentText(statistikkTekst);
            alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
            alert.showAndWait();
        });

        // Start bekreftelse for PIN-endring
        endrePinBtn.setOnAction(e -> bekreftOgEndrePin(stage));

        // Lukk vinduet for logg ut
        loggUtBtn.setOnAction(e -> stage.close());

        // Opprett layout og legg til knappene
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(20));
        layout.getChildren().addAll(
                visBilletterBtn,
                slettBillettBtn,
                sokBillettBtn,
                visUbetalteBtn,
                visStatistikkBtn,
                endrePinBtn,
                loggUtBtn
        );

        // Sett scenen og vis vinduet
        Scene scene = new Scene(layout, 300, 350);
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

    // Dialog for å skrive inn ny PIN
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

        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK) {
                return nyPinFelt.getText();
            }
            return null;
        });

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

    // Viser melding i en dialog
    private void visMelding(String tittel, String melding) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(tittel);
        alert.setHeaderText(null);
        alert.setContentText(melding);
        alert.showAndWait();
    }
}
