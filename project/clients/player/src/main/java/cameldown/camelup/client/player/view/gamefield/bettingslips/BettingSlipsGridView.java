package cameldown.camelup.client.player.view.gamefield.bettingslips;

import cameldown.camelup.client.player.model.GamePlayer;
import cameldown.camelup.client.player.model.enums.GamePhase;
import cameldown.camelup.client.player.view.ServerConnectView;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.collections.ObservableList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import cameldown.camelup.client.player.controller.GameController;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Callback;
import cameldown.camelup.client.player.model.Camel;
import cameldown.camelup.client.player.model.Game;

import java.util.*;

public class BettingSlipsGridView extends VBox{
    private Game game;
    private GameController gameController;
    private Camel expandedCamel = null;

    private static final Map<Integer, Set<Integer>> finalBetsByPlayer = new HashMap<>();

    private static boolean hasFinalBetForCamel(int playerId, int camelId) {
        if (!finalBetsByPlayer.containsKey(playerId)) {
            finalBetsByPlayer.put(playerId, new HashSet<>());
        }
        return finalBetsByPlayer.get(playerId).contains(camelId);
    }

    private static void placeFinalBetForCamel(int playerId, int camelId) {
        if (!finalBetsByPlayer.containsKey(playerId)) {
            finalBetsByPlayer.put(playerId, new HashSet<>());
        }
        finalBetsByPlayer.get(playerId).add(camelId);
    }


    protected ListView<Camel> camelListView;
    private static final Image GOLD_COIN_IMAGE = new Image(BettingSlipsGridView.class.getResource("/images/fieldIcons/coins/GoldCoin.png").toExternalForm());

    public BettingSlipsGridView() {
        super(10);

        HBox titleBets = new HBox(50);
        titleBets.setPadding(new Insets(0, 0, 0, 10));
        Label titleCamelID = new Label("Kamel-ID:  ");
        HBox.setHgrow(titleCamelID, Priority.ALWAYS);
        titleCamelID.setMaxWidth(Double.MAX_VALUE);
        titleCamelID.setAlignment(Pos.CENTER);
        titleCamelID.setStyle("-fx-font-size: 20px ;-fx-font-weight: bold; -fx-text-fill: #000000;");
        Label titlePosition = new Label("Feld Position:");
        HBox.setHgrow(titlePosition, Priority.ALWAYS);
        titlePosition.setMaxWidth(Double.MAX_VALUE);
        titlePosition.setAlignment(Pos.CENTER);
        titlePosition.setStyle("-fx-font-size: 20px ;-fx-font-weight: bold; -fx-text-fill: #000000;");
        Label titleHerdPosition = new Label("Herden Position:");
        HBox.setHgrow(titleHerdPosition, Priority.ALWAYS);
        titleHerdPosition.setMaxWidth(Double.MAX_VALUE);
        titleHerdPosition.setAlignment(Pos.CENTER);
        titleHerdPosition.setStyle("-fx-font-size: 20px ;-fx-font-weight: bold; -fx-text-fill: #000000;");
        Label titleCoinAmount = new Label("Wettscheine:");
        HBox.setHgrow(titleCoinAmount, Priority.ALWAYS);
        titleCoinAmount.setMaxWidth(Double.MAX_VALUE);
        titleCoinAmount.setAlignment(Pos.CENTER);
        titleCoinAmount.setStyle("-fx-font-size: 20px ;-fx-font-weight: bold; -fx-text-fill: #000000;");
        titleBets.getChildren().addAll(titleCamelID, titlePosition, titleHerdPosition, titleCoinAmount);

        this.camelListView = new ListView<Camel>();
        this.camelListView.setStyle("-fx-background-color: transparent;");

        camelListView.setCellFactory(new Callback<ListView<Camel>, ListCell<Camel>>(){
            @Override
            public ListCell<Camel> call(ListView<Camel> camelView) {
                return new CamelCell();
            }
        });
        camelListView.setPrefHeight(760);
        camelListView.setMaxHeight(770);

        this.getChildren().addAll(titleBets, camelListView);
    }

    public void updateGame(Game game) {
        this.game = game;
        ObservableList<Camel> camelObservableList = game.camels;
        game.bettingSlipsUpdatedProperty().addListener((observable, oldValue, newValue) -> {
            Platform.runLater(() -> {camelListView.refresh();
            });
        });
        SortedList<Camel> sortedList = new SortedList<>(camelObservableList, Comparator.comparingInt(
                camel -> -(camel.getFieldID() * game.camels.size() + camel.getCamelHerdID())
        ));
        camelListView.getStyleClass().add("no-spacing");
        camelListView.setItems(sortedList);
        camelListView.refresh();
    }

    public void toggleExpandedCamel(Camel camel) {
        if (expandedCamel == camel) {
            expandedCamel = null;
        } else {
            expandedCamel = camel;
        }
        camelListView.refresh();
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

    public class CamelCell extends ListCell<Camel>{
        private final HBox hBox;
        private final Label camelId;
        private final Label placeId;
        private final Label herdPos;
        private final Label noBettingSlips;
        private final Label maxCoinAmount;
        private final StackPane goldStackPane;
        private final Button camelButton;
        public CamelCell() {
            this.setStyle("-fx-background-color: transparent;");
            this.setCache(false);

            hBox = new HBox(20);
            hBox.setAlignment(Pos.CENTER);
            hBox.setPadding(new Insets(5, 5, 5, 20));

            camelId = new Label();
            HBox.setHgrow(camelId, Priority.ALWAYS);
            camelId.setMaxWidth(Double.MAX_VALUE);
            camelId.setAlignment(Pos.CENTER);
            camelId.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #000000;");
            camelId.setBackground(new Background(new BackgroundFill(Color.web("FFFFFF", 0.3), new CornerRadii(5), Insets.EMPTY)));

            placeId = new Label();
            HBox.setHgrow(placeId, Priority.ALWAYS);
            placeId.setMaxWidth(Double.MAX_VALUE);
            placeId.setAlignment(Pos.CENTER);
            placeId.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #000000;");
            placeId.setBackground(new Background(new BackgroundFill(Color.web("FFFFFF", 0.3), new CornerRadii(5), Insets.EMPTY)));

            herdPos = new Label();
            HBox.setHgrow(herdPos, Priority.ALWAYS);
            herdPos.setMaxWidth(Double.MAX_VALUE);
            herdPos.setAlignment(Pos.CENTER);
            herdPos.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #000000;");
            herdPos.setBackground(new Background(new BackgroundFill(Color.web("FFFFFF", 0.3), new CornerRadii(5), Insets.EMPTY)));

            noBettingSlips = new Label(" - ");
            HBox.setHgrow(noBettingSlips, Priority.ALWAYS);
            noBettingSlips.setMaxWidth(Double.MAX_VALUE);
            noBettingSlips.setAlignment(Pos.CENTER);
            noBettingSlips.setStyle("-fx-font-size: 20px ;-fx-font-weight: bold; -fx-text-fill: #000000;");
            noBettingSlips.setBackground(new Background(new BackgroundFill(Color.web("FFFFFF", 0.3), new CornerRadii(5), Insets.EMPTY)));

            goldStackPane = new StackPane();
            maxCoinAmount = new Label();
            HBox.setHgrow(maxCoinAmount, Priority.ALWAYS);
            maxCoinAmount.setMaxWidth(Double.MAX_VALUE);
            maxCoinAmount.setAlignment(Pos.CENTER);
            maxCoinAmount.setStyle("-fx-font-size: 25px ;-fx-font-weight: bold; -fx-text-fill: #FFFFFF;");
            ImageView goldCoin = new ImageView(GOLD_COIN_IMAGE);
            goldCoin.setFitWidth(50);
            goldCoin.setFitHeight(50);
            goldCoin.setPreserveRatio(true);
            goldStackPane.getChildren().addAll(goldCoin, maxCoinAmount);

            hBox.getChildren().addAll(camelId, placeId, herdPos);

            camelButton = new Button();
            camelButton.setPadding(new Insets(0, 0, 0, 0));
            camelButton.setMaxWidth(Double.MAX_VALUE);
            camelButton.setGraphic(hBox);
            camelButton.getStyleClass().add("Camel-Button");

            camelButton.setOnAction(e -> {
                if (getItem() != null) {
                    BettingSlipsGridView.this.toggleExpandedCamel(getItem());
                }
            });
        }

        @Override
        public void updateItem(Camel item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setGraphic(null);
            } else {
                hBox.setBackground(new Background(new BackgroundFill(Color.web(item.camelColor), new CornerRadii(0), Insets.EMPTY)));

                camelId.setText(Integer.toString(item.getCamelId()));
                placeId.textProperty().bind(item.getFieldIDProperty().add(1).asString());
                herdPos.textProperty().bind(Bindings.concat(item.getCamelHerdIDProperty()));

                hBox.getChildren().removeAll(noBettingSlips, goldStackPane);
                if (item.getBettingSlipsCount() < 1 || item.getCamelId() == -1 || item.getCamelId() == -2) {
                    hBox.getChildren().add(noBettingSlips);
                } else {
                    int plus = 0;
                    if (item.getBettingSlipsCount() == game.getNumberOfBettingcards() || item.getBettingSlipsCount() == 1){
                        plus = 1;
                    }
                    maxCoinAmount.setText(Integer.toString(item.getBettingSlipsCount() + plus));
                    hBox.getChildren().add(goldStackPane);
                }

                VBox wrapper = new VBox();
                wrapper.setFillWidth(true);
                wrapper.setMaxWidth(Double.MAX_VALUE);
                wrapper.getChildren().add(camelButton);

                if (BettingSlipsGridView.this.expandedCamel == item && item.getCamelId() >= 0) {
                    VBox betsBoxWrapper = new VBox(10);
                    betsBoxWrapper.setPadding(new Insets(10));
                    betsBoxWrapper.setAlignment(Pos.CENTER_LEFT);
                    betsBoxWrapper.setBackground(new Background(
                        new BackgroundFill(Color.LIGHTGRAY, new CornerRadii(0), Insets.EMPTY)
                    ));
                    Label heading = new Label("Wetten auf:");
                    heading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: black;");

                    HBox buttonRow = new HBox(10);
                    buttonRow.setAlignment(Pos.CENTER);
                    buttonRow.setPadding(new Insets(5, 0, 5, 0));

                    String betButtonStyle = "-fx-font-size: 16px;"
                        + " -fx-background-color: #FEF8D6;"
                        + " -fx-text-fill: black;"
                        + " -fx-font-weight: bold;"
                        + " -fx-background-radius: 10;";

                    Button etappensiegBtn = new Button("Etappensieg");
                    etappensiegBtn.setStyle(betButtonStyle);
                    etappensiegBtn.disableProperty().bind(game.itsMyTurnProperty().not().or(game.joinedAsPlayerProperty().not()));
                    etappensiegBtn.setOnAction(evt -> {
                        if (game.getStatus() != GamePhase.PLAYING) {
                            showAlert("Falsche GamePhase", "Zuschauerplättchen kann nur bei GamePhase Playing gesetzt werden.");
                            return;
                        }
                        if (item.getBettingSlipsCount() < 1) {
                            showAlert("Fehlende Wettscheine","Keine Wettscheine für Kamel #" + item.getCamelId() + " in der aktuellen Runde verfügbar.");
                            return;
                        }
                        gameController.getInstance().betStage(item.getCamelId());
                    });

                    HBox.setHgrow(etappensiegBtn, Priority.ALWAYS);
                    etappensiegBtn.setMaxWidth(Double.MAX_VALUE);

                    Button siegerBtn = new Button("Sieger Kamel");
                    siegerBtn.setStyle(betButtonStyle);
                    siegerBtn.disableProperty().bind(game.itsMyTurnProperty().not().or(game.joinedAsPlayerProperty().not()));
                    siegerBtn.setOnAction(evt -> {
                        GamePlayer currentPlayer = game.results
                            .stream()
                            .filter(GamePlayer::isIsCurrentPlayer)
                            .findFirst()
                            .orElse(null);
                        if (game.getStatus() != GamePhase.PLAYING) {
                            showAlert("Falsche GamePhase", "Zuschauerplättchen kann nur bei GamePhase Playing gesetzt werden.");
                            return;
                        }
                        int pId = currentPlayer.getPlayerId();
                        int cId = item.getCamelId();
                        if (hasFinalBetForCamel(pId, cId)) {
                            showAlert("Kein Wettschein verfügbar", "Wettschein für #" + item.getCamelId() + " bereits verwendet.");
                            return;
                        }
                        gameController.getInstance().betFinal(true, cId);
                        placeFinalBetForCamel(pId, cId);
                    });

                    HBox.setHgrow(siegerBtn, Priority.ALWAYS);
                    siegerBtn.setMaxWidth(Double.MAX_VALUE);

                    Button letztesBtn = new Button("Letztes Kamel");
                    letztesBtn.setStyle(betButtonStyle);
                    letztesBtn.disableProperty().bind(game.itsMyTurnProperty().not().or(game.joinedAsPlayerProperty().not()));
                    letztesBtn.setOnAction(evt -> {
                        GamePlayer currentPlayer = game.results
                            .stream()
                            .filter(GamePlayer::isIsCurrentPlayer)
                            .findFirst()
                            .orElse(null);
                        if (game.getStatus() != GamePhase.PLAYING) {
                            showAlert("Falsche GamePhase", "Zuschauerplättchen kann nur bei GamePhase Playing gesetzt werden.");
                            return;
                        }
                        int pId = currentPlayer.getPlayerId();
                        int cId = item.getCamelId();
                        if (hasFinalBetForCamel(pId, cId)) {
                            showAlert("Kein Wettschein verfügbar", "Wettschein für #" + item.getCamelId() + " bereits verwendet.");
                            return;
                        }
                        gameController.getInstance().betFinal(false, cId);
                        placeFinalBetForCamel(pId, cId);
                    });
                    HBox.setHgrow(letztesBtn, Priority.ALWAYS);
                    letztesBtn.setMaxWidth(Double.MAX_VALUE);

                    buttonRow.getChildren().addAll(heading, etappensiegBtn, siegerBtn, letztesBtn);
                    betsBoxWrapper.getChildren().addAll(buttonRow);

                    wrapper.getChildren().add(betsBoxWrapper);
                }


                if (item.getCamelHerdID() == 1) {
                    HBox progressBox = new HBox(10);
                    progressBox.setAlignment(Pos.CENTER);
                    progressBox.setPadding(new Insets(5, 10, 5, 10));
                    progressBox.setMaxWidth(Double.MAX_VALUE);
                    HBox.setHgrow(progressBox, Priority.ALWAYS);

                    Label startLabel = new Label("Start");
                    startLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
                    startLabel.setMouseTransparent(true);

                    ProgressBar progressBar = new ProgressBar();
                    progressBar.setMouseTransparent(true);
                    progressBar.setFocusTraversable(false);

                    progressBar.setStyle("-fx-accent: #4CAF50;");
                    progressBar.setMaxWidth(Double.MAX_VALUE);
                    HBox.setHgrow(progressBar, Priority.ALWAYS);

                    Label zielLabel = new Label("Ziel");
                    zielLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
                    zielLabel.setMouseTransparent(true);

                    double totalFields = (double) game.getFieldAmount();
                    double currentPos  = (double) item.getFieldID();
                    double ratio       = Math.min(currentPos / totalFields, 1.0);
                    progressBar.setProgress(ratio);

                    progressBox.setMouseTransparent(true);

                    progressBox.getChildren().addAll(startLabel, progressBar, zielLabel);
                    progressBox.setBackground(new Background(new BackgroundFill(Color.GRAY, new CornerRadii(0), Insets.EMPTY)));

                    wrapper.getChildren().add(progressBox);

                    Region emptySpace = new Region();
                    emptySpace.setPrefHeight(25);
                    wrapper.getChildren().add(emptySpace);
                }

                setGraphic(wrapper);
            }
        }
    }
}
