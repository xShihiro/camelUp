package cameldown.camelup.client.player.view;

import cameldown.camelup.client.player.controller.ServerConnectController;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * The BeobachterMain class is the entry point of the application.
 * <p>
 * It setss up the initial start screen and then transitions to the server connection view.
 */
public class BeobachterMain extends Application{

    /**
     * The main method launches the JavaFX application.
     *
     * @param args cmd-line arguments.
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Starts the JavaFX application.
     *
     * @param primaryStage The primary stage for this application.
     */
    @Override
    public void start(Stage primaryStage) {

        Image icon = new Image(getClass().getResource("/images/icons/dromedar_up.png").toExternalForm());
        primaryStage.getIcons().add(icon);

        StartScreen startScreen = new StartScreen();
        primaryStage.setScene(startScreen.getScene(primaryStage));
        primaryStage.setTitle("Starting...");
        primaryStage.show();

        PauseTransition pause = new PauseTransition(Duration.seconds(2));
        pause.setOnFinished(event -> {
            ServerConnectController controller = ServerConnectController.getInstance(primaryStage);
            ServerConnectView serverConnectView = new ServerConnectView(primaryStage, controller);
            primaryStage.setScene(serverConnectView.getScene());
            primaryStage.setTitle("Serververbindung");
        });
        pause.play();
    }
}