package cameldown.camelup.client.player.view.gamefield.racetracks;

import cameldown.camelup.client.player.model.Game;
import cameldown.camelup.client.player.view.gamefield.bettingslips.BettingSlipsHorizontalView;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.List;

public class RaceTrack {

    private static final double DEFAULT_CENTER_X = 100.0;
    private static final double DEFAULT_CENTER_Y = 100.0;
    private static final double DEFAULT_INNER_RADIUS = 220.0;
    private static final double DEFAULT_OUTER_RADIUS = 320.0;
    BettingSlipsHorizontalView containerBettingSlips = new BettingSlipsHorizontalView();
    private List<TrackField> fields;

    /**
     * Creates an oval racetrack with linear sidings and curved corners.
     *
     * @return A component grouping that includes the racing track paths.
     */
    public Group getRaceTrack(int numFields, Game game) {
        this.fields = new ArrayList<>(numFields);
        this.containerBettingSlips.updateGame(game);
        Group raceTrackGroup = getOvalRaceTrack(DEFAULT_CENTER_X, DEFAULT_CENTER_Y, DEFAULT_INNER_RADIUS, DEFAULT_OUTER_RADIUS, numFields);
        bindFieldsToGame(game);
        return raceTrackGroup;
    }

    public Group getOvalRaceTrack(double centerX, double centerY, double innerRadius, double outerRadius, int numFields) {

        Group raceTrackPane = new Group();

        Group lineGroup = new Group();
        Group fieldGroup = new Group();

        // Calculate lengths
        double curveLength = Math.PI * outerRadius; // Approximate length of the curved part (half the circumference)
        double desiredFieldLength = curveLength / (numFields / 2.0); // Approximate length per field in the curve
        double straightLength = desiredFieldLength * (numFields / 4.0); // Adjust straight length to keep field sizes similar
        double totalCurveLength = 2 * curveLength;
        double totalLength = 2 * straightLength + totalCurveLength;

        // Adjust the number of fields per section to balance the lengths more evenly
        int fieldsPerCurve = (int) Math.ceil((totalCurveLength / totalLength) * numFields / 2) * 2; // Make sure it's even
        int fieldsPerStraight = (numFields - fieldsPerCurve) / 2;

        // Correct any rounding errors to ensure the total number of fields is exactly numFields
        int totalAssignedFields = 2 * fieldsPerStraight + fieldsPerCurve;
        if (totalAssignedFields < numFields) {
            fieldsPerStraight++;
        }

        // Adjust the number of dividers to exactly match numFields
        double straightFieldSpacing = straightLength / fieldsPerStraight; // Adjust spacing to ensure all fields fit
        double curvedFieldSpacing = 180.0 / (fieldsPerCurve / 2);

        // Create inner and outer arcs for both ends of the track
        Arc innerLeftArc = new Arc(centerX - straightLength / 2, centerY, innerRadius, innerRadius, 90, 180);
        innerLeftArc.setType(ArcType.OPEN);
        innerLeftArc.setStroke(Color.BLACK);

        Arc outerLeftArc = new Arc(centerX - straightLength / 2, centerY, outerRadius, outerRadius, 90, 180);
        outerLeftArc.setType(ArcType.OPEN);
        outerLeftArc.setStroke(Color.BLACK);

        Shape leftArc = Shape.subtract(outerLeftArc, innerLeftArc);
        leftArc.setFill(Color.LIGHTGRAY);

        Arc innerRightArc = new Arc(centerX + straightLength / 2, centerY, innerRadius, innerRadius, 270, 180);
        innerRightArc.setType(ArcType.OPEN);
        innerRightArc.setStroke(Color.BLACK);

        Arc outerRightArc = new Arc(centerX + straightLength / 2, centerY, outerRadius, outerRadius, 270, 180);
        outerRightArc.setType(ArcType.OPEN);
        outerRightArc.setStroke(Color.BLACK);

        Shape rightArc = Shape.subtract(outerRightArc, innerRightArc);
        rightArc.setFill(Color.LIGHTGRAY);

        Rectangle top = new Rectangle(centerX - straightLength / 2, centerY - outerRadius, straightLength, outerRadius - innerRadius);
        Rectangle bottom = new Rectangle(centerX - straightLength / 2, centerY + innerRadius, straightLength, outerRadius - innerRadius);
        top.setFill(Color.LIGHTGRAY);
        bottom.setFill(Color.LIGHTGRAY);
        // Add shapes to the group
        raceTrackPane.getChildren().addAll(leftArc, rightArc, top, bottom);

        // Dividers for straight sections (top)
        for (int i = 0; i < (fieldsPerStraight); i++) { // Ensure all fields are divided evenly
            double x = centerX - straightLength / 2 + i * straightFieldSpacing;
            Line topDivider = new Line(x, centerY - outerRadius, x, centerY - innerRadius);
            if (i == 0) {
                topDivider.setStroke(Color.BLACK);
                topDivider.setStrokeWidth(3);
            } else {
                topDivider.setStroke(Color.BLACK);
            }
            lineGroup.getChildren().addAll(topDivider);

            Group topFieldGroup = new Group();
            topFieldGroup.setLayoutX(x + (straightFieldSpacing / 2));
            topFieldGroup.setLayoutY(centerY - ((outerRadius + innerRadius) / 2));
            TrackField topField = new TrackField(topFieldGroup);
            topField.setAngle(0);
            fields.add(topField);

            Text topNumber = new Text(String.valueOf(fields.size()));
            topNumber.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
            topNumber.setFill(Color.BLACK);
            double tw = topNumber.getLayoutBounds().getWidth();
            double th = topNumber.getLayoutBounds().getHeight();
            topNumber.setLayoutX(-tw / 2);
            topNumber.setLayoutY(-th / 2 + 30);
            topFieldGroup.getChildren().add(topNumber);

            fieldGroup.getChildren().addAll(topFieldGroup);
        }

        // Dividers for curved sections (right side)
        for (int i = 0; i <= ((fieldsPerCurve / 2) - 1); i++) {
            double rightAngle = 270 + i * curvedFieldSpacing;
            double middleRightFieldAngle = 270 + (i + 0.5) * curvedFieldSpacing;

            // Right curved section
            double[] innerRightCoords = calculatePosition(centerX + straightLength / 2, centerY, innerRadius, rightAngle);
            double[] outerRightCoords = calculatePosition(centerX + straightLength / 2, centerY, outerRadius, rightAngle);
            Line rightDivider = new Line(innerRightCoords[0], innerRightCoords[1], outerRightCoords[0], outerRightCoords[1]);
            rightDivider.setStroke(Color.BLACK);
            lineGroup.getChildren().add(rightDivider);

            double[] innerCamelRightCoords = calculatePosition(centerX + straightLength / 2, centerY, innerRadius, middleRightFieldAngle);
            double[] outerCamelRightCoords = calculatePosition(centerX + straightLength / 2, centerY, outerRadius, middleRightFieldAngle);


            double camelRightX = (innerCamelRightCoords[0] + outerCamelRightCoords[0]) / 2;
            double camelRightY = (innerCamelRightCoords[1] + outerCamelRightCoords[1]) / 2;

            Group rightFieldGroup = new Group();
            rightFieldGroup.setLayoutX(camelRightX);
            rightFieldGroup.setLayoutY(camelRightY);

            TrackField rightField = new TrackField(rightFieldGroup);
            fieldGroup.getChildren().addAll(rightFieldGroup);
            rightField.setAngle(rightAngle);
            fields.add(rightField);

            Text rightNumber = new Text(String.valueOf(fields.size()));
            rightNumber.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
            rightNumber.setFill(Color.BLACK);

            rightFieldGroup.getChildren().add(rightNumber);
            double tw = rightNumber.getLayoutBounds().getWidth();
            double th = rightNumber.getLayoutBounds().getHeight();
            rightNumber.setLayoutX(-tw / 2);
            rightNumber.setLayoutY(-th / 2 + 30);
        }

        // Dividers for straight sections (top)
        if ((numFields % 2) == 0) {
            for (int i = 1; i <= fieldsPerStraight; i++) { // Ensure all fields are divided evenly
                double x = centerX + straightLength / 2 - i * straightFieldSpacing;
                Line bottomDivider = new Line(x + straightFieldSpacing, centerY + innerRadius, x + straightFieldSpacing, centerY + outerRadius);
                bottomDivider.setStroke(Color.BLACK);
                lineGroup.getChildren().addAll(bottomDivider);

                Group bottomFieldGroup = new Group();
                bottomFieldGroup.setLayoutX(x + (straightFieldSpacing / 2));
                bottomFieldGroup.setLayoutY(centerY + ((outerRadius + innerRadius) / 2));
                TrackField bottomField = new TrackField(bottomFieldGroup);
                bottomField.setAngle(180);
                fields.add(bottomField);

                Text bottomNumber = new Text(String.valueOf(fields.size()));
                bottomNumber.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
                bottomNumber.setFill(Color.BLACK);

                bottomFieldGroup.getChildren().add(bottomNumber);
                double tw = bottomNumber.getLayoutBounds().getWidth();
                double th = bottomNumber.getLayoutBounds().getHeight();
                bottomNumber.setLayoutX(-tw / 2);
                bottomNumber.setLayoutY(-th / 2 + 30);
                fieldGroup.getChildren().addAll(bottomFieldGroup);
            }
        } else {
            double updatedStraightFieldSpacing = straightLength / (fieldsPerStraight - 1);
            for (int i = 1; i <= fieldsPerStraight; i++) {
                double xn = centerX + straightLength / 2 - i * updatedStraightFieldSpacing;
                Line bottomDivider = new Line(xn + updatedStraightFieldSpacing, centerY + innerRadius, xn + updatedStraightFieldSpacing, centerY + outerRadius);
                bottomDivider.setStroke(Color.BLACK);
                lineGroup.getChildren().add(bottomDivider);

                if (i < (fieldsPerStraight)) {
                    Group bottomFieldGroup = new Group();
                    bottomFieldGroup.setLayoutX(xn + (updatedStraightFieldSpacing / 2));
                    bottomFieldGroup.setLayoutY(centerY + (outerRadius + innerRadius) / 2);
                    TrackField bottomField = new TrackField(bottomFieldGroup);
                    bottomField.setAngle(180);
                    fields.add(bottomField);

                    Text bottomNumber = new Text(String.valueOf(fields.size()));
                    bottomNumber.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
                    bottomNumber.setFill(Color.BLACK);

                    bottomFieldGroup.getChildren().add(bottomNumber);
                    double tw = bottomNumber.getLayoutBounds().getWidth();
                    double th = bottomNumber.getLayoutBounds().getHeight();
                    bottomNumber.setLayoutX(-tw / 2);
                    bottomNumber.setLayoutY(-th / 2 + 30);
                    fieldGroup.getChildren().addAll(bottomFieldGroup);
                }
            }
        }
        // Dividers for curved sections (left side)
        for (int i = 0; i <= ((fieldsPerCurve / 2) - 1); i++) {
            double leftAngle = 90 + i * curvedFieldSpacing;
            double middleLeftFieldAngle = 90 + (i + 0.5) * curvedFieldSpacing;

            // Left curved section
            double[] innerLeftCoords = calculatePosition(centerX - straightLength / 2, centerY, innerRadius, leftAngle);
            double[] outerLeftCoords = calculatePosition(centerX - straightLength / 2, centerY, outerRadius, leftAngle);
            Line leftDivider = new Line(innerLeftCoords[0], innerLeftCoords[1], outerLeftCoords[0], outerLeftCoords[1]);
            leftDivider.setStroke(Color.BLACK);
            lineGroup.getChildren().add(leftDivider);

            double[] innerCamelLeftCoords = calculatePosition(centerX - straightLength / 2, centerY, innerRadius, middleLeftFieldAngle);
            double[] outerCamelLeftCoords = calculatePosition(centerX - straightLength / 2, centerY, outerRadius, middleLeftFieldAngle);

            double camelLeftX = (innerCamelLeftCoords[0] + outerCamelLeftCoords[0]) / 2;
            double camelLeftY = (innerCamelLeftCoords[1] + outerCamelLeftCoords[1]) / 2;


            Group leftFieldGroup = new Group();
            leftFieldGroup.setLayoutX(camelLeftX);
            leftFieldGroup.setLayoutY(camelLeftY);

            TrackField leftField = new TrackField(leftFieldGroup);
            fieldGroup.getChildren().addAll(leftFieldGroup);
            leftField.setAngle(leftAngle);
            fields.add(leftField);
            Text leftNumber = new Text(String.valueOf(fields.size()));
            leftNumber.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
            leftNumber.setFill(Color.BLACK);

            leftFieldGroup.getChildren().add(leftNumber);
            double tw = leftNumber.getLayoutBounds().getWidth();
            double th = leftNumber.getLayoutBounds().getHeight();
            leftNumber.setLayoutX(-tw / 2);
            leftNumber.setLayoutY(-th / 2 + 30);

        }

        containerBettingSlips.setLayoutX(centerX - straightLength / 2);
        containerBettingSlips.setLayoutY(centerY - innerRadius);
        containerBettingSlips.setPrefHeight(innerRadius * 2);
        containerBettingSlips.setPrefWidth(straightLength);

        raceTrackPane.getChildren().addAll(containerBettingSlips, lineGroup, fieldGroup);
        return raceTrackPane;
    }

    /**
     * Calculates the position on a circle given the radius and angle.
     *
     * @param centerX     The x-coordinate of the center of the circle.
     * @param centerY     The y-coordinate of the center of the circle.
     * @param radius      The radius of the circle.
     * @param angleDegree The angle in degrees.
     * @return A double array where index 0 is x and index 1 is y.
     */
    private double[] calculatePosition(double centerX, double centerY, double radius, double angleDegree) {
        double angleRad = Math.toRadians(angleDegree);
        double x = radius * Math.cos(angleRad) + centerX;
        double y = radius * Math.sin(angleRad) + centerY;
        return new double[]{x, y};
    }

    private void bindFieldsToGame(Game game) {
        for (int i = 0; i < game.gameFields.size(); i++) {
            fields.get(i).bindToGameField(game.gameFields.get(i), fields);
        }
    }

}
