package cameldown.camelup.client.player.network;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.function.Consumer;

/**
 * Implements the login functionality of the observer-client to the server.
 * Handles the player registration details and processing the response.
 */
public class ServerLoginService{
    private static final Logger logger = LogManager.getLogger(ServerLoginService.class);
    private final NetworkService networkService;

    /**
     * Construction of the ServerLoginService with the main NetworkService used during login.
     *
     * @param networkService instance of NetworkService used for observer communication
     */
    public ServerLoginService(NetworkService networkService) {
        this.networkService = networkService;
    }

    /**
     * Attempting server login by connection to ip:port.
     *
     * @param ip   server ip address
     * @param port server port number
     */
    public void login(String ip, int port, Consumer<String> onLoginResult) {
        if (!networkService.connect(ip, port)) {
            onLoginResult.accept("Verbindungsfehler! Server war nicht erreichbar!");
            return;
        }
        try {
            networkService.setOnPacketReceived(response -> {
                boolean success = response.has("success") && response.get("success").getAsBoolean();
                String message = success ? "Login erfolgreich!" : "Login fehlgeschlagen: " + response.get("error").getAsString();
                onLoginResult.accept(message);
            });
        } catch (Exception e) {
            logger.error("Login failed due to unexpected error: {}", e.getMessage());
            onLoginResult.accept("Ein Fehler ist aufgetreten.");
        }
    }
}
