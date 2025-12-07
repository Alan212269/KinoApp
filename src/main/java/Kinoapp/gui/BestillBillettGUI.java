package kinoapp.gui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import kinoapp.dao.*;
import kinoapp.model.*;
import kinoapp.service.PlassService;

import java.util.List;

public class BestillBillettGUI extends Application {

    private String brukernavn;

    // Konstruktør med brukernavn
    public BestillBillettGUI(String brukernavn) {
        this.brukernavn = brukernavn;
    }

    // Default konstruktør for testing
    public BestillBillettGUI() {
        this.brukernavn = "testkunde";
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("Bestill billett");

        // GUI-komponenter for film, visning, rad og sete
        ComboBox<Film> filmComboBox = new ComboBox<>();
        ComboBox<Visning> visningComboBox = new ComboBox<>();
        TextField radFelt = new TextField();
        TextField seteFelt = new TextField();
        Button bestillBtn = new Button("Bestill");
        Label statusLabel = new Label();

        // DAO-objekter og service
        FilmDAO filmDAO = new FilmDAO();
        VisningDAO visningDAO = new VisningDAO();
        PlassService plassService = new PlassService();
        BillettDAO billettDAO = new BillettDAO();
        PlassDAO plassDAO = new PlassDAO();

        // Fyll filmDropdown med filmer fra DB
        List<Film> filmer = filmDAO.hentAlleFilmer();
        filmComboBox.getItems().addAll(filmer);

        // Når film velges, oppdater visningsDropdown med tilhørende visninger
        filmComboBox.setOnAction(e -> {
            Film valgtFilm = filmComboBox.getValue();
            if (valgtFilm != null) {
                visningComboBox.getItems().clear();
                List<Visning> visninger = visningDAO.hentAlleVisninger();
                for (Visning v : visninger) {
                    if (v.getFilmnr() == valgtFilm.getFilmnr()) {
                        visningComboBox.getItems().add(v);
                    }
                }
            }
        });

        // Handling for bestill-knappen
        bestillBtn.setOnAction(e -> {
            Visning valgtVisning = visningComboBox.getValue();
            int rad, sete;

            // Valider input for rad og sete
            try {
                rad = Integer.parseInt(radFelt.getText());
                sete = Integer.parseInt(seteFelt.getText());
            } catch (NumberFormatException ex) {
                statusLabel.setText("Rad og sete må være tall.");
                return;
            }

            // Sjekk at en visning er valgt
            if (valgtVisning == null) {
                statusLabel.setText("Velg en visning.");
                return;
            }

            // Hent ledige plasser for valgt visning og sal
            List<Plass> ledige = plassService.hentLedigePlasserForVisning(valgtVisning.getVisningnr(), valgtVisning.getKinosalnr());

            // Sjekk om plassen er ledig
            boolean erLedig = ledige.stream().anyMatch(p -> p.getRadnr() == rad && p.getSetenr() == sete);

            if (!erLedig) {
                statusLabel.setText("Plassen er opptatt.");
                return;
            }

            // Opprett billett (ubetalt)
            Billett billett = billettDAO.opprettBillett(valgtVisning.getVisningnr(), false);

            if (billett != null) {
                // Knytt plass til billett
                boolean ok = plassDAO.leggTilPlassTilBillett(rad, sete, valgtVisning.getKinosalnr(), billett.getBillettkode());
                if (ok) {
                    statusLabel.setText("Billett reservert. Kode: " + billett.getBillettkode());

                    // Spør om kunden vil betale nå
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                    alert.setTitle("Betaling");
                    alert.setHeaderText(null);
                    alert.setContentText("Vil du betale for billetten nå?");

                    alert.showAndWait().ifPresent(response -> {
                        if (response == ButtonType.OK) {
                            boolean betalt = billettDAO.betalBillett(billett.getBillettkode());
                            if (betalt) {
                                statusLabel.setText("Billett betalt! Kode: " + billett.getBillettkode());
                            } else {
                                statusLabel.setText("Betaling feilet.");
                            }
                        } else {
                            statusLabel.setText("Billetten er fortsatt ubetalt. Kode: " + billett.getBillettkode());
                        }
                    });

                } else {
                    statusLabel.setText("Feil ved tildeling av plass.");
                }
            } else {
                statusLabel.setText("Kunne ikke opprette billett.");
            }
        });

        // Sett opp layout
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(15));
        layout.getChildren().addAll(
                new Label("Velg film:"), filmComboBox,
                new Label("Velg visning:"), visningComboBox,
                new Label("Radnummer:"), radFelt,
                new Label("Setenummer:"), seteFelt,
                bestillBtn,
                statusLabel
        );

        // Vis vinduet
        stage.setScene(new Scene(layout, 350, 400));
        stage.show();
    }
}
