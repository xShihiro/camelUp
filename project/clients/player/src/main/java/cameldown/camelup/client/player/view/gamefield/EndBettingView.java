package cameldown.camelup.client.player.view.gamefield;

import javafx.beans.binding.Bindings;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

public class EndBettingView extends VBox{

    public EndBettingView(String header) {
        super(10);

        this.setAlignment(Pos.CENTER);
        this.setPadding(new Insets(10));
        this.setBackground(new Background(new BackgroundFill(Color.web("72623B", 0.45), new CornerRadii(10), Insets.EMPTY)));

        Label headerLabel = new Label(header);
        VBox.setVgrow(headerLabel, Priority.ALWAYS);
        headerLabel.setMaxWidth(Double.MAX_VALUE);
        headerLabel.setAlignment(Pos.TOP_CENTER);
        headerLabel.setStyle("-fx-font-size: 20px ;-fx-font-weight: bold; -fx-text-fill: #FFFFFF;");

        this.getChildren().add(headerLabel);
    }

    public void updateGame(ObservableList<String> playerNames) {
        Label playerName = new Label();

        VBox.setVgrow(playerName, Priority.ALWAYS);
        playerName.setMaxWidth(Double.MAX_VALUE);
        playerName.setAlignment(Pos.CENTER);
        playerName.setBackground(new Background(new BackgroundFill(Color.web("FFFFFF", 0.7), new CornerRadii(5), Insets.EMPTY)));
        playerName.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #000000;");

        if (playerNames.isEmpty()) {
            playerName.setText("----");
        } else {
            IntegerProperty index = new SimpleIntegerProperty();
            index.bind(Bindings.subtract(Bindings.size(playerNames), 1));
            playerName.textProperty().bind(Bindings.stringValueAt(playerNames, index));
        }

        playerNames.addListener((javafx.collections.ListChangeListener.Change<? extends String> change) -> {
            if (playerNames.isEmpty()) {
                playerName.textProperty().unbind();
                playerName.setText("----");
            } else {
                IntegerProperty index = new SimpleIntegerProperty();
                index.bind(Bindings.subtract(Bindings.size(playerNames), 1));
                playerName.textProperty().bind(Bindings.stringValueAt(playerNames, index));
            }
        });

        this.getChildren().add(playerName);
    }
}
