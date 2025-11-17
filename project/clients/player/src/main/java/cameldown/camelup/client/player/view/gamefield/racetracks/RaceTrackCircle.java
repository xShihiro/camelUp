package cameldown.camelup.client.player.view.gamefield.racetracks;

import cameldown.camelup.client.player.model.Game;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Shape;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.List;

public class RaceTrackCircle extends Group {
    private static final double DEFAULT_CENTER_X = 180.0;
    private static final double DEFAULT_CENTER_Y = 100.0;
    private static final double DEFAULT_INNER_RADIUS = 220.0;
    private static final double DEFAULT_OUTER_RADIUS = 320.0;
    private final List<TrackField> fields;


    /**
     * Creates a circle racetrack.
     *
     * @param numFields Number of fields to divide the track.
     */
    public RaceTrackCircle(int numFields, Game game) {
        this(DEFAULT_CENTER_X, DEFAULT_CENTER_Y, DEFAULT_INNER_RADIUS, DEFAULT_OUTER_RADIUS, numFields);
        bindFieldsToGame(game);
    }

    public RaceTrackCircle(double centerX, double centerY, double innerRadius, double outerRadius, int numFields) {
        this.fields = new ArrayList<>(numFields);
        Circle innerCircle = new Circle(centerX, centerY, innerRadius);
        Circle outerCircle = new Circle(centerX, centerY, outerRadius);

        Shape raceTrack = Shape.subtract(outerCircle, innerCircle);
        raceTrack.setFill(Color.LIGHTGRAY);
        this.getChildren().addAll(raceTrack);

        double angle = 360.0 / numFields;
        for (int i = 0; i < numFields; i++) {
            double fieldAngle = angle * i;
            double startX = innerCircle.getRadius() * Math.cos(Math.toRadians((angle * i) + 270)) + innerCircle.getCenterX();
            double startY = innerCircle.getRadius() * Math.sin(Math.toRadians((angle * i) + 270)) + innerCircle.getCenterY();
            double endX = outerCircle.getRadius() * Math.cos(Math.toRadians((angle * i) + 270)) + outerCircle.getCenterX();
            double endY = outerCircle.getRadius() * Math.sin(Math.toRadians((angle * i) + 270)) + outerCircle.getCenterY();
            Line line = new Line(startX, startY, endX, endY);
            if (i == 0) {
                line.setStroke(Color.BLUE);
                line.setStrokeWidth(3);
            }
            this.getChildren().add(line);

            Group fieldGroup = new Group();
            double fieldCenterX = (innerCircle.getRadius() + outerCircle.getRadius()) / 2 * Math.cos(Math.toRadians((angle * i) + 270 - (angle / 2))) + centerX;
            double fieldCenterY = (innerCircle.getRadius() + outerCircle.getRadius()) / 2 * Math.sin(Math.toRadians((angle * i) + 270 - (angle / 2))) + centerY;
            fieldGroup.setLayoutX(fieldCenterX - fieldGroup.getBoundsInLocal().getWidth() / 2);
            fieldGroup.setLayoutY(fieldCenterY - fieldGroup.getBoundsInLocal().getHeight() / 2);
            this.getChildren().add(fieldGroup);

            TrackField field = new TrackField(fieldGroup);
            field.setAngle(fieldAngle + 270);
            fields.add(field);

            Text fieldNumber = new Text(String.valueOf(i + 1));
            fieldNumber.setFill(Color.BLACK);
            fieldNumber.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
            fieldGroup.getChildren().add(fieldNumber);

            double textRadius = innerCircle.getRadius() + 120;
            fieldNumber.setFill(Color.BLACK);
            fieldNumber.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

            double textCenterX = textRadius * Math.cos(Math.toRadians(fieldAngle + 270 + angle / 2)) + centerX;
            double textCenterY = textRadius * Math.sin(Math.toRadians(fieldAngle + 270 + angle / 2)) + centerY + 15;

            double textWidth = fieldNumber.getLayoutBounds().getWidth();
            double textHeight = fieldNumber.getLayoutBounds().getHeight();
            fieldNumber.setLayoutX(textCenterX - textWidth / 2.0);
            fieldNumber.setLayoutY(textCenterY - textHeight / 2.0);

            this.getChildren().add(fieldNumber);
        }
        fields.add(fields.removeFirst());
    }

    private void bindFieldsToGame(Game game) {
        for (int i = 0; i < game.gameFields.size(); i++) {
            fields.get(i).bindToGameField(game.gameFields.get(i), fields);
        }
    }


}

