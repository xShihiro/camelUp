package cameldown.camelup.client.player.view.gamefield;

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
import cameldown.camelup.client.player.model.PlayerBettingCards;

public class PlayerBetsView extends VBox {

    protected ListView<PlayerBettingCards> bettingCardsList;

    public PlayerBetsView() {
        super(10);

        this.setAlignment(Pos.TOP_CENTER);
        this.setPadding(new Insets(10));
        this.setMaxWidth(600);
        this.setMaxHeight(200);
        this.setPrefWidth(550);
        this.setBackground(new Background(new BackgroundFill(Color.web("72623B", 0.45), new CornerRadii(20), Insets.EMPTY)));

        Label betLabel = new Label("Wettkarten:");
        VBox.setVgrow(betLabel, Priority.ALWAYS);
        betLabel.setMaxWidth(Double.MAX_VALUE);
        betLabel.setAlignment(Pos.TOP_CENTER);
        betLabel.setStyle("-fx-font-size: 20px ;-fx-font-weight: bold; -fx-text-fill: #000000;");

        this.bettingCardsList = new ListView<PlayerBettingCards>();
        this.bettingCardsList.setStyle("-fx-background-color: transparent;");

        bettingCardsList.setCellFactory(new Callback<ListView<PlayerBettingCards>, ListCell<PlayerBettingCards>>(){
            @Override
            public ListCell<PlayerBettingCards> call(ListView<PlayerBettingCards> bettingCardsList) {
                return new BetCell();
            }
        });

        this.getChildren().addAll(betLabel, bettingCardsList);
    }

    public void updateGame(Game game, GamePlayer player) {
        bettingCardsList.setItems(player.playerBettingCards);
    }

    public class BetCell extends ListCell<PlayerBettingCards>{
        public BetCell() {
            this.setStyle("-fx-background-color: transparent;");
        }

        @Override
        public void updateItem(PlayerBettingCards item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setGraphic(null);
            } else {
                HBox bettingItem = new HBox(10);
                bettingItem.setPrefHeight(10);
                bettingItem.setAlignment(Pos.CENTER);
                bettingItem.setPadding(new Insets(5, 5, 5, -15));
                bettingItem.setBackground(new Background(new BackgroundFill(Color.web("FFFFFF", 0.5), new CornerRadii(5), Insets.EMPTY)));

                Label camelID = new Label("ID: " +Integer.toString(item.getCamelID()));
                HBox.setHgrow(camelID, Priority.ALWAYS);
                camelID.setMaxWidth(Double.MAX_VALUE);
                camelID.setAlignment(Pos.CENTER);
                camelID.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #000000;");

                Label coin = new Label("Coin: " + Integer.toString(item.getCoinAmount()));
                HBox.setHgrow(coin, Priority.ALWAYS);
                coin.setMaxWidth(Double.MAX_VALUE);
                coin.setAlignment(Pos.CENTER);
                coin.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #000000;");
                bettingItem.getChildren().addAll(camelID, coin);

                setGraphic(bettingItem);
                bettingItem.setAlignment(Pos.CENTER);
            }
        }

    }
}
