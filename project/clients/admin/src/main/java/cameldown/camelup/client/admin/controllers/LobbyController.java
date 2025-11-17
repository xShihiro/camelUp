package cameldown.camelup.client.admin.controllers;

import cameldown.camelup.client.admin.App;
import cameldown.camelup.client.admin.service.ClientsUpdateService;
import cameldown.camelup.client.admin.service.ListViewUpdater;
import cameldown.camelup.client.admin.utility.ErrorHandler;
import cameldown.camelup.server.application.Client;
import cameldown.camelup.server.application.ClientService;
import cameldown.camelup.server.application.IoC;
import cameldown.camelup.server.game.domain.Game;
import cameldown.camelup.server.game.domain.GamePhase;
import cameldown.camelup.server.game.domain.service.GameService;
import ch.qos.logback.core.encoder.EchoEncoder;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.function.Consumer;

public class LobbyController {
    private static final Logger LOGGER = LoggerFactory.getLogger(LobbyController.class);

    public final GameService gameService;
    public final ClientService clientService;
    private final ErrorHandler errorHandler;

    private ListViewUpdater<Game> gameLobbiesUpdater;
    private ListViewUpdater<Game> activeGamesUpdater;
    private ListViewUpdater<Client> clientsUpdater;

    @Setter
    private App mainApp;

    @FXML
    private ToggleGroup tabGroup;

    @FXML
    private VBox gameLobbiesContainer, runningGamesContainer;

    @FXML
    private Button closeGameLobbyButton, startGameLobbyButton, addPlayersToGameLobbyButton;

    @FXML
    private ListView<Game> gameLobbies;

    @FXML
    private Button pauseGameButton, resumeGameButton, endGameButton;

    @FXML
    private ListView<Game> activeGames;

    @FXML
    private ListView<Client> clients;


    public LobbyController() {
        var ioc = IoC.getInstance();
        this.gameService = ioc.gameService;
        this.clientService = ioc.clientService;
        this.errorHandler = new ErrorHandler(LOGGER);
    }

    @FXML
    private void initialize() {
        initializeServices();
        setupTabNavigation();
        setupEventHandlers();
        setupListViewCellFactories();
        setupButtonBindings();
    }

    private void initializeServices() {
        ClientsUpdateService updateService = new ClientsUpdateService(clientService, clients);
        updateService.setPeriod(Duration.millis(500));
        updateService.start();

        gameLobbiesUpdater = new ListViewUpdater<>(gameLobbies);
        activeGamesUpdater = new ListViewUpdater<>(activeGames);
        clientsUpdater = new ListViewUpdater<>(clients);

        clients.setFocusTraversable(false);
    }

    private void setupTabNavigation() {
        tabGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle == null) {
                tabGroup.selectToggle(oldToggle);
            } else {
                onSelectTabClick(newToggle.getUserData() != null && newToggle.getUserData().equals("LOBBIES"));
            }
        });

        tabGroup.getToggles().get(0).setUserData("LOBBIES");
        tabGroup.getToggles().get(1).setUserData("GAMES");
    }

    private void setupEventHandlers() {
        gameService.addEventHandler(GameService.EventType.PLAYER_JOINED_GAME, (Consumer<Game>) game ->
            Platform.runLater(() -> gameLobbiesUpdater.updateItemIfExists(game))
        );
        gameService.addEventHandler(GameService.EventType.PLAYER_LEFT_GAME, (Consumer<Game>) game ->
            Platform.runLater(() -> {
                gameLobbiesUpdater.updateItemIfExists(game);
                activeGamesUpdater.updateItemIfExists(game);
            })
        );
    }

    private void setupListViewCellFactories() {
        gameLobbies.setCellFactory(param -> new GameLobbiesListCell());
        activeGames.setCellFactory(param -> new RunningGamesListCell());
        clients.setCellFactory(param -> new ClientListCell());
    }

    private void setupButtonBindings() {
        configureButton(closeGameLobbyButton, gameLobbies);
        configureButton(pauseGameButton, activeGames);
        configureButton(resumeGameButton, activeGames);
        configureButton(endGameButton, activeGames);
        disableButtonWhenFinished(pauseGameButton);
        disableButtonWhenFinished(resumeGameButton);
        endGameButton.textProperty().bind(
            Bindings.createStringBinding(
                () -> {
                    Game selectedGame = activeGames.getSelectionModel().getSelectedItem();
                    return (selectedGame != null && selectedGame.getGamePhase() == GamePhase.FINISHED)
                        ? "Remove Game"
                        : "End Game";
                },
                activeGames.getSelectionModel().selectedItemProperty()
            )
        );        startGameLobbyButton.disableProperty().bind(Bindings.createBooleanBinding(() -> gameLobbiesUpdater.getItems().isEmpty() || gameLobbies.getSelectionModel().getSelectedItem() != null && gameLobbies.getSelectionModel().getSelectedItem().getPlayers().size() < 2, gameLobbies.getSelectionModel().selectedItemProperty()));
        BooleanBinding disableButtonBinding = Bindings.createBooleanBinding(
            () -> {
                if (clientsUpdater.getItems().isEmpty()) {
                    return true;
                }
                var selectedgame = gameLobbies.getSelectionModel().getSelectedItem();
                if (selectedgame == null) {
                    return true;
                }

                int maxPlayers = selectedgame.getConfig().getMaxPlayerCount();
                int currentPlayers = selectedgame.getPlayers().size();
                return maxPlayers - currentPlayers <= 0;
            },
            clientsUpdater.getItems(),
            gameLobbies.getSelectionModel().selectedItemProperty()
        );
        addPlayersToGameLobbyButton.disableProperty().bind(disableButtonBinding);
    }

    private void disableButtonWhenFinished(final Button pauseGameButton) {
        pauseGameButton.disableProperty().bind(
            Bindings.createBooleanBinding(
                () -> {
                    Game selectedGame = activeGames.getSelectionModel().getSelectedItem();
                    return selectedGame == null ||
                        selectedGame.getGamePhase() == GamePhase.FINISHED;
                },
                activeGames.getSelectionModel().selectedItemProperty()
            )
        );
    }

    private void configureButton(Button button, ListView<Game> listView) {
        button.disableProperty().bind(listView.getSelectionModel().selectedItemProperty().isNull());

        LOGGER.debug("Configure button: id={}", button.getId());
    }

    private void onSelectTabClick(boolean isLobby) {
        gameLobbiesContainer.setVisible(isLobby);
        gameLobbiesContainer.setManaged(isLobby);

        runningGamesContainer.setVisible(!isLobby);
        runningGamesContainer.setManaged(!isLobby);
    }

    @FXML
    private void onCreateGameLobbyClick() {
        LOGGER.debug("Create GameLobby Button clicked");
        try {
            mainApp.setupAndShowGameConfigPopup((gameName, config) -> {
                var newGame = gameService.createGame(config, gameName);
                gameLobbiesUpdater.addItem(newGame);
            });
        } catch (IOException e) {
            errorHandler.logAndShowErrorAlert("Opening Stage Error", e);
        }
    }

    @FXML
    private void onCloseGameLobbyClick() {
        LOGGER.debug("Close GameLobby Button clicked");
        executeGameAction(gameLobbies, game -> {
            gameService.cancelGameLobby(game.getId());
            gameLobbiesUpdater.removeItem(game);
        }, "Failed to close the game");
    }

    @FXML
    private void onStartGameLobbyClick() {
        LOGGER.debug("Start GameLobby Button clicked");

        executeGameAction(gameLobbies, game -> {
            mainApp.openAndAwaitPlayerOrderDialog(game, true).ifPresent(playerOrder -> {
                gameService.startGame(game.getId(), playerOrder);
                gameLobbiesUpdater.removeItem(game);
                activeGamesUpdater.addItem(game);
            });
        }, "Failed to start the game");
    }

    @FXML
    private void onPauseGameClick() {
        LOGGER.debug("Pause Game Button clicked");
        executeGameAction(activeGames, game -> {
            gameService.pauseGame(game.getId())
                .thenRun(() -> {
                    Platform.runLater(() -> {
                        activeGamesUpdater.updateItemIfExists(game);
                        LOGGER.debug("Pause Game Button clicked");
                    });
                });
        }, "Failed to pause the game");
    }

    @FXML
    private void onResumeGameClick() {
        LOGGER.debug("Resume Game Button clicked");
        executeGameAction(activeGames, game -> {
            gameService.resumeGame(game.getId());
            activeGamesUpdater.updateItemIfExists(game);
        }, "Failed to resume the game");
    }

    @FXML
    private void onEndGameClick() {
        LOGGER.debug("End Game Button clicked");

        try {
            var selectedGame = getSelectedGame(activeGames);
            if (selectedGame.getGamePhase() == GamePhase.FINISHED) {
                activeGamesUpdater.removeItem(selectedGame);
            } else  {
                mainApp.openAndAwaitPlayerOrderDialog(selectedGame, false).ifPresent(playerOrder -> {
                    gameService.cancelGame(selectedGame.getId(), playerOrder);
                    activeGamesUpdater.removeItem(selectedGame);
                });
            }
        } catch (Exception e) {
            errorHandler.logAndShowErrorAlert("Failed to end the game", e);
        }
    }

    @FXML
    private void onAddPlayersToLobbyClick() {
        LOGGER.debug("Add player(s) to lobby Button clicked");

        var selectedGame = gameLobbies.getSelectionModel().getSelectedItem();
        try {
            mainApp.setupAndShowAddPlayersToLobbyPopup(selectedGame);
        } catch (IOException e) {
            errorHandler.logAndShowErrorAlert("ERROR fxml setup", e);
        }
    }

    private Game getSelectedGame(final ListView<Game> listView) {
        var selectedGame = listView.getSelectionModel().getSelectedItem();
        if (selectedGame == null) {
            throw new IllegalArgumentException("No game selected");
        }
        return selectedGame;
    }

    private void executeGameAction(ListView<Game> listView, GameAction action, String errorMessage) {
        try {
            Game selectedGame = getSelectedGame(listView);
            action.execute(selectedGame);
        } catch (RuntimeException | IOException e) {
            errorHandler.logAndShowErrorAlert(errorMessage, e);
        }
    }

    @FunctionalInterface
    private interface GameAction {
        void execute(Game game) throws IOException;
    }
}
