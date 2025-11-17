package cameldown.camelup.client.player.view.gamefield;

import cameldown.camelup.client.player.controller.GameController;
import cameldown.camelup.client.player.model.*;
import cameldown.camelup.client.player.model.enums.GamePhase;
import cameldown.camelup.client.player.model.enums.MovingDirection;
import cameldown.camelup.client.player.view.ServerConnectView;
import cameldown.camelup.client.player.view.gamefield.bettingslips.BettingSlipsGridView;
import cameldown.camelup.client.player.view.gamefield.bettingslips.BettingSlipsHorizontalView;
import cameldown.camelup.client.player.view.gamefield.bettingslips.BettingSlipsVerticalView;
import cameldown.camelup.client.player.view.gamefield.dice.DiceHorizontalView;
import cameldown.camelup.client.player.view.gamefield.dice.DiceVerticalView;
import cameldown.camelup.client.player.view.gamefield.racetracks.RaceTrack;
import cameldown.camelup.client.player.view.gamefield.racetracks.RaceTrackCircle;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.NumberBinding;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

public class GameView {

    private final Stage primaryStage;
    private final Lobby model;
    private final HBox container = new HBox(20);
    private final VBox containerLeft = new VBox(10);
    private final IntegerProperty timeToPlay = new SimpleIntegerProperty();
    private final BettingSlipsVerticalView containerWettscheinVBox = new BettingSlipsVerticalView();
    private final BettingSlipsHorizontalView containerWettscheinHBox = new BettingSlipsHorizontalView();
    private final BettingSlipsGridView containerWettscheinGrit = new BettingSlipsGridView();
    private final PlayersView containerPlayer = new PlayersView(this);
    private final DiceHorizontalView containerDiceHbox = new DiceHorizontalView();
    private final DiceVerticalView containerDiceVbox = new DiceVerticalView();
    private final PlateletAbstractView containerPlatelet = new PlateletAbstractView();
    private final PlayerBetsView containerPlayerBetsView = new PlayerBetsView();
    private final Game game;
    int pausedTimerMin = -1;
    int pausedTimerSek = -1;
    private GameController gameController;
    private Timeline countdown;
    private Timeline countdownMaxPlayingTime;
    private boolean hasPlayerCardInThisRound = true;

    public GameView(Game game, Lobby model, Stage primaryStage, GameController gameController) {
        this.game = game;
        this.model = model;
        this.primaryStage = primaryStage;
        this.gameController = gameController;
        game.getDice().addListener((javafx.collections.ListChangeListener<Dice>) change -> {
            while (change.next()) {
                if (game.getDice().isEmpty()) {
                    hasPlayerCardInThisRound = true;
                }
            }
        });
    }

    public Scene getScene() {
        Rectangle2D screenBounds = Screen.getPrimary().getBounds();
        double screenWidth = screenBounds.getWidth();
        double screenHeight = screenBounds.getHeight();

        container.setAlignment(Pos.TOP_LEFT);
        container.setPadding(new Insets(20));
        container.setMaxWidth(primaryStage.getWidth());
        container.setMaxHeight(primaryStage.getHeight());
        container.setBackground(new Background(new BackgroundFill(Color.web("F89654"), new CornerRadii(0), Insets.EMPTY)));

        containerLeft.setAlignment(Pos.TOP_LEFT);
        containerLeft.setPadding(new Insets(5));
        containerLeft.setMaxWidth(300);
        containerLeft.setMaxHeight(890);

        VBox containerRight = new VBox(20);
        containerRight.setAlignment(Pos.TOP_LEFT);
        containerRight.setPadding(new Insets(20));
        containerRight.setMaxWidth(700);
        containerRight.setMaxHeight(890);
        containerRight.setBackground(new Background(new BackgroundFill(Color.web("F89654"), new CornerRadii(20), Insets.EMPTY)));

        VBox containerMiddelAbstract = new VBox(20);
        containerMiddelAbstract.setAlignment(Pos.TOP_LEFT);
        containerMiddelAbstract.setPadding(new Insets(20));
        containerMiddelAbstract.setMaxWidth(700);
        containerMiddelAbstract.setMaxHeight(890);
        containerMiddelAbstract.setBackground(new Background(new BackgroundFill(Color.web("F89654"), new CornerRadii(20), Insets.EMPTY)));

        VBox containerPlayerAndTime = new VBox(5);
        containerPlayerAndTime.setAlignment(Pos.CENTER);
        containerPlayerAndTime.setPadding(new Insets(5));
        containerPlayerAndTime.setMaxWidth(300);
        containerPlayerAndTime.setBackground(new Background(new BackgroundFill(Color.web("F1D683"), new CornerRadii(20), Insets.EMPTY)));

        VBox turnStatusBox = new VBox();
        turnStatusBox.setStyle(
            "-fx-font-size: 20px;"
                + "-fx-background-color: #FEF8D6;"
                + "-fx-text-fill: black;"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 15;"
        );
        turnStatusBox.setAlignment(Pos.CENTER);
        turnStatusBox.setPadding(new Insets(10));
        turnStatusBox.setMaxWidth(Double.MAX_VALUE);

        Label turnStatusLabel = new Label();
        turnStatusLabel.textProperty().bind(Bindings.createStringBinding(() -> {
                if (game.itsMyTurnProperty().get()) {
                    return "Du bist am Zug!";
                } else if (game.joinedAsPlayerProperty().not().get()) {
                    return "Du bist Beobachter.";
                } else {
                    return "Nicht dein Zug.";
                }
            }, game.itsMyTurnProperty(), game.joinedAsPlayerProperty()
        ));
        turnStatusLabel.textFillProperty().bind(
            Bindings.when(game.itsMyTurnProperty())
                .then(Color.GREEN)
                .otherwise(Color.BLACK)
        );

        turnStatusBox.getChildren().add(turnStatusLabel);

        containerPlayerAndTime.getChildren().add(turnStatusBox);

        ImageView timeImage = new ImageView(new Image(getClass().getResource("/images/fieldIcons/hourglass.png").toExternalForm()));
        timeImage.setFitWidth(40);
        timeImage.setFitHeight(40);
        timeImage.setPreserveRatio(true);

        Label timeLabel = new Label();
        HBox.setHgrow(timeLabel, Priority.ALWAYS);
        timeLabel.setMaxWidth(Double.MAX_VALUE);
        timeLabel.setAlignment(Pos.CENTER);
        timeLabel.setStyle("-fx-font-size: 20px ;-fx-font-weight: bold; -fx-text-fill: #000000;");

        HBox containerTimeLeft = new HBox();
        containerTimeLeft.setAlignment(Pos.CENTER);
        containerTimeLeft.setMaxHeight(50);
        containerTimeLeft.setMaxWidth(300);
        containerTimeLeft.setPadding(new Insets(10));

        containerTimeLeft.getChildren().addAll(timeImage, timeLabel);

        NumberBinding secondsBinding = game.reflectionPeriodSeconds();
        timeLabel.textProperty().bind(Bindings.createStringBinding(
            () -> {
                int seconds = secondsBinding.intValue();
                if (game.getStateProperty().getValue() == GamePhase.VISUALIZING) {
                    return "Visualisieren";
                } else if (game.getStateProperty().getValue() == GamePhase.PAUSED) {
                    return "Pausiert";
                } else if (game.getStateProperty().getValue() == GamePhase.CREATED) {
                    return "Erstellt";
                } else {
                    return seconds > 0 ? seconds + " sek" : "Bedenkzeit abgelaufen!";
                }
            },
            secondsBinding
        ));

        countdown = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            if (game.getReflectionPeriod() > 0) {
                game.setReflectionPeriod(game.getReflectionPeriod() - 1000);
            }
        }));
        countdown.setCycleCount(Timeline.INDEFINITE);
        gameController.setActiveCountdown(countdown);
        countdown.play();

        Label maxTimeLabel = new Label();
        HBox.setHgrow(maxTimeLabel, Priority.ALWAYS);
        maxTimeLabel.setMaxWidth(Double.MAX_VALUE);
        maxTimeLabel.setAlignment(Pos.CENTER);
        maxTimeLabel.setStyle("-fx-font-size: 20px ;-fx-font-weight: bold; -fx-text-fill: #000000;");

        NumberBinding secondsBindingMaxPlayingTime = game.playTimeRemainingSeconds();
        maxTimeLabel.textProperty().bind(Bindings.createStringBinding(
            () -> {
                int seconds = secondsBindingMaxPlayingTime.intValue();
                int minuten = seconds / 60;
                int second = seconds % 60;
                if (game.getStateProperty().getValue() == GamePhase.PAUSED) {
                    if (pausedTimerMin == -1 && pausedTimerSek == -1) {
                        pausedTimerMin = minuten;
                        pausedTimerSek = second;
                    }
                    if (game.maxGameDuration % 60 < 10 && pausedTimerSek < 10) {
                        return pausedTimerMin + ":0" + pausedTimerSek + " min von " + game.maxGameDuration / 60000 + ":0" + game.maxGameDuration % 60 + " min";
                    } else if (game.maxGameDuration % 60 >= 10 && pausedTimerSek < 10) {
                        return pausedTimerMin + ":0" + pausedTimerSek + " min von " + game.maxGameDuration / 60000 + ":" + game.maxGameDuration % 60 + " min";
                    } else if (game.maxGameDuration % 60 < 10 && pausedTimerSek >= 10) {
                        return pausedTimerMin + ":" + pausedTimerSek + " min von " + game.maxGameDuration / 60000 + ":0" + game.maxGameDuration % 60 + " min";
                    } else {
                        return pausedTimerMin + ":" + pausedTimerSek + " min von " + game.maxGameDuration / 60000 + ":" + game.maxGameDuration % 60 + " min";
                    }
                } else if (game.getStateProperty().getValue() == GamePhase.CREATED) {
                    if (game.maxGameDuration % 60 < 10) {
                        return "0 s von " + game.maxGameDuration / 60000 + ":0" + game.maxGameDuration % 60 + " min";
                    } else {
                        return "0 s von " + game.maxGameDuration / 60000 + ":" + game.maxGameDuration % 60 + " min";
                    }
                } else {
                    pausedTimerMin = -1;
                    pausedTimerSek = -1;
                    if (game.maxGameDuration % 60 < 10 && second < 10) {
                        return minuten + ":0" + second + " min von " + game.maxGameDuration / 60000 + ":0" + game.maxGameDuration % 60 + " min";
                    } else if (game.maxGameDuration % 60 >= 10 && second < 10) {
                        return minuten + ":0" + second + " min von " + game.maxGameDuration / 60000 + ":" + game.maxGameDuration % 60 + " min";
                    } else if (game.maxGameDuration % 60 < 10 && second >= 10) {
                        return minuten + ":" + second + " min von " + game.maxGameDuration / 60000 + ":0" + game.maxGameDuration % 60 + " min";
                    } else {
                        return minuten + ":" + second + " min von " + game.maxGameDuration / 60000 + ":" + game.maxGameDuration % 60 + " min";
                    }
                }
            },
            secondsBindingMaxPlayingTime
        ));

        countdownMaxPlayingTime = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            if (game.getPlayTimeRemaining() <= game.maxGameDuration) {
                game.setPlayTimeRemaining(game.getPlayTimeRemaining() + 1000);
            }
        }));
        countdownMaxPlayingTime.setCycleCount(Timeline.INDEFINITE);
        gameController.setActiveCountdownDuration(countdownMaxPlayingTime);
        countdownMaxPlayingTime.play();

        Label maxRoundLabel = new Label();
        maxRoundLabel.textProperty().bind(Bindings.concat("Zug ").concat(game.turnsProperty().add(1)).concat(" von " + game.maxStages));
        HBox.setHgrow(maxRoundLabel, Priority.ALWAYS);
        maxRoundLabel.setMaxWidth(Double.MAX_VALUE);
        maxRoundLabel.setAlignment(Pos.CENTER);
        maxRoundLabel.setStyle("-fx-font-size: 20px ;-fx-font-weight: bold; -fx-text-fill: #000000;");

        Button backToLobby = new Button("<- Lobby");
        backToLobby.setPrefHeight(40);
        HBox.setHgrow(backToLobby, Priority.ALWAYS);
        backToLobby.setMaxWidth(Double.MAX_VALUE);
        backToLobby.setAlignment(Pos.CENTER);
        backToLobby.setStyle("-fx-font-size: 20px ;-fx-background-color: #FEF8D6; -fx-text-fill: black; -fx-font-weight: bold; -fx-background-radius: 15;");
        backToLobby.setOnAction(e -> gameController.returnToLobby());

        VBox buttonSpacing = new VBox();
        buttonSpacing.setPrefHeight(15);

        VBox movesWrapper = new VBox();
        movesWrapper.setSpacing(25);

        Button rollDice = new Button("Würfeln");
        rollDice.disableProperty().bind(game.itsMyTurnProperty().not().or(game.joinedAsPlayerProperty().not()));

        rollDice.setPrefHeight(40);
        HBox.setHgrow(rollDice, Priority.ALWAYS);
        rollDice.setMaxWidth(Double.MAX_VALUE);
        rollDice.setAlignment(Pos.CENTER);
        rollDice.setStyle("-fx-font-size: 20px; -fx-background-color: #FEF8D6; -fx-text-fill: black; -fx-font-weight: bold; -fx-background-radius: 15;");
        rollDice.setOnAction(e -> {
            if (game.getStatus() != GamePhase.PLAYING) {
                showAlert("Falsche GamePhase", "Es kann nur bei GamePhase Playing gewürfelt werden.");
                return;
            }
            gameController.rollDice();
        });


        VBox placePlayerCardWrapper = new VBox();
        placePlayerCardWrapper.setStyle("-fx-font-size: 20px; -fx-background-color: #FEF8D6; -fx-text-fill: black; -fx-font-weight: bold; -fx-background-radius: 15;");
        placePlayerCardWrapper.setAlignment(Pos.CENTER);
        placePlayerCardWrapper.setSpacing(5);
        placePlayerCardWrapper.setPadding(new Insets(10, 0, 0, 0));

        Label placePlayerCardHeading = new Label("Zuschauerplättchen setzen:");

        HBox placePlayerCard = new HBox();
        placePlayerCard.setPrefHeight(60);
        HBox.setHgrow(placePlayerCard, Priority.ALWAYS);
        placePlayerCard.setMaxWidth(Double.MAX_VALUE);
        placePlayerCard.setAlignment(Pos.CENTER);
        placePlayerCard.setSpacing(5);
        placePlayerCard.setPadding(new Insets(10, 10, 10, 10));

        Label placePlayerCardLabel = new Label("Feld-Nr.:");
        placePlayerCardLabel.setPrefHeight(40);

        TextField placePlayerCardTextField = new TextField();
        placePlayerCardTextField.setPrefHeight(40);
        placePlayerCardTextField.setPrefWidth(60);
        HBox.setHgrow(placePlayerCardTextField, Priority.ALWAYS);
        placePlayerCardTextField.setMaxWidth(Double.MAX_VALUE);
        placePlayerCardTextField.setStyle("-fx-font-size: 20px; -fx-text-fill: black; -fx-font-weight: bold; -fx-background-radius: 15;");
        placePlayerCardTextField.disableProperty().bind(game.itsMyTurnProperty().not().or(game.joinedAsPlayerProperty().not()));

        Button placeReverseCardButton = new Button("-1");
        placeReverseCardButton.setPrefHeight(60);
        placeReverseCardButton.setStyle("-fx-font-size: 17px; -fx-background-color: #ffe86d; -fx-text-fill: black; -fx-font-weight: bold; -fx-background-radius: 15;");
        placeReverseCardButton.disableProperty().bind(game.itsMyTurnProperty().not().or(game.joinedAsPlayerProperty().not()));

        Button placeForwardCardButton = new Button("+1");
        placeForwardCardButton.setPrefHeight(60);
        placeForwardCardButton.setStyle("-fx-font-size: 17px; -fx-background-color: #ffe86d; -fx-text-fill: black; -fx-font-weight: bold; -fx-background-radius: 15;");
        placeForwardCardButton.disableProperty().bind(game.itsMyTurnProperty().not().or(game.joinedAsPlayerProperty().not()));

        placeReverseCardButton.setOnAction(e -> {
            if (game.getDice().isEmpty()) {
                hasPlayerCardInThisRound = true;
            }

            String text = placePlayerCardTextField.getText();
            int input;
            try {
                input = Integer.parseInt(text);
            } catch (NumberFormatException ex) {
                showAlert("Falsche Feldnummer", "Die Nummer des Feldes muss eine ganze Zahl zwischen 1 und " + (game.getFieldAmount()) + " sein.");
                return;
            }
            if (input <= 1 || input > game.getFieldAmount()) {
                showAlert("Falsche Feldnummer", "Die Nummer des Feldes muss eine ganze Zahl zwischen 1 und " + (game.getFieldAmount()) + " sein.");
                return;
            }
            if (game.getStatus() != GamePhase.PLAYING) {
                showAlert("Falsche GamePhase", "Zuschauerplättchen kann nur bei GamePhase Playing gesetzt werden.");
                return;
            }

            if (!hasPlayerCardInThisRound) {
                showAlert("Fehlendes Zuschauerplättchen", "Zuschauerplättchen für diese Runde bereits gesetzt.");
                return;
            }

            int fieldID = input - 1;
            GameField targetField = game.getFieldById(fieldID);
            if (targetField == null || targetField.hasCamels() || targetField.isIsPlateletSet()) {
                showAlert("Feld ungültig", "Feld muss leer sein, um ein Zuschauerplättchen zu platzieren.");
                return;
            }
            if (input != 1) {
                GameField targetFieldMinus = game.getFieldById(input - 2);
                if (targetFieldMinus.isIsPlateletSet()) {
                    showAlert("Feld ungültig", "Zuschauerplättchen darf nicht auf ein Feld gelegt werden, wenn links oder rechts daneben bereits ein anderes Zuschauerplättchen liegt.");
                    return;
                }
            }
            if (input != game.getFieldAmount() + 1) {
                GameField targetFieldPlus = game.getFieldById(input);
                if (targetFieldPlus.isIsPlateletSet()) {
                    showAlert("Feld ungültig", "Zuschauerplättchen darf nicht auf ein Feld gelegt werden, wenn links oder rechts daneben bereits ein anderes Zuschauerplättchen liegt.");
                    return;
                }
            }

            gameController.placePlayerCard(fieldID, MovingDirection.BACKWARD);
            hasPlayerCardInThisRound = false;
            placePlayerCardTextField.clear();
        });


        placeForwardCardButton.setOnAction(e -> {
            if (game.getDice().isEmpty()) {
                hasPlayerCardInThisRound = true;
            }
            if (!hasPlayerCardInThisRound) {
                showAlert("Fehlendes Zuschauerplättchen", "Zuschauerplättchen für diese Runde bereits gesetzt.");
                return;
            }
            String text = placePlayerCardTextField.getText();
            int input;
            try {
                input = Integer.parseInt(text);
            } catch (NumberFormatException ex) {
                showAlert("Falsche Feldnummer", "Die Nummer des Feldes muss eine ganze Zahl zwischen 1 und " + (game.getFieldAmount()) + " sein.");
                return;
            }
            if (input <= 1 || input > game.getFieldAmount()) {
                showAlert("Falsche Feldnummer", "Die Nummer des Feldes muss eine ganze Zahl zwischen 1 und " + (game.getFieldAmount()) + " sein.");
                return;
            }
            if (game.getStatus() != GamePhase.PLAYING) {
                showAlert("Falsche GamePhase", "Zuschauerplättchen kann nur bei GamePhase Playing gesetzt werden.");
                return;
            }
            int fieldID = input - 1;
            GameField targetField = game.getFieldById(fieldID);
            if (targetField == null || targetField.hasCamels() || targetField.isIsPlateletSet()) {
                showAlert("Feld ungültig", "Feld muss leer sein, um ein Zuschauerplättchen zu platzieren.");
                return;
            }
            if (input != 1) {
                GameField targetFieldMinus = game.getFieldById(input - 2);
                if (targetFieldMinus.isIsPlateletSet()) {
                    showAlert("Feld ungültig", "Zuschauerplättchen darf nicht auf ein Feld gelegt werden, wenn links oder rechts daneben bereits ein anderes Zuschauerplättchen liegt.");
                    return;
                }
            }
            if (input != game.getFieldAmount() + 1) {
                GameField targetFieldPlus = game.getFieldById(input);
                if (targetFieldPlus.isIsPlateletSet()) {
                    showAlert("Feld ungültig", "Zuschauerplättchen darf nicht auf ein Feld gelegt werden, wenn links oder rechts daneben bereits ein anderes Zuschauerplättchen liegt.");
                    return;
                }
            }
            gameController.placePlayerCard(input - 1, MovingDirection.FORWARD);
            placePlayerCardTextField.clear();
            hasPlayerCardInThisRound = false;
        });


        placePlayerCard.getChildren().addAll(placePlayerCardLabel, placePlayerCardTextField, placeReverseCardButton, placeForwardCardButton);
        placePlayerCardWrapper.getChildren().addAll(placePlayerCardHeading, placePlayerCard);
        movesWrapper.getChildren().addAll(rollDice, placePlayerCardWrapper);

        containerPlayer.updateGame(game);
        containerPlayerAndTime.getChildren().addAll(containerPlayer, containerTimeLeft, maxTimeLabel, maxRoundLabel, backToLobby, buttonSpacing, movesWrapper);

        HBox endBettingHBox = new HBox(20);
        endBettingHBox.setAlignment(Pos.CENTER);
        endBettingHBox.setMaxWidth(Double.MAX_VALUE);
        EndBettingView winner = new EndBettingView("Gewinner");
        EndBettingView loser = new EndBettingView("Verlierer");
        winner.updateGame(game.endBetWinner);
        loser.updateGame(game.endBetLoser);
        HBox.setHgrow(winner, Priority.ALWAYS);
        winner.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(loser, Priority.ALWAYS);
        loser.setMaxWidth(Double.MAX_VALUE);
        endBettingHBox.getChildren().addAll(winner, loser);

        containerLeft.getChildren().addAll(containerPlayerAndTime);

        StackPane stackPane = new StackPane();

        if (game.getFieldAmount() < 12 && game.getCamelAmount() < 12) {

            RaceTrackCircle raceTrackCircleGroup = new RaceTrackCircle(game.getFieldAmount(), game);

            containerWettscheinVBox.updateGame(game);
            containerDiceHbox.updateGame(game);

            containerLeft.getChildren().addAll(containerDiceHbox, endBettingHBox);

            container.getChildren().addAll(containerWettscheinVBox, raceTrackCircleGroup);

        } else if (game.getFieldAmount() <= 32 && game.getCamelAmount() < 32) {
            RaceTrack raceTrack = new RaceTrack();
            Group raceTrackGroup = raceTrack.getRaceTrack(game.getFieldAmount(), game);

            StackPane.setAlignment(raceTrackGroup, Pos.CENTER);
            stackPane.getChildren().addAll(raceTrackGroup);

            BettingSlipsHorizontalView bettingSlipHorizontal = new BettingSlipsHorizontalView();
            bettingSlipHorizontal.updateGame(game);

            containerWettscheinHBox.updateGame(game);
            containerDiceHbox.updateGame(game);

            containerLeft.getChildren().addAll(containerDiceHbox, endBettingHBox);
            containerRight.getChildren().addAll(raceTrackGroup);
            container.getChildren().addAll(containerRight);

        } else {

            containerWettscheinGrit.updateGame(game);
            containerDiceVbox.updateGame(game);
            containerPlatelet.updateGame(game);

            containerLeft.getChildren().add(endBettingHBox);
            containerMiddelAbstract.getChildren().addAll(containerDiceVbox, containerPlatelet);
            container.getChildren().addAll(containerMiddelAbstract, containerWettscheinGrit);
        }

        container.getChildren().add(0, containerLeft);

        Scene scene = new Scene(container, screenWidth, screenHeight);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

        return scene;
    }

    public void dispose() {
        if (countdown != null) {
            countdown.stop();
            countdown = null;
        }
        container.getChildren().clear();
        gameController = null;
        System.out.println("GameView was disposed");
    }

    public void showBet(Game game, GamePlayer player) {
        updatePlayerBets(containerPlayerBetsView);
        containerPlayerBetsView.updateGame(game, player);
    }

    public void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
        stage.getIcons().add(new Image(getClass().getResource("/images/icons/dromedar_up.png").toExternalForm()));

        alert.show();
    }

    public void hideBet() {
        containerLeft.getChildren().remove(containerPlayerBetsView);
    }

    private void updatePlayerBets(Node newNode) {
        ObservableList<Node> children = containerLeft.getChildren();
        Boolean isSmallField = children.size() == 3 && game.getFieldAmount() <= 32 && game.getCamelAmount() < 25;
        Boolean isLangeField = children.size() == 2 && (game.getFieldAmount() > 32 || game.getCamelAmount() > 24);
        if (isSmallField || isLangeField) {
            children.add(newNode);
        } else {
            if (!children.contains(newNode)) {
                children.removeLast();
                children.add(newNode);
            }
        }
    }
}
