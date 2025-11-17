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

public class DiceHorizontalView extends VBox{

    private ListView<Dice> diceList;

    public DiceHorizontalView() {
        super(5);

        this.diceList = new ListView<Dice>();
        this.setMaxHeight(100);
        this.setAlignment(Pos.CENTER);
        this.diceList.setStyle("-fx-background-color: transparent;");
        this.diceList.setOrientation(Orientation.HORIZONTAL);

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
                diceListItem.setPrefHeight(40);
                diceListItem.setPrefWidth(40);
                diceListItem.setMaxHeight(50);
                diceListItem.setMaxWidth(50);
                diceListItem.setAlignment(Pos.CENTER);
                diceListItem.setBackground(new Background(new BackgroundFill(Color.web(item.getRelatedCamel().camelColor), new CornerRadii(2), Insets.EMPTY)));

                Label diceFace = new Label(Integer.toString(item.getDiceFace()));
                HBox.setHgrow(diceFace, Priority.ALWAYS);
                diceFace.setMaxWidth(Double.MAX_VALUE);
                diceFace.setAlignment(Pos.CENTER);
                diceFace.setBackground(new Background(new BackgroundFill(Color.web("#FFFFFF", 0.4), new CornerRadii(5), Insets.EMPTY)));
                diceFace.setStyle("-fx-font-size: 15px ;-fx-font-weight: bold; -fx-text-fill: #000000;");

                diceListItem.getChildren().addAll(diceFace);
                setGraphic(diceListItem);
            }
        }

    }

}
