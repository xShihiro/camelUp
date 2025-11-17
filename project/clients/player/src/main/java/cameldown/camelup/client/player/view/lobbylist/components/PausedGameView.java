package cameldown.camelup.client.player.view.lobbylist.components;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

public class PausedGameView extends RunningGameView{

    public PausedGameView() {
        super();
        initializePausedView();
    }

    private void initializePausedView() {
        ImageView pauseIcon = createPauseIcon();
        Label pausedLabel = createPausedLabel();

        VBox pausedContainer = new VBox(10, pauseIcon, pausedLabel);
        pausedContainer.setAlignment(Pos.CENTER);
        pausedContainer.setStyle("-fx-background-color: #E58540; -fx-padding: 20; -fx-background-radius: 15;");

        this.getChildren().add(0, pausedContainer);
    }

    private ImageView createPauseIcon() {
        ImageView pauseIcon = new ImageView(new Image(getClass().getResource("/images/icons/pause.png").toExternalForm()));
        pauseIcon.setFitHeight(50);
        pauseIcon.setFitWidth(50);
        pauseIcon.setPreserveRatio(true);
        return pauseIcon;
    }

    private Label createPausedLabel() {
        Label pausedLabel = new Label("Das Spiel ist momentan pausiert");
        pausedLabel.setStyle("-fx-font-size: 24px ;-fx-font-weight: bold; -fx-text-fill: #000000;");
        pausedLabel.setMaxWidth(Double.MAX_VALUE);
        pausedLabel.setAlignment(Pos.CENTER);
        return pausedLabel;
    }
}
