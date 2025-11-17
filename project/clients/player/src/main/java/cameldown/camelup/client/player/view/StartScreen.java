package cameldown.camelup.client.player.view;

import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * The StartScreen class creates the initial scene for the game,
 * displaying a bg image of a camel-up themed start screen.
 */
public class StartScreen{
    private static final Logger logger = LogManager.getLogger(StartScreen.class);

    /**
     * Creates and returns a JavaFX `Scene` with a background image.
     * The background image is loaded from the resources/images folder and adjusted
     * to fit the screen dimensions while preserving the aspect ratio.
     *
     * @param stage the main app stage.
     * @return A `Scene` object containing the background image.
     */
    public Scene getScene(Stage stage) {
        logger.info("Creating the start screen scene...");
        stage.setMaximized(true);
        stage.setResizable(false);
        ImageView backgroundImage = new ImageView(new Image(getClass().getResource("/images/camel_up_start.png").toExternalForm()));

        Rectangle2D screenBounds = Screen.getPrimary().getBounds();
        double screenWidth = screenBounds.getWidth();
        double screenHeight = screenBounds.getHeight();


        backgroundImage.setPreserveRatio(true);
        double scaleFactor = Math.max(screenWidth / backgroundImage.getImage().getWidth(), screenHeight / backgroundImage.getImage().getHeight());
        backgroundImage.setFitWidth(backgroundImage.getImage().getWidth() * scaleFactor);
        backgroundImage.setFitHeight(backgroundImage.getImage().getHeight() * scaleFactor);


        StackPane stackPane = new StackPane(backgroundImage);
        stackPane.setStyle("-fx-alignment: center;");
        Scene scene = new Scene(stackPane, screenWidth, screenHeight);

        logger.info("Start screen scene created successfully.");
        return scene;
    }
}
