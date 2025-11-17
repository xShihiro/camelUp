package cameldown.camelup.client.player.view.lobbylist.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.util.Callback;
import cameldown.camelup.client.player.model.Game;
import cameldown.camelup.client.player.model.GamePlayer;

public class RankingView extends VBox{

    protected ListView<GamePlayer> resultView;


    public RankingView() {
        super(20);

        this.setAlignment(Pos.TOP_CENTER);
        this.setPadding(new Insets(20));
        this.setMaxWidth(600);
        this.setMaxHeight(890);
        this.setPrefWidth(550);
        this.setBackground(new Background(new BackgroundFill(Color.web("6A4C2A", 0.63), new CornerRadii(20), Insets.EMPTY)));

        Label ranking = new Label("Rangliste:");
        ranking.setStyle("-fx-font-size: 22px ;-fx-font-weight: bold; -fx-text-fill: #000000;");

        HBox titleRanking = new HBox(20);
        Label titlePosition = new Label(" Platz");
        HBox.setHgrow(titlePosition, Priority.ALWAYS);
        titlePosition.setMaxWidth(Double.MAX_VALUE);
        titlePosition.setAlignment(Pos.CENTER);
        titlePosition.setStyle("-fx-font-size: 20px ;-fx-font-weight: bold; -fx-text-fill: #000000;");
        Label titlePlayerName = new Label("     Name");
        HBox.setHgrow(titlePlayerName, Priority.ALWAYS);
        titlePlayerName.setMaxWidth(Double.MAX_VALUE);
        titlePlayerName.setAlignment(Pos.CENTER);
        titlePlayerName.setStyle("-fx-font-size: 20px ;-fx-font-weight: bold; -fx-text-fill: #000000;");
        Label titleCoinAmount = new Label("Münzen");
        HBox.setHgrow(titleCoinAmount, Priority.ALWAYS);
        titleCoinAmount.setMaxWidth(Double.MAX_VALUE);
        titleCoinAmount.setAlignment(Pos.CENTER);
        titleCoinAmount.setStyle("-fx-font-size: 20px ;-fx-font-weight: bold; -fx-text-fill: #000000;");
        titleRanking.getChildren().addAll(titlePosition, titlePlayerName, titleCoinAmount);

        this.resultView = new ListView<GamePlayer>();
        this.resultView.setStyle("-fx-background-color: transparent;");

        resultView.setCellFactory(new Callback<ListView<GamePlayer>, ListCell<GamePlayer>>(){
            @Override
            public ListCell<GamePlayer> call(ListView<GamePlayer> resultListView) {
                return new ResultCell();
            }
        });

        this.getChildren().addAll(ranking, titleRanking, resultView);
    }

    public void updateGame(Game game) {
        resultView.setItems(game.results);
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
                GridPane gameListItem = new GridPane();

                ColumnConstraints positionColumnConstraint = new ColumnConstraints();
                positionColumnConstraint.setPercentWidth(25.0);
                ColumnConstraints nameColumnConstraint = new ColumnConstraints();
                nameColumnConstraint.setPercentWidth(50.0);
                ColumnConstraints coinColumnConstraint = new ColumnConstraints();
                coinColumnConstraint.setPercentWidth(25.0);
                gameListItem.getColumnConstraints().addAll(positionColumnConstraint, nameColumnConstraint, coinColumnConstraint);

                gameListItem.setPrefHeight(50);
                gameListItem.setMaxWidth(490);
                gameListItem.setMinWidth(490);
                gameListItem.setAlignment(Pos.CENTER);
                gameListItem.setBackground(new Background(new BackgroundFill(Color.web("EEC393"), new CornerRadii(5), Insets.EMPTY)));

                int position = getIndex() + 1; // ListCell index is 0-based, position is 1-based
                Label positionLabel = new Label();
                if (position == 1) {
                    ImageView goldMedal = new ImageView(new Image(getClass().getResource("/images/icons/medals/1st.png").toExternalForm()));
                    goldMedal.setFitHeight(45);
                    goldMedal.setFitWidth(45);
                    goldMedal.setPreserveRatio(true);
                    positionLabel.setGraphic(goldMedal);
                } else if (position == 2) {
                    ImageView silverMedal = new ImageView(new Image(getClass().getResource("/images/icons/medals/2nd.png").toExternalForm()));
                    silverMedal.setFitHeight(40);
                    silverMedal.setFitWidth(40);
                    silverMedal.setPreserveRatio(true);
                    positionLabel.setGraphic(silverMedal);
                } else if (position == 3) {
                    ImageView bronzeMedal = new ImageView(new Image(getClass().getResource("/images/icons/medals/3rd.png").toExternalForm()));
                    bronzeMedal.setFitHeight(35);
                    bronzeMedal.setFitWidth(35);
                    bronzeMedal.setPreserveRatio(true);
                    positionLabel.setGraphic(bronzeMedal);
                } else {
                    positionLabel.setText("  " + Integer.toString(position) + ". ");
                    positionLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #333333;");
                }
                HBox.setHgrow(positionLabel, Priority.ALWAYS);
                positionLabel.setMaxWidth(Double.MAX_VALUE);
                positionLabel.setAlignment(Pos.CENTER);


                Label playerName = new Label(item.playerName);
                HBox.setHgrow(playerName, Priority.ALWAYS);
                playerName.setMaxWidth(Double.MAX_VALUE);
                playerName.setAlignment(Pos.CENTER_LEFT);
                playerName.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #000000;");

                Label coin = new Label(Integer.toString(item.getCoinAmount()));
                HBox.setHgrow(coin, Priority.ALWAYS);
                coin.setMaxWidth(Double.MAX_VALUE);
                coin.setAlignment(Pos.CENTER);
                coin.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #000000;");
                gameListItem.add(positionLabel, 0, 0);
                gameListItem.add(playerName, 1, 0);
                gameListItem.add(coin, 2, 0);
                setGraphic(gameListItem);

                gameListItem.setAlignment(Pos.CENTER);
            }
        }

    }
}
