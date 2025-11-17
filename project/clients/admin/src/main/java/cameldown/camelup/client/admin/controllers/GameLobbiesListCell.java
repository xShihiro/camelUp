package cameldown.camelup.client.admin.controllers;

import cameldown.camelup.client.admin.App;
import cameldown.camelup.server.game.domain.Game;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;

import java.io.IOException;

/**
 * Custom JavaFX ListCell implementation for displaying running games in a listView.
 */
public class GameLobbiesListCell extends ListCell<Game> {

    private final FXMLLoader loader;

    @FXML
    private Label gameName;

    @FXML
    private Label gameId;

    @FXML
    private Label playerCount;

    public GameLobbiesListCell() {
        this.loader = new FXMLLoader(App.class.getResource("layout/game-lobby-cell.fxml"));
        this.loader.setController(this);
        loadFXML();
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
     * Updates the cell with game data.
     *
     * @param game the game object to display
     */
    public void updateGameDetails(Game game) {
        gameId.setText("# " + String.format("%02d", game.getId()));
        gameName.setText(game.getName());
        playerCount.setText(
            String.format("%d/%d",
                game.getPlayers().size(),
                game.getConfig().getMaxPlayerCount())
        );
    }

    @Override
    protected void updateItem(Game game, boolean empty) {
        super.updateItem(game, empty);

        if (empty || game == null) {
            setText(null);
            setGraphic(null);
        } else {
            updateGameDetails(game);
            setGraphic(loader.getRoot());
        }
    }

}
