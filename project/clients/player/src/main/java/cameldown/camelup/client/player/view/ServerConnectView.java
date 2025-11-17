package cameldown.camelup.client.player.view;

import cameldown.camelup.client.player.controller.ServerConnectController;
import cameldown.camelup.client.player.controller.utils.UiUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;

/**
 * The ServerConnectView class creates the user interface for connecting to server
 */
public class ServerConnectView{
    private Stage primaryStage;
    private ServerConnectController controller;
    public static String playerUsername;

    /**
     * Constructs a 'ServerConnectView' with stage and controller.
     *
     * @param primaryStage main application stage.
     * @param controller   controller handling server connections.
     */
    public ServerConnectView(Stage primaryStage, ServerConnectController controller) {
        this.primaryStage = primaryStage;
        this.controller = controller;
    }

    /**
     * Create and return scene for server connection.
     *
     * @return the Scene object for the server connection gui.
     */
    public Scene getScene() {
        ImageView backgroundImage = new ImageView(new Image(getClass().getResource("/images/background_sahara_s.png").toExternalForm()));
        Rectangle2D screenBounds = Screen.getPrimary().getBounds();
        double screenWidth = screenBounds.getWidth();
        double screenHeight = screenBounds.getHeight();

        backgroundImage.setPreserveRatio(true);
        double scaleFactor = Math.max(screenWidth / backgroundImage.getImage().getWidth(), screenHeight / backgroundImage.getImage().getHeight());
        backgroundImage.setFitWidth(backgroundImage.getImage().getWidth() * scaleFactor);
        backgroundImage.setFitHeight(backgroundImage.getImage().getHeight() * scaleFactor);

        VBox container = new VBox(20);
        container.setAlignment(Pos.TOP_LEFT);
        container.setPadding(new Insets(20));
        container.setMaxWidth(400);
        container.setMaxHeight(300);
        container.setBackground(new Background(new BackgroundFill(Color.web("FEF8D6"), new CornerRadii(20), Insets.EMPTY)));

        Label titleLabel = new Label("Verbindung zum Spielserver");
        titleLabel.setStyle("-fx-font-size: 18px ;-fx-font-weight: bold; -fx-text-fill: #000000;");

        TextField ipTextField = new TextField("localhost");
        TextField portTextField = new TextField("62263");
        TextField usernameTextField = new TextField("");
        usernameTextField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && newValue.length() > 19) {
                usernameTextField.setText(oldValue);
            }
        });

        HBox ipFieldWithLabel = createInputField("Server IP:", "192.0.0.1 or URL", ipTextField);
        HBox portFieldWithLabel = createInputField("Server Port:", "8080", portTextField);
        HBox usernameFieldWithLabel = createInputField("Nickname:", "Manni Mustermann", usernameTextField);

        Button connectButton = new Button("Jetzt verbinden");
        connectButton.setMaxWidth(200);
        connectButton.setStyle("-fx-background-color: #E58540; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 15;");

        ipTextField.textProperty().addListener((observable, oldValue, newValue) -> updateButtonState(connectButton, ipTextField, portTextField, usernameTextField));
        portTextField.textProperty().addListener((observable, oldValue, newValue) -> updateButtonState(connectButton, ipTextField, portTextField, usernameTextField));
        usernameTextField.textProperty().addListener((observable, oldValue, newValue) -> updateButtonState(connectButton, ipTextField, portTextField, usernameTextField));

        container.getChildren().addAll(titleLabel, ipFieldWithLabel, portFieldWithLabel, usernameFieldWithLabel, connectButton);
        container.setAlignment(Pos.CENTER);

        connectButton.setOnAction(event -> {
            if (usernameTextField.getText().trim().isEmpty()) {
                showAlert("Fehlender Benutzername", "Die Länge des Spielernamens muss zwischen einem und 19 Zeichen lang sein.");
                return;
            }
            String ip = ipTextField.getText();
            String port = portTextField.getText();

            if (!isValidHost(ip)) {
                showAlert("Ungültige IP-Adresse oder Hostname", "Bitte geben Sie eine gültige IP-Adresse/Hostname ein.");
                return;
            }
            if (!isValidPort(port)) {
                showAlert("Ungültiger Port", "Der Port darf nur Zahlen enthalten und muss zwischen 1 und 65535 liegen.");
                return;
            }
            int portChecked = Integer.parseInt(port);
            connectButton.setDisable(true);
            playerUsername = usernameTextField.getText();
            connectButton.setText("Verbinde...");
            controller.connectToServer(ip, portChecked, message -> {
                UiUtil.runLater(() -> {
                    if (message.startsWith("Login erfolgreich")) {
                        System.out.println("Wechsle zur Lobby-Ansicht...");
                    } else {
                        connectButton.setDisable(false);
                        connectButton.setText("Erneut versuchen");
                        showAlert("Verbindung fehlgeschlagen", "Es konnte keine Verbindung hergestellt werden.");

                    }
                });
            });
            controller.registerPlayer(usernameTextField.getText());
        });

        StackPane stackPane = new StackPane(backgroundImage, container);
        stackPane.setAlignment(Pos.TOP_LEFT);
        StackPane.setMargin(container, new Insets(50, 0, 0, 50));

        Scene scene = new Scene(stackPane, screenWidth, screenHeight);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

        return scene;
    }

    /**
     * Creates an input field with a label.
     *
     * @param labelText  The text for the label.
     * @param promptText The prompt text for the text field.
     * @param textField  The text field to include.
     * @return HBox containing the label and text field.
     */
    private HBox createInputField(String labelText, String promptText, TextField textField) {
        HBox hBoxField = new HBox(10);
        hBoxField.setAlignment(Pos.CENTER_LEFT);
        hBoxField.setBackground(new Background(new BackgroundFill(Color.web("#E58540"), new CornerRadii(15), Insets.EMPTY)));
        hBoxField.setPadding(new Insets(10));

        Label label = new Label(labelText);
        label.setTextFill(Color.WHITE);
        label.setStyle("-fx-font-weight: bold;");

        textField.setPromptText(promptText);
        textField.setMaxWidth(200);
        textField.setStyle("-fx-background-radius: 15; -fx-border-radius: 15; -fx-background-color: #FFFFFF;");

        hBoxField.getChildren().addAll(label, textField);
        return hBoxField;
    }

    /**
     * Updates the state of the connect button based on input fields.
     *
     * @param connectButton     The button to enable or disable.
     * @param ipTextField       The text field for IP address.
     * @param portTextField     The text field for port number.
     * @param usernameTextField The text field for username.
     */
    private void updateButtonState(Button connectButton, TextField ipTextField, TextField portTextField, TextField usernameTextField) {
        boolean allFieldsFilled = !ipTextField.getText().isEmpty() && !portTextField.getText().isEmpty() && !usernameTextField.getText().isEmpty();
        connectButton.setDisable(!allFieldsFilled);
    }

    /**
     * Checks if the provided host is a valid IP address or hostname.
     * <p>
     * TODO: change regex expression
     *
     * @param host The host to validate.
     * @return True if valid, false otherwise.
     */
    private boolean isValidHost(String host) {
        String ipV4Pattern = "^(([0-9]|[1-9][0-9]|1[0-9][0-9]|2[0-4][0-9]|25[0-5])(\\.(?!$)|$)){4}$";
        String ipV6Pattern = "^([0-9a-fA-F]{1,4}:){7}[0-9a-fA-F]{1,4}$|^::1$|^([0-9a-fA-F]{1,4}:){1,7}:$";
        String domainPattern = "^(localhost|[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,})$";

        return host.matches(ipV4Pattern) || host.matches(ipV6Pattern) || host.matches(domainPattern);
    }

    /**
     * See above.
     *
     * @param port text field of port.
     * @return True if valid port.
     */
    private boolean isValidPort(String port) {
        try {
            int portNumber = Integer.parseInt(port);
            return portNumber >= 1 && portNumber <= 65535;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Displays an alert with the given title and message.
     *
     * @param title   The title of the alert.
     * @param message The message content of the alert.
     */
    public void showAlert(String title, String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
        stage.getIcons().add(new Image(getClass().getResource("/images/icons/dromedar_up.png").toExternalForm()));

        alert.show();
    }
}
