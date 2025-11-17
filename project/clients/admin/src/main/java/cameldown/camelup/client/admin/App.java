package cameldown.camelup.client.admin;

import cameldown.camelup.client.admin.controllers.*;
import cameldown.camelup.server.application.IoC;
import cameldown.camelup.server.game.domain.Game;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class App extends Application {
    private static final String CSS_RESOURCE = "styles/main.css";

    private Stage primaryStage;

    public static void main(String[] args) {
        launch(); // start Admin GUI
    }

    @Override
    public void start(Stage stage) throws IOException {
        this.primaryStage = stage;

        setupAndShowPortScene();
    }

    private void setupAndShowPortScene() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("layout/port-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 400, 300);
        scene.getStylesheets().add(Objects.requireNonNull(App.class.getResource(CSS_RESOURCE)).toExternalForm());

        PortController controller = fxmlLoader.getController();
        controller.setMainApp(this);

        primaryStage.setResizable(false);
        primaryStage.setTitle("CamelUp Admin");
        primaryStage.setScene(scene);
        primaryStage.show();
        primaryStage.getIcons().add(new Image("/cameldown/camelup/client/admin/assets/icon.png"));

    }

    public void setupAndShowLobbyScene() throws IOException {
        registerServerStopOnClose();

        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("layout/lobby-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 800, 700);
        scene.getStylesheets().add(Objects.requireNonNull(App.class.getResource(CSS_RESOURCE)).toExternalForm());

        LobbyController controller = fxmlLoader.getController();
        controller.setMainApp(this);

        primaryStage.setResizable(true);
        primaryStage.setScene(scene);
    }

    public void setupAndShowGameConfigPopup(GameConfigCallback callback) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("layout/game-config-view.fxml"));

        GameConfigController gameConfigController = new GameConfigController(callback);
        fxmlLoader.setController(gameConfigController);

        Scene scene = new Scene(fxmlLoader.load());
        scene.getStylesheets().add(Objects.requireNonNull(App.class.getResource(CSS_RESOURCE)).toExternalForm());

        Stage popupStage = new Stage();
        popupStage.setTitle("Game Configuration");
        popupStage.initOwner(primaryStage);
        popupStage.initModality(Modality.WINDOW_MODAL);
        popupStage.setScene(scene);
        popupStage.showAndWait();
    }

    public void setupAndShowAddPlayersToLobbyPopup(Game selectedGame) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("layout/add-players-to-lobby-view.fxml"));

        AddPlayersController addPlayersController = new AddPlayersController(selectedGame);
        fxmlLoader.setController(addPlayersController);

        Scene scene = new Scene(fxmlLoader.load());
        scene.getStylesheets().add(Objects.requireNonNull(App.class.getResource(CSS_RESOURCE)).toExternalForm());

        Stage popupStage = new Stage();
        popupStage.setResizable(false);
        popupStage.setTitle("Game Configuration");
        popupStage.initOwner(primaryStage);
        popupStage.initModality(Modality.WINDOW_MODAL);
        popupStage.setScene(scene);
        popupStage.showAndWait();
    }

    public Optional<List<Integer>> openAndAwaitPlayerOrderDialog(Game game, boolean allowRandomize) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("layout/player-order-dialog.fxml"));

        PlayerOrderController controller = new PlayerOrderController(game, allowRandomize);
        fxmlLoader.setController(controller);

        Scene scene = new Scene(fxmlLoader.load());
        scene.getStylesheets().add(Objects.requireNonNull(App.class.getResource(CSS_RESOURCE)).toExternalForm());

        Stage dialogStage = new Stage();
        dialogStage.setTitle("Player Order");
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.initOwner(primaryStage);
        dialogStage.setScene(scene);
        dialogStage.showAndWait();

        return controller.getPlayerOrder();
    }

    private void registerServerStopOnClose() {
        primaryStage.setOnCloseRequest(event -> {
            event.consume();

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation");
            alert.setHeaderText("Möchten Sie den Server und Admin-Client wirklich beenden?");

            alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);
            alert.getDialogPane().getStylesheets().add(Objects.requireNonNull(App.class.getResource("styles/main.css")).toExternalForm());

            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.YES) {
                    IoC.getInstance().server.stop();
                    primaryStage.close();
                }
            });
        });
    }

    @Override
    public void stop() {
        System.exit(0);
    }
}
