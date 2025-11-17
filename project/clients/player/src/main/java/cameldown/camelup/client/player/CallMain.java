package cameldown.camelup.client.player;

import cameldown.camelup.client.player.view.BeobachterMain;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * The `cameldown.camelup.clients.player.controller.CallMain` class serves as a launcher for the application.
 * <p>
 * It provides a main entry point that delegates to the main method in
 * {@link BeobachterMain}. This helps to provide independent
 * linkable .jar with full dependencies, running (constructing) as single class will exclude JavaFX components.
 */
public class CallMain{
    private static final Logger logger = LogManager.getLogger(CallMain.class);

    /**
     * The main method launches the application.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        logger.info("Load startup screen and setup FX runtime...");

        try {
            BeobachterMain.main(args);
            logger.info("Startup screen loaded successfully.");
        } catch (Exception e) {
            logger.error("Error while loading startup screen and setup FX runtime.");
        }
    }
}
