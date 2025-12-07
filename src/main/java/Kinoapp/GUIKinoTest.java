package kinoapp; // Husk å ha med riktig pakkedefinisjon!

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class GUIKinoTest extends Application {
    @Override
    public void start(Stage primaryStage) {
        // Oppretter en enkel label med tekst
        Label label = new Label("Velkommen til kino-appen!");

        // Legger labelen i en StackPane som rotnode
        StackPane root = new StackPane(label);

        // Oppretter en scene med root og fast størrelse
        Scene scene = new Scene(root, 300, 200);

        // Setter tittel på vinduet
        primaryStage.setTitle("Kino GUI");

        // Legger scenen til vinduet
        primaryStage.setScene(scene);

        // Viser vinduet
        primaryStage.show();
    }

    // Starter JavaFX applikasjonen
    public static void main(String[] args) {
        launch(args);
    }
}
