package cameldown.camelup.client.player.view.gamefield;

import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.util.Callback;
import cameldown.camelup.client.player.model.Game;
import cameldown.camelup.client.player.model.GameField;

import java.util.function.Predicate;

public class PlateletAbstractView extends VBox{

    private ListView<GameField> plateletList;

    public PlateletAbstractView() {
        super(10);

        this.plateletList = new ListView<GameField>();
        this.setMaxWidth(150);
        this.plateletList.setStyle("-fx-background-color: transparent;");
        this.plateletList.setOrientation(Orientation.VERTICAL);

        Label plateletLabel = new Label("Plättchen:");
        VBox.setVgrow(plateletLabel, Priority.ALWAYS);
        plateletLabel.setMaxWidth(Double.MAX_VALUE);
        plateletLabel.setAlignment(Pos.TOP_CENTER);
        plateletLabel.setStyle("-fx-font-size: 20px ;-fx-font-weight: bold; -fx-text-fill: #000000;");

        plateletList.setCellFactory(new Callback<ListView<GameField>, ListCell<GameField>>(){
            @Override
            public ListCell<GameField> call(ListView<GameField> diceListView) {
                return new PlateletCell();
            }
        });

        this.getChildren().addAll(plateletLabel, plateletList);
    }

    public void updateGame(Game game) {
        FilteredList<GameField> fieldFilteredList = new FilteredList<>(game.gameFields);
        Predicate<GameField> filter = item -> item.getPlatelet() != null;
        fieldFilteredList.setPredicate(filter);
        plateletList.setItems(fieldFilteredList);
    }

    public class PlateletCell extends ListCell<GameField>{
        public PlateletCell() {
            this.setStyle("-fx-background-color: transparent;");
        }

        @Override
        public void updateItem(GameField item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setGraphic(null);
            } else {
                VBox plateletListItem = new VBox(5);
                plateletListItem.setPadding(new Insets(10));
                plateletListItem.setPrefHeight(60);
                plateletListItem.setPrefWidth(60);
                plateletListItem.setMaxHeight(130);
                plateletListItem.setMaxWidth(130);
                plateletListItem.setAlignment(Pos.CENTER);
                plateletListItem.setBackground(new Background(new BackgroundFill(Color.web("#F1D683", 0.9), new CornerRadii(5), Insets.EMPTY)));

                Label placeID = new Label("Position: " + Integer.toString(item.getFieldID() + 1));
                HBox.setHgrow(placeID, Priority.ALWAYS);
                placeID.setMaxWidth(Double.MAX_VALUE);
                placeID.setAlignment(Pos.CENTER);
                placeID.setBackground(new Background(new BackgroundFill(Color.web("#FFFFFF", 0.5), new CornerRadii(5), Insets.EMPTY)));
                placeID.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #000000;");

                Label movingSpaceLabel = new Label(Integer.toString(item.getPlatelet().getValue()));
                HBox.setHgrow(movingSpaceLabel, Priority.ALWAYS);
                movingSpaceLabel.setMaxWidth(Double.MAX_VALUE);
                movingSpaceLabel.setAlignment(Pos.CENTER);
                movingSpaceLabel.setBackground(new Background(new BackgroundFill(Color.web("#FFFFFF", 0.5), new CornerRadii(5), Insets.EMPTY)));
                movingSpaceLabel.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #000000;");

                plateletListItem.getChildren().addAll(placeID, movingSpaceLabel);
                setGraphic(plateletListItem);
            }
        }

    }

}
