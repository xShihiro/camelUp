package cameldown.camelup.client.player.view.lobbylist.components;

import cameldown.camelup.client.player.controller.GameController;
import cameldown.camelup.client.player.controller.utils.UiUtil;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import cameldown.camelup.client.player.model.Game;
import cameldown.camelup.client.player.model.GamePlayer;
import cameldown.camelup.client.player.model.Lobby;
import cameldown.camelup.client.player.view.gamefield.GameView;

import java.util.Hashtable;

public class StartingGameView extends VBox{
    private ListView<GamePlayer> resultView;
    private Label playerAmount = new Label();
    private Hashtable<String, Label> settingsLabel = new Hashtable<>();
    private Stage primaryStage;
    private Game game;
    private Lobby model;
    private GameController gameController;


    public StartingGameView() {
        super(20);

        this.setAlignment(Pos.TOP_CENTER);
        this.setPadding(new Insets(20));
        this.setMaxWidth(600);
        this.setMaxHeight(890);
        this.setPrefWidth(550);
        this.setBackground(new Background(new BackgroundFill(Color.web("6A4C2A", 0.63), new CornerRadii(20), Insets.EMPTY)));

        Label titlePlayers = new Label("Spieler:");
        titlePlayers.setStyle("-fx-font-size: 22px ;-fx-font-weight: bold; -fx-text-fill: #000000;");

        HBox currentPlayerAmount = getPlayers();

        Label titleGameSettings = new Label("Spieleinstellungen:");
        titleGameSettings.setStyle("-fx-font-size: 22px ;-fx-font-weight: bold; -fx-text-fill: #000000;");

        VBox gameSettings = getGameSettings();

        HBox gameBoard = new HBox(20);
        Button buttonObserver = new Button("Beobachten");
        buttonObserver.setPrefHeight(40);
        HBox.setHgrow(buttonObserver, Priority.ALWAYS);
        buttonObserver.setMaxWidth(Double.MAX_VALUE);
        buttonObserver.setAlignment(Pos.CENTER);
        buttonObserver.setStyle("-fx-font-size: 20px ;-fx-background-color: #FEF8D6; -fx-text-fill: black; -fx-font-weight: bold; -fx-background-radius: 15;");
        Button buttonPlayer = new Button("Spielen");
        buttonPlayer.setPrefHeight(40);
        HBox.setHgrow(buttonPlayer, Priority.ALWAYS);
        buttonPlayer.setMaxWidth(Double.MAX_VALUE);
        buttonPlayer.setAlignment(Pos.CENTER);
        buttonPlayer.setStyle("-fx-font-size: 20px ;-fx-background-color: #FEF8D6; -fx-text-fill: black; -fx-font-weight: bold; -fx-background-radius: 15;");
        gameBoard.getChildren().addAll(buttonObserver, buttonPlayer);

        buttonObserver.setOnAction(e -> navigateToGameView(false));
        buttonPlayer.setOnAction(e -> navigateToGameView(true));

        this.getChildren().addAll(titlePlayers, currentPlayerAmount, titleGameSettings, gameSettings, gameBoard);

    }

    public void updateGame(Game game, Lobby model, Stage primaryStage) {
        playerAmount.textProperty().bind(Bindings.concat(game.getCurrentNumberOfPlayers()).concat(" von " + Integer.toString(game.maxNumberOfPlayers) + " Spieler"));
        settingsLabel.get("Kamelanzahl:").setText(Integer.toString(game.getCamelAmount()));
        settingsLabel.get("Feldanzahl:").setText(Integer.toString(game.getFieldAmount()));
        settingsLabel.get("Max. Spieldauer:").setText(Integer.toString(game.maxGameDuration / 60000) + " min");
        settingsLabel.get("Max. Gesamtzüge:").setText(Integer.toString(game.maxStages));
        this.primaryStage = primaryStage;
        this.game = game;
        this.model = model;
    }

    private void navigateToGameView(boolean asPlayer) {
        gameController = GameController.getInstance();
        gameController.stopRequests();
        gameController.setCurrentGame(game);
        gameController.sendJoinGamePacket(game, asPlayer);
        gameController.stopActiveCountdown();
        gameController.stopActiveCountdownDuration();
        UiUtil.runLater(() -> {
            game.setJoinedAsPlayer(asPlayer);
            GameView gameView = new GameView(game, model, primaryStage, gameController);
            gameController.setGameView(gameView);
            primaryStage.setScene(gameView.getScene());
            primaryStage.setTitle("Spielansicht");
        });
    }

    public HBox getPlayers() {
        HBox hBoxPlayers = new HBox(20);
        hBoxPlayers.setBackground(new Background(new BackgroundFill(Color.web("EEC393"), new CornerRadii(10), Insets.EMPTY)));
        hBoxPlayers.setAlignment(Pos.CENTER);
        HBox.setHgrow(playerAmount, Priority.ALWAYS);
        playerAmount.setPrefHeight(40);
        playerAmount.setMaxWidth(200);
        playerAmount.setAlignment(Pos.CENTER);
        playerAmount.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #000000;");
        hBoxPlayers.getChildren().addAll(playerAmount);

        return hBoxPlayers;
    }

    public VBox getGameSettings() {
        VBox gameSettings = new VBox(20);
        gameSettings.setAlignment(Pos.TOP_CENTER);
        HBox camelAmount = setSettings("Kamelanzahl:");
        HBox fieldAmount = setSettings("Feldanzahl:");
        HBox maxGameDuration = setSettings("Max. Spieldauer:");
        HBox maxStages = setSettings("Max. Gesamtzüge:");
        gameSettings.getChildren().addAll(camelAmount, fieldAmount, maxGameDuration, maxStages);

        return gameSettings;
    }

    public HBox setSettings(String settings) {
        HBox setting = new HBox(20);
        setting.setPrefHeight(30);
        setting.setBackground(new Background(new BackgroundFill(Color.web("EEC393"), new CornerRadii(5), Insets.EMPTY)));
        Label setup = new Label(settings);
        HBox.setHgrow(setup, Priority.ALWAYS);
        setup.setMaxWidth(Double.MAX_VALUE);
        setup.setAlignment(Pos.CENTER);
        setup.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #000000;");
        Label adjusted = new Label();
        settingsLabel.put(settings, adjusted);
        HBox.setHgrow(adjusted, Priority.ALWAYS);
        adjusted.setMaxWidth(Double.MAX_VALUE);
        adjusted.setAlignment(Pos.CENTER);
        adjusted.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #000000;");
        setting.getChildren().addAll(setup, adjusted);
        return setting;
    }

}
