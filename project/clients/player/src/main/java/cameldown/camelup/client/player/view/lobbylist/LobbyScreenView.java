package cameldown.camelup.client.player.view.lobbylist;

import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.beans.value.ChangeListener;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Callback;
import javafx.util.Duration;
import cameldown.camelup.client.player.model.Game;
import cameldown.camelup.client.player.model.Lobby;
import cameldown.camelup.client.player.model.enums.GamePhase;
import cameldown.camelup.client.player.view.lobbylist.components.PausedGameView;
import cameldown.camelup.client.player.view.lobbylist.components.RankingView;
import cameldown.camelup.client.player.view.lobbylist.components.RunningGameView;
import cameldown.camelup.client.player.view.lobbylist.components.StartingGameView;

/**
 * The LobbyScreenView class creates the user interface for displaying
 * available game lobbies. Users can select a lobby to view more details
 * or join a game.
 */
public class LobbyScreenView{

    private Lobby model;
    private ListView<Game> gamesView;
    private HBox containerBox = new HBox(20);
    private RankingView containerRanking = new RankingView();
    private RunningGameView containerRunningGame = new RunningGameView();
    private StartingGameView containerStartingGame = new StartingGameView();
    private PausedGameView containerPausedGame = new PausedGameView();
    private Stage primaryStage;

    /**
     * Constructs a LobbyScreenView with the given lobby model and primary stage.
     *
     * @param model        lobby model containing game data.
     * @param primaryStage primary stage of the application.
     */
    public LobbyScreenView(Lobby model, Stage primaryStage) {
        this.model = model;
        this.gamesView = new ListView<Game>(this.model.games);
        this.primaryStage = primaryStage;

        initializeView();
        initializeGameSelectionListener();
    }

    /**
     * Initializes the main view components.
     */
    private void initializeView() {
        this.gamesView.setPlaceholder(createEmptyLobbyPlaceholder());
        this.gamesView.setStyle("-fx-background-color: transparent;");
        this.gamesView.setCellFactory(new Callback<>(){
            @Override
            public ListCell<Game> call(ListView<Game> gameListView) {
                return new GameCell();
            }
        });
    }

    /**
     * Adds a listener to handle game selection changes.
     */
    private void initializeGameSelectionListener() {
        ChangeListener<GamePhase> stateChangeListener = (observable, oldPhase, newPhase) ->
                gamesView.getSelectionModel().select(null);

        gamesView.getSelectionModel().selectedItemProperty().addListener((ov, old_val, new_val) -> {
            if (old_val != null) {
                old_val.getStateProperty().removeListener(stateChangeListener);
            }
            if (new_val != null) {
                new_val.getStateProperty().addListener(stateChangeListener);
                showGame(new_val);
            } else {
                clearRightSideContainer();
            }
        });
    }

    /**
     * Clears the right side container in the UI.
     */
    private void clearRightSideContainer() {
        ObservableList<Node> children = containerBox.getChildren();
        if (children.size() == 2) {
            children.remove(1);
        }
    }

    /**
     * Creates a placeholder view when no lobbies are available.
     * It shows a rotating camel image and a message.
     *
     * @return VBox containing the placeholder content.
     */
    private VBox createEmptyLobbyPlaceholder() {
        Image emptyLobbyImage = new Image(getClass().getResource("/images/fieldIcons/camel.png").toExternalForm());
        ImageView imageView = new ImageView(emptyLobbyImage);
        imageView.setFitHeight(100);
        imageView.setFitWidth(100);
        imageView.setPreserveRatio(true);

        TranslateTransition translateUp = new TranslateTransition(Duration.seconds(0.5), imageView);
        translateUp.setByY(-50);
        translateUp.setCycleCount(1);
        translateUp.setAutoReverse(false);

        TranslateTransition translateDown = new TranslateTransition(Duration.seconds(0.5), imageView);
        translateDown.setByY(50);
        translateDown.setCycleCount(1);
        translateDown.setAutoReverse(false);

        RotateTransition rotateTransition = new RotateTransition(Duration.seconds(1), imageView);
        rotateTransition.setByAngle(360);
        rotateTransition.setCycleCount(1);
        rotateTransition.setInterpolator(Interpolator.EASE_IN);

        SequentialTransition flipJumpTransition = new SequentialTransition(translateUp, rotateTransition, translateDown);
        flipJumpTransition.setCycleCount(SequentialTransition.INDEFINITE);
        flipJumpTransition.play();

        Label emptyLobbyLabel = new Label("Es sind momentan keine Lobbys verfügbar.");
        emptyLobbyLabel.setWrapText(true);
        emptyLobbyLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #333333; -fx-font-weight: bold;");
        emptyLobbyLabel.setAlignment(Pos.CENTER);

        VBox emptyPlaceholder = new VBox(10, imageView, emptyLobbyLabel);
        emptyPlaceholder.setMaxWidth(600);
        emptyPlaceholder.setAlignment(Pos.CENTER);
        emptyPlaceholder.setPadding(new Insets(20));
        return emptyPlaceholder;
    }


    private void showGame(Game new_val) {
        switch (new_val.getStatus()) {
            case FINISHED -> showRanking(new_val);
            case PLAYING -> showRunningGame(new_val);
            case CREATED -> showStartingGame(new_val);
            case PAUSED -> showPausedGame(new_val);
            case VISUALIZING -> showRunningGame(new_val);
        }
    }

    private void showRanking(Game game) {
        updateRightSideContainer(containerRanking);
        containerRanking.updateGame(game);
    }

    private void showRunningGame(Game game) {
        updateRightSideContainer(containerRunningGame);
        containerRunningGame.initRunningGame(game, model, primaryStage);
    }

    private void showPausedGame(Game game) {
        updateRightSideContainer(containerPausedGame);
        containerPausedGame.initRunningGame(game, model, primaryStage);
    }

    private void showStartingGame(Game game) {
        updateRightSideContainer(containerStartingGame);
        containerStartingGame.updateGame(game, model, primaryStage);
    }

    private void updateRightSideContainer(Node newNode) {
        ObservableList<Node> children = containerBox.getChildren();
        if (children.size() == 1) {
            children.add(newNode);
        } else {
            if (!children.contains(newNode)) {
                children.remove(1);
                children.add(newNode);
            }
        }
    }


    public Scene getScene(Stage stage) {
        if (containerBox.getChildren().isEmpty()) {
            VBox container = createMainContainer();
            containerBox.getChildren().addAll(container);
        }

        ImageView backgroundImage = new ImageView(new Image(getClass().getResource("/images/background_sahara_s.png").toExternalForm()));
        Rectangle2D screenBounds = Screen.getPrimary().getBounds();
        double screenWidth = screenBounds.getWidth();
        double screenHeight = screenBounds.getHeight();

        backgroundImage.setPreserveRatio(true);
        double scaleFactor = Math.max(screenWidth / backgroundImage.getImage().getWidth(), screenHeight / backgroundImage.getImage().getHeight());
        backgroundImage.setFitWidth(backgroundImage.getImage().getWidth() * scaleFactor);
        backgroundImage.setFitHeight(backgroundImage.getImage().getHeight() * scaleFactor);

        containerBox.setAlignment(Pos.TOP_LEFT);
        containerBox.setPadding(new Insets(40));
        containerBox.setMaxWidth(1200);
        containerBox.setMaxHeight(900);

        StackPane stackPane = new StackPane(backgroundImage, containerBox);
        stackPane.setAlignment(Pos.TOP_LEFT);
        StackPane.setMargin(containerBox, new Insets(0, 0, 0, 0));

        Scene scene = new Scene(stackPane, screenWidth, screenHeight);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

        return scene;
    }

    private VBox createMainContainer() {
        VBox container = new VBox(20);
        container.setAlignment(Pos.TOP_LEFT);
        container.setPadding(new Insets(20));
        container.setMaxWidth(600);
        container.setPrefWidth(550);
        container.setMaxHeight(890);
        container.setBackground(new Background(new BackgroundFill(Color.web("FEF8D6"), new CornerRadii(20), Insets.EMPTY)));

        HBox title = createTitleRow();
        container.getChildren().addAll(title, gamesView);
        return container;
    }

    private HBox createTitleRow() {
        HBox title = new HBox(20);
        Label titleLobbyID = new Label("Lobby-ID");
        HBox.setHgrow(titleLobbyID, Priority.ALWAYS);
        titleLobbyID.setMaxWidth(Double.MAX_VALUE);
        titleLobbyID.setAlignment(Pos.CENTER);
        titleLobbyID.setStyle("-fx-font-size: 20px ;-fx-font-weight: bold; -fx-text-fill: #000000;");
        Label titleLobbyName = new Label("Lobby-Name");
        HBox.setHgrow(titleLobbyName, Priority.ALWAYS);
        titleLobbyName.setMaxWidth(Double.MAX_VALUE);
        titleLobbyName.setAlignment(Pos.CENTER);
        titleLobbyName.setStyle("-fx-font-size: 20px ;-fx-font-weight: bold; -fx-text-fill: #000000;");
        Label titleState = new Label("Lobby-Status");
        HBox.setHgrow(titleState, Priority.ALWAYS);
        titleState.setMaxWidth(Double.MAX_VALUE);
        titleState.setAlignment(Pos.CENTER);
        titleState.setStyle("-fx-font-size: 20px ;-fx-font-weight: bold; -fx-text-fill: #000000;");
        title.getChildren().addAll(titleLobbyID, titleLobbyName, titleState);
        return title;
    }


    public class GameCell extends ListCell<Game>{
        public GameCell() {
            this.setStyle("-fx-background-color: transparent;");
        }

        @Override
        public void updateItem(Game item, boolean empty) {
            super.updateItem(item, empty);
            if (item != null) {
                HBox gameListItem = new HBox(20);
                gameListItem.setPrefHeight(30);
                if (this.isSelected()) {
                    gameListItem.setBackground(new Background(new BackgroundFill(Color.web("623718"), new CornerRadii(10), Insets.EMPTY)));
                } else {
                    gameListItem.setBackground(new Background(new BackgroundFill(Color.web("E58540"), new CornerRadii(10), Insets.EMPTY)));
                }
                Label lobbyID = new Label(Integer.toString(item.id));
                HBox.setHgrow(lobbyID, Priority.ALWAYS);
                lobbyID.setMaxWidth(Double.MAX_VALUE);
                lobbyID.setAlignment(Pos.CENTER);
                lobbyID.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #FFFFFF;");
                Label lobbyName = new Label(item.lobbyName);
                HBox.setHgrow(lobbyName, Priority.ALWAYS);
                lobbyName.setMaxWidth(Double.MAX_VALUE);
                lobbyName.setAlignment(Pos.CENTER);
                lobbyName.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #FFFFFF;");
                Label state = new Label();
                HBox.setHgrow(state, Priority.ALWAYS);
                state.setMaxWidth(Double.MAX_VALUE);
                state.setAlignment(Pos.CENTER);
                state.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #FFFFFF;");
                state.textProperty().bind(item.getGermanTranslationStateProperty());
                gameListItem.getChildren().addAll(lobbyID, lobbyName, state);
                gameListItem.getStyleClass().add("game-cell");

                setGraphic(gameListItem);
            }

        }
    }

    public void updateLobbyModel(Lobby model) {
        if(this.model == model){
            return;
        }
        this.model = model;
        refreshView();
    }

    public void refreshView() {
        if (model != null) {
            gamesView.setItems(model.games);
        } else {
            gamesView.setItems(null);
        }
    }

}
