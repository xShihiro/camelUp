package cameldown.camelup.client.player.view.gamefield.racetracks;

import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import cameldown.camelup.client.player.model.CamelHerd;
import cameldown.camelup.client.player.model.GameField;
import cameldown.camelup.client.player.model.Platelet;
import cameldown.camelup.client.player.model.enums.PlateletsMovingSpaces;

import java.util.ArrayList;
import java.util.List;

public class TrackField{
    private final Group fieldGroup;
    private CamelHerdView camelHerdView;
    private Label plateletLabel;
    private double angle;

    // Empty field
    public TrackField(Group fieldGroup) {
        this.fieldGroup = fieldGroup;
        this.camelHerdView = null;
        this.angle = 0.0;
        this.plateletLabel = null;
    }

    public double getAngle() {
        return this.angle;
    }

    public void setAngle(double angle) {
        this.angle = angle;
    }

    public void bindToGameField(GameField gameField, List<TrackField> allFields) {
        gameField.plateletProperty().addListener((observable, oldPlatelet, newPlatelet) -> {
            if (newPlatelet != null) {
                this.removePlatelet();
                this.placePlatelet(newPlatelet);
            } else {
                this.removePlatelet();
            }
        });

        gameField.camelHerdProperty().addListener((observable, oldHerd, newHerd) -> {
            if (newHerd != null) {
                if (oldHerd != null && !newHerd.equals(oldHerd)) {
                    TrackField startField = findFieldByHerd(oldHerd, allFields);
                    if (startField != null) {
                        List<TrackField> path = generatePath(startField, this, allFields);
                        if (path != null && !path.isEmpty()) {
                            startField.moveCamelHordeFieldByField(this.getCamelHorde(), path);
                        }
                    }
                }
                CamelHerdView camelHerdView = new CamelHerdView(gameField.camelHerdProperty());
                this.placeCamelHorde(camelHerdView, this.getAngle());
            } else {
                this.removeCamelHorde();
            }
        });

        // Initial State
        if (gameField.getCamelHerd() != null) {
            CamelHerdView camelHerdView = new CamelHerdView(gameField.camelHerdProperty());
            this.placeCamelHorde(camelHerdView, this.getAngle());
        }

        if (gameField.getPlatelet() != null) {
            this.placePlatelet(gameField.getPlatelet());
        }
    }

    private TrackField findFieldByHerd(CamelHerd herd, List<TrackField> allFields) {
        for (TrackField field : allFields) {
            if (field.getCamelHorde() != null && field.getCamelHorde().equals(herd)) {
                return field;
            }
        }
        return null;
    }

    private List<TrackField> generatePath(TrackField startField, TrackField endField, List<TrackField> allFields) {
        int startIndex = allFields.indexOf(startField);
        int endIndex = allFields.indexOf(endField);

        if (startIndex < 0 || endIndex < 0 || startIndex == endIndex) {
            return null;
        }

        List<TrackField> path = new ArrayList<>();
        if (startIndex < endIndex) {
            for (int i = startIndex; i <= endIndex; i++) {
                path.add(allFields.get(i));
            }
        } else {
            for (int i = startIndex; i >= endIndex; i--) {
                path.add(allFields.get(i));
            }
        }
        return path;
    }

    public void moveCamelHordeFieldByField(CamelHerdView camelHorde, List<TrackField> path) {
        if (path == null || path.isEmpty()) return;

        animatePath(camelHorde, path, 0);
    }

    private void animatePath(CamelHerdView camelHorde, List<TrackField> path, int currentIndex) {
        if (currentIndex >= path.size() - 1) {
            TrackField endField = path.get(currentIndex);
            endField.placeCamelHorde(camelHorde, endField.getAngle());
            return;
        }

        TrackField currentField = path.get(currentIndex);
        TrackField nextField = path.get(currentIndex + 1);

        double targetX = nextField.fieldGroup.getLayoutBounds().getCenterX() - currentField.fieldGroup.getLayoutBounds().getCenterX();
        double targetY = nextField.fieldGroup.getLayoutBounds().getCenterY() - currentField.fieldGroup.getLayoutBounds().getCenterY();


        TranslateTransition transition = new TranslateTransition(Duration.seconds(1), camelHorde);
        transition.setByX(targetX);
        transition.setByY(targetY);
        transition.setOnFinished(event -> {
            currentField.removeCamelHorde();
            nextField.placeCamelHorde(camelHorde, nextField.getAngle());
            animatePath(camelHorde, path, currentIndex + 1);
        });
        transition.play();
    }


    public void placeCamelHorde(CamelHerdView horde, double fieldAngle) {
        this.camelHerdView = horde;

        double centerX = (fieldGroup.getLayoutBounds().getCenterX());
        double centerY = (fieldGroup.getLayoutBounds().getCenterY());
        horde.setTranslateX(centerX);
        horde.setTranslateY(centerY);

        if (fieldAngle == 0) {
            horde.setScaleX(1);
        }
        if (fieldAngle >= (270) && fieldAngle <= (360)) {
            horde.setScaleX(1);
        }
        if (fieldAngle == 180) {
            horde.setScaleX(1);
        }
        if (fieldAngle > (180) && fieldAngle < (270)) {
            horde.setScaleX(1);
        } else {
            horde.setScaleY(1);
        }
        fieldGroup.getChildren().add(horde);
    }

    public void placePlatelet(Platelet platelet) {

        String labelContent = platelet.getMovingSpaceType() == PlateletsMovingSpaces.FORWARD ? "+1" : "-1";
        this.plateletLabel = new Label(labelContent);
        plateletLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        plateletLabel.setTextFill(Color.WHITE);
        plateletLabel.setAlignment(Pos.CENTER);

        plateletLabel.setStyle("-fx-background-color: #BE6300; " +
                "-fx-border-color: #000000; " +
                "-fx-border-width: 4; " +
                "-fx-padding: 10; " +
                "-fx-background-radius: 5; " +
                "-fx-border-radius: 5;"
        );

        double centerX = (fieldGroup.getLayoutBounds().getWidth() / 2) - 24;
        double centerY = (fieldGroup.getLayoutBounds().getHeight() / 2) - 24;
        plateletLabel.setLayoutX(centerX);
        plateletLabel.setLayoutY(centerY);

        fieldGroup.getChildren().add(plateletLabel);
    }

    public void removePlatelet() {
        if (this.plateletLabel != null) {
            fieldGroup.getChildren().remove(this.plateletLabel);
            this.plateletLabel = null;
        }
    }


    public void removeCamelHorde() {
        if (this.camelHerdView != null) {
            fieldGroup.getChildren().remove(this.camelHerdView);
            this.camelHerdView = null;
        }
    }

    public CamelHerdView getCamelHorde() {
        return this.camelHerdView;
    }
}

