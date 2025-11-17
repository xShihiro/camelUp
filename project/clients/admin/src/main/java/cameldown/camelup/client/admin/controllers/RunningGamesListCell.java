package cameldown.camelup.client.admin.controllers;

import cameldown.camelup.client.admin.App;
import cameldown.camelup.server.game.domain.Game;
import javafx.concurrent.ScheduledService;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.util.Duration;

import java.io.IOException;

/**
 * Custom JavaFX ListCell implementation for displaying running games in a ListView.
 */
public class RunningGamesListCell extends ListCell<Game> {

    private final FXMLLoader loader;

    private ScheduledService<Void> updateService;

    private Game currentGame;

    @FXML
    private Label gameId;

    @FXML
    private Label playerCount;

    @FXML
    private Label gameStatus;

    public RunningGamesListCell() {
        this.loader = new FXMLLoader(App.class.getResource("layout/game-running-cell.fxml"));
        this.loader.setController(this);
        loadFXML();

        initializeUpdateService();
    }

    /**
     * Loads the FXML layout for the cell.
     */
    private void loadFXML() {
        try {
            this.loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load cell FXML", e);
        }
    }


    /**
     * Initializes the ScheduledService to periodically update the game details.
     */
    private void initializeUpdateService() {
        updateService = new ScheduledService<>() {
            @Override
            protected Task<Void> createTask() {
                return new Task<>() {
                    @Override
                    protected Void call() {
                        if (currentGame != null) {
                            javafx.application.Platform.runLater(() -> updateGameDetails(currentGame));
                        }
                        return null;
                    }
                };
            }
        };
        updateService.setPeriod(Duration.millis(100));
        updateService.start();
    }

    /**
     * Updates the cell with game data.
     *
     * @param game the game object to display
     */
    private void updateGameDetails(Game game) {
        gameId.setText(String.format("# %02d", game.getId()));
        playerCount.setText(String.format("%d/%d", game.getPlayers().size(), game.getConfig().getMaxPlayerCount()));
        gameStatus.setText(game.getGamePhase().toString());
    }

    @Override
    protected void updateItem(Game game, boolean empty) {
        super.updateItem(game, empty);

        if (empty || game == null) {
            currentGame = null;

            setText(null);
            setGraphic(null);

            if (updateService.isRunning()) {
                updateService.cancel();
            }
        } else {
            currentGame = game;

            updateGameDetails(game);
            setGraphic(loader.getRoot());
        }
    }
}
