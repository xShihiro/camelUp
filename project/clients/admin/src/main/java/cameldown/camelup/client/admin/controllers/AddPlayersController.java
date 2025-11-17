package cameldown.camelup.client.admin.controllers;

import cameldown.camelup.client.admin.service.AddPlayersUpdateService;
import cameldown.camelup.client.admin.utility.ErrorHandler;
import cameldown.camelup.server.application.Client;
import cameldown.camelup.server.application.ClientService;
import cameldown.camelup.server.application.IoC;
import cameldown.camelup.server.game.domain.Game;
import cameldown.camelup.server.game.handler.lobby.LobbyAssignPacketSender;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.util.Duration;

import java.util.stream.Collectors;

public class AddPlayersController {

    public final LobbyAssignPacketSender lobbyAssignPacketSender;
    private final ErrorHandler errorHandler;
    private final Game selectedGame;
    private final ClientService clientService;
    private AddPlayersUpdateService addPlayersUpdateService;

    @FXML
    public Button addPlayersButton;
    @FXML
    public ListView<Client> clients;

    public AddPlayersController(Game game) {
        var ioc = IoC.getInstance();
        this.clientService = ioc.clientService;
        this.lobbyAssignPacketSender = ioc.lobbyAssignPacketSender;
        this.selectedGame = game;
        this.errorHandler = new ErrorHandler(this.getClass());
    }

    @FXML
    public void initialize() {
        initializeClientList();
        initializeUpdateService();
        setupWindowCloseHandler();
    }

    private void initializeClientList() {
        clients.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        clients.getItems().setAll(clientService.getPlayersNotInGame());
        clients.getSelectionModel().clearSelection();
    }

    private void setupWindowCloseHandler() {
        Platform.runLater(() -> {
            addPlayersButton.getScene().getWindow().setOnCloseRequest(event -> {
                addPlayersUpdateService.cancel();
            });
        });
    }

    private void initializeUpdateService() {
        AddPlayersUpdateService updateService = new AddPlayersUpdateService(clientService, clients);
        updateService.setPeriod(Duration.seconds(1));
        updateService.start();
        addPlayersUpdateService = updateService;
    }

    @FXML
    public void onConfirmSelection() {
        if (selectedGame == null) {
            errorHandler.logAndShowErrorAlert("Selection ERROR", "No game selected when trying to add players.");
            return;
        }

        var selectedClients = clients.getSelectionModel().getSelectedItems();

        if (selectedClients.isEmpty()) {
            errorHandler.logAndShowErrorAlert("Selection ERROR", "No players selected.");
            return;
        }

        try {
            var selectedClientIds = selectedClients.stream().map(Client::getId).collect(Collectors.toSet());
            lobbyAssignPacketSender.assignPlayersToGame(selectedGame.getId(), selectedClientIds);
            addPlayersButton.getScene().getWindow().hide();
        } catch (Exception e) {
            errorHandler.logAndShowErrorAlert("Assign ERROR", e);
        }
    }
}
