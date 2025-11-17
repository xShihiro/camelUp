package cameldown.camelup.client.player.view.lobbylist.components;

import cameldown.camelup.client.player.controller.GameController;
import cameldown.camelup.client.player.controller.utils.UiUtil;
import javafx.collections.transformation.SortedList;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import cameldown.camelup.client.player.model.Game;
import cameldown.camelup.client.player.model.GamePlayer;
import cameldown.camelup.client.player.model.Lobby;
import cameldown.camelup.client.player.view.gamefield.GameView;

import java.util.Comparator;

public class RunningGameView extends RankingView{
    private Stage primaryStage;
    private Game game;
    private Lobby model;
    private GameController gameController;

    public RunningGameView() {
        super();

        Button bordView = new Button("Beobachten");
        bordView.setPrefHeight(40);
        bordView.setMaxWidth(200);
        bordView.setStyle("-fx-font-size: 20px ;-fx-background-color: #FEF8D6; -fx-text-fill: black; -fx-font-weight: bold; -fx-background-radius: 15;");

        bordView.setOnAction(e -> navigateToGameView(false));
        this.getChildren().addAll(bordView);
    }

    public void initRunningGame(Game game, Lobby model, Stage primaryStage) {
        sortedRankingGame(game);
        this.primaryStage = primaryStage;
        this.model = model;
        this.game = game;
    }

    public void sortedRankingGame(Game game) {
        SortedList<GamePlayer> resultList = game.results.sorted(new Comparator<GamePlayer>(){
            @Override
            public int compare(GamePlayer o1, GamePlayer o2) {
                return o2.getCoinAmount() - o1.getCoinAmount();
            }
        });
        resultView.setItems(resultList);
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
}
