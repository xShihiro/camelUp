package cameldown.camelup.client.admin.controllers;

import cameldown.camelup.client.admin.App;
import cameldown.camelup.server.application.Client;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;

import java.io.IOException;

/**
 * Custom JavaFX ListCell implementation for displaying clients in a listView.
 */
public class ClientListCell extends ListCell<Client> {

    private final FXMLLoader loader;

    @FXML
    private Label playerName;

    public ClientListCell() {
        this.loader = new FXMLLoader(App.class.getResource("layout/client-cell.fxml"));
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

    @Override
    protected void updateItem(Client client, boolean empty) {
        super.updateItem(client, empty);

        if (empty || client == null) {
            setText(null);
            setGraphic(null);
        } else {
            playerName.setText(client.getName());
            setGraphic(loader.getRoot());
        }
    }
}
