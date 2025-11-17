package cameldown.camelup.client.player.view.gamefield;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.util.Callback;
import cameldown.camelup.client.player.model.Game;
import cameldown.camelup.client.player.model.GamePlayer;
import cameldown.camelup.client.player.model.enums.PlayerState;

public class PlayersView extends VBox{

    private ListView<GamePlayer> playerList;
    private Game currentGame;
    private GameView gameView;
    private GamePlayer activePlayer;

    public PlayersView(GameView gameView) {
        this();
        this.gameView = gameView;
    }

    public PlayersView() {
        super(10);

        this.setAlignment(Pos.TOP_CENTER);
        this.setPadding(new Insets(10));
        this.setMaxWidth(300);
        this.setMaxHeight(400);
        this.setPrefWidth(280);
        this.setPrefHeight(200);

        HBox titleRanking = new HBox(10);
        Label titlePlayerName = new Label("Name");
        HBox.setHgrow(titlePlayerName, Priority.ALWAYS);
        titlePlayerName.setMaxWidth(Double.MAX_VALUE);
        titlePlayerName.setAlignment(Pos.CENTER);
        titlePlayerName.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #000000;");
        Label titleCoinAmount = new Label("Münzen");
        HBox.setHgrow(titleCoinAmount, Priority.ALWAYS);
        titleCoinAmount.setMaxWidth(Double.MAX_VALUE);
        titleCoinAmount.setAlignment(Pos.CENTER);
        titleCoinAmount.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #000000;");
        titleRanking.getChildren().addAll(titlePlayerName, titleCoinAmount);

        this.playerList = new ListView<GamePlayer>();
        this.playerList.setStyle("-fx-background-color: transparent;");

        playerList.setCellFactory(new Callback<ListView<GamePlayer>, ListCell<GamePlayer>>(){
            @Override
            public ListCell<GamePlayer> call(ListView<GamePlayer> resultListView) {
                return new ResultCell();
            }
        });

        playerList.setOnMouseClicked(event -> {
            GamePlayer selectedPlayer = playerList.getSelectionModel().getSelectedItem();
            if (selectedPlayer != null && currentGame != null && gameView != null) {
                if (selectedPlayer.equals(activePlayer)) {
                    gameView.hideBet();
                    activePlayer = null;
                    playerList.getSelectionModel().clearSelection();
                } else {
                    gameView.showBet(currentGame, selectedPlayer);
                    activePlayer = selectedPlayer;
                }
            }
        });

        this.getChildren().addAll(titleRanking, playerList);
    }

    public void updateGame(Game game) {
        this.currentGame = game;
        playerList.setItems(game.results);
    }


    public class ResultCell extends ListCell<GamePlayer>{
        public ResultCell() {
            this.setStyle("-fx-background-color: transparent;");
        }

        @Override
        public void updateItem(GamePlayer item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setGraphic(null);
            } else {
                HBox playerListItem = new HBox(20);
                playerListItem.setPrefHeight(10);
                playerListItem.setAlignment(Pos.CENTER);
                if (this.isSelected()) {
                    playerListItem.setBackground(new Background(new BackgroundFill(Color.web("72623B", 0.2), new CornerRadii(10), Insets.EMPTY)));
                } else {
                    playerListItem.setBackground(new Background(new BackgroundFill(Color.web("F1D683"), new CornerRadii(10), Insets.EMPTY)));
                }

                VBox player = new VBox();
                HBox.setHgrow(player, Priority.ALWAYS);
                player.setMaxWidth(Double.MAX_VALUE);
                player.setAlignment(Pos.CENTER);

                Label playerName = new Label(item.playerName);
                HBox.setHgrow(playerName, Priority.ALWAYS);
                playerName.setMaxWidth(Double.MAX_VALUE);
                playerName.setAlignment(Pos.CENTER);

                Label playerNameVBox = new Label(item.playerName);
                HBox.setHgrow(playerNameVBox, Priority.ALWAYS);
                playerNameVBox.setMaxWidth(Double.MAX_VALUE);
                playerNameVBox.setAlignment(Pos.CENTER);
                playerNameVBox.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #808080;");

                Label playerState = new Label();
                playerState.textProperty().bind(item.playerStateGermanTransProperty());
                VBox.setVgrow(playerState, Priority.ALWAYS);
                playerState.setMaxWidth(Double.MAX_VALUE);
                playerState.setAlignment(Pos.CENTER);
                playerState.setStyle("-fx-font-size: 10px ;-fx-font-weight: normal; -fx-text-fill: #808080;");

                player.getChildren().addAll(playerNameVBox, playerState);

                if (item.getPlayerState() == PlayerState.PLAYING) {
                    if (item.isIsCurrentPlayer()) {
                        playerName.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #FF0900;");
                    } else {
                        playerName.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #000000;");
                    }
                    playerListItem.getChildren().add(playerName);
                } else {
                    playerName.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #808080;");

                    playerListItem.getChildren().add(player);

                }

                item.getPlayerStateProperty().addListener(new ChangeListener<PlayerState>(){
                    @Override
                    public void changed(ObservableValue<? extends PlayerState> observable, PlayerState oldValue, PlayerState newValue) {
                        if (newValue == PlayerState.PLAYING) {
                            if (playerListItem.getChildren().remove(player)) {
                                playerListItem.getChildren().add(0, playerName);
                            }
                        } else {
                            if (playerListItem.getChildren().remove(playerName)) {
                                playerListItem.getChildren().add(0, player);
                            }
                        }
                    }
                });
                item.isCurrentPlayerProperty().addListener(new ChangeListener<Boolean>(){
                    @Override
                    public void changed(ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) {
                        if (newValue) {
                            playerName.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #FF0900;");
                        } else {
                            playerName.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #000000;");
                        }
                    }
                });

                Label coin = new Label();
                coin.textProperty().bind(item.getCoinAmountProperty().asString());
                HBox.setHgrow(coin, Priority.ALWAYS);
                coin.setMaxWidth(Double.MAX_VALUE);
                coin.setAlignment(Pos.CENTER);
                coin.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #000000;");

                playerListItem.getChildren().add(coin);
                setGraphic(playerListItem);
            }
        }

    }
}
