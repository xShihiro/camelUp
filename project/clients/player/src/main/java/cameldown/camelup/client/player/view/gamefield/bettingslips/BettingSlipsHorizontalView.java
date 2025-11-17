package cameldown.camelup.client.player.view.gamefield.bettingslips;

import cameldown.camelup.client.player.controller.GameController;
import cameldown.camelup.client.player.controller.utils.UiUtil;
import cameldown.camelup.client.player.model.GamePlayer;
import cameldown.camelup.client.player.model.enums.GamePhase;
import cameldown.camelup.client.player.view.ServerConnectView;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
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
import java.util.function.Predicate;

public class BettingSlipsHorizontalView extends ListView<Camel>{
    private Game game;
    private GameController gameController;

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

    private static final Image GOLD_COIN_IMAGE = new Image(BettingSlipsHorizontalView.class.getResource("/images/fieldIcons/coins/GoldCoin.png").toExternalForm());

    public BettingSlipsHorizontalView() {
        super();

        this.setPadding(new Insets(20));
        this.setStyle("-fx-background-color: transparent;");
        this.setOrientation(Orientation.HORIZONTAL);

        this.setCellFactory(new Callback<ListView<Camel>, ListCell<Camel>>(){
            @Override
            public ListCell<Camel> call(ListView<Camel> camelView) {
                return new CamelCell();
            }
        });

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


    public void updateGame(Game game) {
        this.game = game;
        FilteredList<Camel> camelFilteredList = new FilteredList<>(game.camels);
        Predicate<Camel> filterCamel = item -> item.getCamelId() != (-1) && item.getCamelId() != -2;
        camelFilteredList.setPredicate(filterCamel);

        SortedList<Camel> sortedList = new SortedList<>(camelFilteredList, Comparator.comparingInt(
                camel -> -(camel.getFieldID() * game.camels.size() + camel.getCamelHerdID())
        ));
        UiUtil.runLater(() -> {
            this.setItems(sortedList);
            this.refresh();
        });
    }

    public class CamelCell extends ListCell<Camel>{
        public CamelCell() {
            this.setStyle("-fx-background-color: transparent;");
        }

        @Override
        public void updateItem(Camel item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setGraphic(null);
            } else {

                VBox gameListItem = new VBox(10);
                gameListItem.setPadding(new Insets(15));
                gameListItem.setMaxHeight(100);
                gameListItem.setBackground(new Background(new BackgroundFill(Color.web(item.camelColor), new CornerRadii(5), Insets.EMPTY)));

                VBox vBox = new VBox(5);
                vBox.setPadding(new Insets(5));
                vBox.setBackground(new Background(new BackgroundFill(Color.web("#FFFFFF", 0.5), new CornerRadii(5), Insets.EMPTY)));

                Label camelID = new Label();
                camelID.setText("Kamel " + Integer.toString(item.camelId));
                VBox.setVgrow(camelID, Priority.ALWAYS);
                camelID.setMaxWidth(Double.MAX_VALUE);
                camelID.setAlignment(Pos.CENTER);
                camelID.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #000000;");

                Label noBettingSlips = new Label("----");
                VBox.setVgrow(noBettingSlips, Priority.ALWAYS);
                noBettingSlips.setMaxWidth(Double.MAX_VALUE);
                noBettingSlips.setAlignment(Pos.CENTER);
                noBettingSlips.setStyle("-fx-font-size: 20px ;-fx-font-weight: normal; -fx-text-fill: #000000;");

                StackPane goldStackPane = new StackPane();

                Label maxCoinAmount = new Label();
                VBox.setVgrow(maxCoinAmount, Priority.ALWAYS);
                maxCoinAmount.setMaxWidth(Double.MAX_VALUE);
                maxCoinAmount.setAlignment(Pos.CENTER);
                maxCoinAmount.setStyle("-fx-font-size: 25px ;-fx-font-weight: bold; -fx-text-fill: #FFFFFF;");

                ImageView goldCoin = new ImageView(GOLD_COIN_IMAGE);
                goldCoin.setFitWidth(50);
                goldCoin.setFitHeight(50);
                goldCoin.setPreserveRatio(true);

                goldStackPane.getChildren().addAll(goldCoin, maxCoinAmount);

                VBox betButtons = new VBox(10);
                betButtons.setAlignment(Pos.CENTER);

                String betStyle = "-fx-font-size: 20px; "
                    + "-fx-background-color: #FEF8D6; "
                    + "-fx-text-fill: black; "
                    + "-fx-font-weight: bold; "
                    + "-fx-background-radius: 15;";

                Button etappensiegBtn = new Button("Etappensieg");
                etappensiegBtn.setStyle(betStyle);
                etappensiegBtn.disableProperty().bind(game.itsMyTurnProperty().not().or(game.joinedAsPlayerProperty().not()));
                etappensiegBtn.setOnAction(evt -> {
                    GamePlayer currentPlayer = game.results
                        .stream()
                        .filter(GamePlayer::isIsCurrentPlayer)
                        .findFirst()
                        .orElse(null);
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


                Button siegerBtn = new Button("Sieger Kamel");
                siegerBtn.setStyle(betStyle);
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

                Button letztesBtn = new Button("Letztes Kamel");
                letztesBtn.setStyle(betStyle);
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
                betButtons.getChildren().addAll(etappensiegBtn, siegerBtn, letztesBtn);


                vBox.getChildren().addAll(camelID);

                gameListItem.getChildren().addAll(vBox);

                if (item.getBettingSlipsCount() < 1) {
                    vBox.getChildren().add(noBettingSlips);
                } else {
                    int plus = 0;
                    if (item.getBettingSlipsCount() == game.getNumberOfBettingcards() || item.getBettingSlipsCount() == 1){
                        plus = 1;
                    }
                    maxCoinAmount.setText(Integer.toString(item.getBettingSlipsCount() + plus));
                    vBox.getChildren().addAll(goldStackPane, betButtons);
                }

                item.bettingSlipsCountProperty().addListener(new ChangeListener<Number>(){
                    @Override
                    public void changed(ObservableValue<? extends Number> observable, Number oldValue, Number newValue) {
                        if (item.getBettingSlipsCount() < 1) {
                            if (vBox.getChildren().removeAll(goldStackPane, betButtons)) {
                                vBox.getChildren().add(noBettingSlips);
                            }
                        } else {
                            int plus = 0;
                            if (item.getBettingSlipsCount() == game.getNumberOfBettingcards() || item.getBettingSlipsCount() == 1){
                                plus = 1;
                            }
                            maxCoinAmount.setText(Integer.toString(item.getBettingSlipsCount() + plus));
                            if (vBox.getChildren().removeAll(noBettingSlips)) {
                                vBox.getChildren().addAll(goldStackPane, betButtons);
                            }
                        }
                    }
                });

                setGraphic(gameListItem);
            }

        }
    }


}
