package cameldown.camelup.client.player.view.gamefield.dice;

import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.util.Callback;
import cameldown.camelup.client.player.model.Dice;
import cameldown.camelup.client.player.model.Game;

public class DiceVerticalView extends VBox{

    private ListView<Dice> diceList;

    public DiceVerticalView() {
        super(10);

        this.diceList = new ListView<Dice>();
        this.setMaxWidth(150);
        this.diceList.setStyle("-fx-background-color: transparent;");
        this.diceList.setOrientation(Orientation.VERTICAL);

        Label diceLabel = new Label("Würfel:");
        VBox.setVgrow(diceLabel, Priority.ALWAYS);
        diceLabel.setMaxWidth(Double.MAX_VALUE);
        diceLabel.setAlignment(Pos.TOP_CENTER);
        diceLabel.setStyle("-fx-font-size: 20px ;-fx-font-weight: bold; -fx-text-fill: #000000;");

        diceList.setCellFactory(new Callback<ListView<Dice>, ListCell<Dice>>(){
            @Override
            public ListCell<Dice> call(ListView<Dice> diceListView) {
                return new DiceCell();
            }
        });

        this.getChildren().addAll(diceLabel, diceList);
    }

    public void updateGame(Game game) {
        diceList.getItems().clear();
        diceList.setItems(game.dice);
    }

    public class DiceCell extends ListCell<Dice>{
        public DiceCell() {
            this.setStyle("-fx-background-color: transparent;");
        }

        @Override
        public void updateItem(Dice item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setGraphic(null);
            } else {
                VBox diceListItem = new VBox(5);
                diceListItem.setPadding(new Insets(10));
                diceListItem.setPrefHeight(60);
                diceListItem.setPrefWidth(60);
                diceListItem.setMaxHeight(130);
                diceListItem.setMaxWidth(130);
                diceListItem.setAlignment(Pos.CENTER);
                diceListItem.setBackground(new Background(new BackgroundFill(Color.web(item.getRelatedCamel().camelColor), new CornerRadii(10), Insets.EMPTY)));

                Label camelId = new Label("ID: " + Integer.toString(item.getRelatedCamel().camelId));
                HBox.setHgrow(camelId, Priority.ALWAYS);
                camelId.setMaxWidth(Double.MAX_VALUE);
                camelId.setAlignment(Pos.CENTER);
                camelId.setBackground(new Background(new BackgroundFill(Color.web("#FFFFFF", 0.4), new CornerRadii(5), Insets.EMPTY)));
                camelId.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #000000;");

                Label diceFace = new Label(Integer.toString(item.getDiceFace()));
                HBox.setHgrow(diceFace, Priority.ALWAYS);
                diceFace.setMaxWidth(Double.MAX_VALUE);
                diceFace.setAlignment(Pos.CENTER);
                diceFace.setBackground(new Background(new BackgroundFill(Color.web("#FFFFFF", 0.4), new CornerRadii(5), Insets.EMPTY)));
                diceFace.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #000000;");

                diceListItem.getChildren().addAll(camelId, diceFace);
                setGraphic(diceListItem);
            }
        }

    }

}
