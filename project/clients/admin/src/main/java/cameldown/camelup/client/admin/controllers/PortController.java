package cameldown.camelup.client.admin.controllers;

import cameldown.camelup.client.admin.App;
import cameldown.camelup.client.admin.utility.ErrorHandler;
import cameldown.camelup.server.application.IoC;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

import static cameldown.camelup.interfacedefinition.Constants.DEFAULT_SERVER_PORT;

/**
 * Controller for handling server port view and logic.
 */
public class PortController {

    private static final Logger LOGGER = LoggerFactory.getLogger(PortController.class);
    private static final int MIN_PORT = 1;
    private static final int MAX_PORT = 65535;
    private final ErrorHandler errorHandler = new ErrorHandler(LOGGER);
    @FXML
    private TextField port;

    @FXML
    private Button startServer;

    @Setter
    private App mainApp;

    @FXML
    public void initialize() {
        port.setText(Integer.toString(DEFAULT_SERVER_PORT));
    }

    @FXML
    public void onStartServerClick() {
        startServer.setDisable(true);
        try {
            int port = validateAndParsePort(this.port.getText());
            startServerAndShowLobbyScreenAsync(port);
        } catch (IllegalArgumentException e) {
            handleError("Validation Error", e);
        }
    }

    /**
     * Validates and parses the port number from the given string.
     *
     * @param portText The port number as a string.
     * @return The port number as an integer.
     * @throws IllegalArgumentException if the port number is invalid.
     */
    private int validateAndParsePort(String portText) {
        try {
            var port = Integer.parseInt(portText);
            if (port < MIN_PORT || port > MAX_PORT) {
                throw new IllegalArgumentException("Port number '" + portText + "' must be between " + MIN_PORT + " and " + MAX_PORT);
            }
            return port;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Port number must be numeric");
        }
    }

    /**
     * Starts the server and shows the lobby screen asynchronously.
     *
     * @param port The port number.
     */
    private void startServerAndShowLobbyScreenAsync(int port) {
        new Thread(() -> {
            try {
                IoC.getInstance().server.start(port, this::showLobbyScreen);
            } catch (Exception e) {
                handleError("Server Error", e);
            }

        }).start();
    }

    /**
     * Handles an Error, by enabling the Button and showing and logging the error alert.
     *
     * @param title The title of the error.
     * @param e     The exception.
     */
    private void handleError(String title, Throwable e) {
        Platform.runLater(() -> startServer.setDisable(false));
        errorHandler.logAndShowErrorAlert(title, e);
    }

    /**
     * Callback for successful server start.
     * Shows the LobbyScreen.
     */
    private void showLobbyScreen() {
        Platform.runLater(() -> {
            try {
                mainApp.setupAndShowLobbyScene();
            } catch (IOException e) {
                handleError("Lobby Screen Error", e);
            }
        });
    }
}
