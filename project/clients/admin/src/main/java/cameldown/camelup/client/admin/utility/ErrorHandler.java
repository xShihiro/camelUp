package cameldown.camelup.client.admin.utility;

import cameldown.camelup.client.admin.App;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

public class ErrorHandler {

    private final Logger logger;

    public ErrorHandler(Class<?> c) {
        this.logger = LoggerFactory.getLogger(c);
    }

    public ErrorHandler(Logger logger) {
        this.logger = logger;
    }

    /**
     * Logs an error and shows an error alert.
     *
     * @param title     The title of the error.
     * @param message   The error message.
     */
    public void logAndShowErrorAlert(String title, String message) {
        logger.error(title, message);
        showErrorAlert(title, message);
    }

    /**
     * Logs an error and shows an error alert.
     *
     * @param title The title of the error.
     * @param e    The exception.
     */
    public void logAndShowErrorAlert(String title, Throwable e) {
        logger.error(title, e);
        showErrorAlert(title, e.getMessage());
    }

    /**
     * Shows an error alert dialog.
     *
     * @param title   The title of the alert.
     * @param message The alert message.
     */
    public void showErrorAlert(String title, final String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(message);
            alert.getDialogPane().getStylesheets().add(Objects.requireNonNull(App.class.getResource("styles/main.css")).toExternalForm());
            alert.showAndWait();
        });
    }
}
