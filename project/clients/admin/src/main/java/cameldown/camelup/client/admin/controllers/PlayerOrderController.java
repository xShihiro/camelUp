package cameldown.camelup.client.admin.controllers;

import cameldown.camelup.client.admin.service.PlayerOrderUpdateService;
import cameldown.camelup.server.game.domain.Game;
import cameldown.camelup.server.game.domain.Player;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.ScheduledService;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.stage.Stage;
import javafx.util.Duration;
import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class PlayerOrderController {

    private static final Logger LOGGER = LoggerFactory.getLogger(PlayerOrderController.class);
    private final ObservableList<Player> players = FXCollections.observableArrayList();
    private final Game currentGame;
    private final boolean allowRandomize;

    private PlayerOrderUpdateService playerOrderUpdateService;

    @FXML
    private ListView<Player> playerListView;
    @FXML
    private Button randomizeButton;
    @Getter
    private Optional<List<Integer>> playerOrder = Optional.empty();

    public PlayerOrderController(Game game, boolean allowRandomize) {
        this.allowRandomize = allowRandomize;
        if (game == null) {
            throw new IllegalArgumentException("Game must not be null");
        }
        currentGame = game;
    }

    @FXML
    public void initialize() {
        if (!allowRandomize) {
            randomizeButton.setDisable(true);
            randomizeButton.setManaged(false);
        }
        configurePlayerListView();
        initializeUpdateService();
        players.setAll(currentGame.getPlayers());
        playerListView.setItems(players);
    }

    /**
     * Configures the ListView to support drag-and-drop functionality.
     */
    private void configurePlayerListView() {
        playerListView.setCellFactory(e -> {
            ListCell<Player> cell = new ListCell<>() {

                @Override
                protected void updateItem(Player player, boolean empty) {
                    super.updateItem(player, empty);
                    setText(empty || player == null ? null : player.getName());
                }
            };

            configureDragAndDrop(cell);
            return cell;
        });
    }

    /**
     * Configures drag-and-drop handlers for the (Player)ListCell.
     */
    private void configureDragAndDrop(final ListCell<Player> cell) {
        cell.setOnDragDetected(event -> {
            if (!cell.isEmpty()) {
                Dragboard dragboard = cell.startDragAndDrop(TransferMode.MOVE);
                ClipboardContent content = new ClipboardContent();
                content.putString(Integer.toString(cell.getIndex()));
                dragboard.setContent(content);
                event.consume();
            }
        });

        cell.setOnDragOver(event -> {
            if (event.getGestureSource() != cell && event.getDragboard().hasString()) {
                event.acceptTransferModes(TransferMode.MOVE);
            }
            event.consume();
        });

        cell.setOnDragDropped(event -> {
            Dragboard dragboard = event.getDragboard();
            if (dragboard.hasString()) {
                int draggedIndex = Integer.parseInt(dragboard.getString());
                int dropIndex = cell.isEmpty() ? playerListView.getItems().size() : cell.getIndex();

                if (draggedIndex != dropIndex) {
                    Player draggedPlayer = playerListView.getItems().remove(draggedIndex);
                    playerListView.getItems().add(dropIndex, draggedPlayer);
                    LOGGER.debug("Player moved from index {} to {}", draggedIndex, dropIndex);
                }

                event.setDropCompleted(true);
            } else {
                event.setDropCompleted(false);
            }
        });
    }


    /**
     * Initializes the ScheduledService to periodically update the player list;
     */
    private void initializeUpdateService() {
        PlayerOrderUpdateService updateService = new PlayerOrderUpdateService(currentGame, playerListView);
        updateService.setPeriod(Duration.seconds(1));
        updateService.start();
        playerOrderUpdateService = updateService;
    }

    @FXML
    private void onRandomizeClick() {
        LOGGER.debug("Player order shuffled.");
        FXCollections.shuffle(players);
    }

    @FXML
    private void onConfirmClick() {
        playerOrder = Optional.of(players.stream().map(Player::getId).toList());
        LOGGER.info("Player order confirmed: {}", playerOrder.orElse(Collections.emptyList()));
        closeStage();
    }

    @FXML
    private void onCancelClick() {
        LOGGER.debug("Player order cancelled.");
        closeStage();
    }

    private void closeStage() {
        Stage stage = (Stage) playerListView.getScene().getWindow();
        playerOrderUpdateService.cancel();
        stage.close();
    }
}
