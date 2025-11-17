package cameldown.camelup.client.player.view.gamefield.racetracks;

import cameldown.camelup.client.player.model.Camel;
import cameldown.camelup.client.player.model.CamelHerd;
import javafx.beans.value.ObservableValue;
import javafx.collections.ListChangeListener;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.List;

public class CamelHerdView extends Group {
    public static final double CAMEL_WIDTH = 50;
    public static final double CAMEL_HEIGHT = 50;
    public static final double Y_STACK_OFFSET = -24;
    public static final double X_STACK_OFFSET = 10;
    private final List<Camel> camels;
    private CamelHerd camelHerd;
    private final ListChangeListener<Camel> camelListChangeListener = change -> {
        while (change.next()) {
            if (change.wasRemoved()) {
                clearCamels();
            }
            if (change.wasAdded()) {
                updateCamels();
            }
        }
    };

    public CamelHerdView(ObservableValue<CamelHerd> camelHerdProperty) {
        this.camels = new ArrayList<>();
        bindCamelHerd(camelHerdProperty);
    }

    private void bindCamelHerd(ObservableValue<CamelHerd> camelHerdProperty) {
        camelHerdProperty.addListener((observable, oldHerd, newHerd) -> {
            if (oldHerd != null) {
                unbindOldHerd(oldHerd);
            }
            if (newHerd != null) {
                bindNewHerd(newHerd);
            }
        });

        CamelHerd initialHerd = camelHerdProperty.getValue();
        if (initialHerd != null) {
            bindNewHerd(initialHerd);
        }
    }

    private void unbindOldHerd(CamelHerd oldHerd) {
        oldHerd.camels.removeListener(camelListChangeListener);
        clearCamels();
    }

    private void bindNewHerd(CamelHerd newHerd) {
        this.camelHerd = newHerd;
        this.camelHerd.camels.addListener(camelListChangeListener);
        updateCamels();
    }

    private void updateCamels() {
        clearCamels();
        for (Camel camel : camelHerd.getCamels()) {
            addCamel(camel);
        }
    }


    public void addCamel(Camel camel) {
        Group camelGroup = new Group();

        SVGPath camelPath = new SVGPath();
        camelPath.setContent("M.32,2.5a4.73,4.73,0,0,1,1-.67,6.59,6.59,0,0,1,3.24-.65c.34,0,.6,0,.71-.43A.62.62,0,0,1,6,.3c.37.07.66.25.68.66a8.07,8.07,0,0,1,0,.85,16.86,16.86,0,0,0,0,1.88c.06.58.37.84.93.74a3.61,3.61,0,0,0,1.56-.6A13.73,13.73,0,0,0,11,1.89,4.86,4.86,0,0,1,12.8.23,1.8,1.8,0,0,1,15,.54a4.26,4.26,0,0,1,1.09,1.94c.1.43.18.86.3,1.27a.8.8,0,0,0,1.28.48,2.28,2.28,0,0,0,.39-.37,19.08,19.08,0,0,1,1.61-1.63c.77-.62,1.37-.55,1.9.25a2.52,2.52,0,0,1,.39.85,24.82,24.82,0,0,1,.48,3A10.32,10.32,0,0,1,21.36,12a2,2,0,0,1-.59.64c-.3.24-.69.37-1,.63a19.45,19.45,0,0,0-1.4,1.47c-.26.29-.58.47-.91.3a1,1,0,0,1-.37-.64,6.31,6.31,0,0,0-1-2.57,2.2,2.2,0,0,0-3.29-.58,9.62,9.62,0,0,0-1.38,1.4c-.5.56-.93,1.17-1.45,1.71a2.47,2.47,0,0,1-1.63.8c-.62,0-.88-.17-.88-.79s0-1.11.11-1.66c.12-1-.1-1.39-1.13-1.69a3.46,3.46,0,0,1-2.7-3.17c0-.58,0-1.17,0-1.75S3.55,5.26,3,5.22a4.36,4.36,0,0,0-1,.12.81.81,0,0,1-1-.41.44.44,0,0,0-.26-.2A.52.52,0,0,1,.39,4c0-.19.12-.37.19-.58C-.1,3.22-.18,3,.32,2.5Z");
        double width = camelPath.getBoundsInLocal().getWidth();
        double height = camelPath.getBoundsInLocal().getHeight();
        double scaleX = CAMEL_WIDTH / width;
        double scaleY = CAMEL_HEIGHT / height;
        double scale = Math.min(scaleX, scaleY);
        if (camel.camelId == -1 || camel.camelId == -2) {
            camelPath.setScaleX(-scale);
        } else {
            camelPath.setScaleX(scale);
        }
        camelPath.setScaleY(scale);

        camelPath.setFill(Color.web(camel.camelColor));
        Color c = Color.web(camel.camelColor);
        double brightness = c.getBrightness();
        Color bgColor = brightness > 0.95
            ? Color.color(0, 0, 0, 0.3)
            : Color.color(1, 1, 1, 0.6);

        Text idLabel = new Text("# " + camel.camelId);
        idLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-fill: " + camel.camelColor + ";");

        Circle bgCircle = new Circle();
        bgCircle.setFill(bgColor);

        idLabel.applyCss();
        double tw = idLabel.getLayoutBounds().getWidth();
        double th = idLabel.getLayoutBounds().getHeight();
        bgCircle.setRadius(Math.max(tw, th) / 1.2);
        bgCircle.setCenterX((CAMEL_WIDTH * 0.5 + 18) + tw / 2);
        bgCircle.setCenterY((th / -2) + 3);

        idLabel.setLayoutX(CAMEL_WIDTH * 0.5 + 18);
        idLabel.setLayoutY(0);


        idLabel.setLayoutX(CAMEL_WIDTH * 0.5 + 18);
        idLabel.setLayoutY(0);

        camelGroup.getChildren().addAll(camelPath, bgCircle, idLabel);

        double groupX;
        double groupY = (Y_STACK_OFFSET * this.camels.size()) - 30;

        if (camel.camelId == -1 || camel.camelId == -2) {
            groupX = X_STACK_OFFSET + (-1 * this.camels.size());
        } else {
            groupX = -1 * this.camels.size();
        }
        camelGroup.setLayoutX(groupX);
        camelGroup.setLayoutY(groupY);

        this.getChildren().add(camelGroup);

        camels.add(camel);
    }


    private void clearCamels() {
        this.getChildren().clear();
        this.camels.clear();
    }
}
