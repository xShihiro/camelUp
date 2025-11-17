package cameldown.camelup.client.player.model;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import cameldown.camelup.client.player.model.enums.PlayerState;

public class GamePlayer{
    public final String playerName;
    public final int playerId;
    private IntegerProperty coinAmount = new SimpleIntegerProperty();
    private ObjectProperty<PlayerState> playerState = new SimpleObjectProperty<>();
    private StringProperty playerStateGermanTrans = new SimpleStringProperty();
    private BooleanProperty isCurrentPlayer = new SimpleBooleanProperty(false);
    public ObservableList<PlayerBettingCards> playerBettingCards = FXCollections.observableArrayList();

    public GamePlayer(int playerId, int coinAmount, String playerName, PlayerState playerState) {
        this.playerId = playerId;
        this.playerName = playerName;
        this.setCoinAmount(coinAmount);
        this.setPlayerState(playerState);
    }

    public int getPlayerId() {
        return playerId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getCoinAmount() {
        return coinAmount.getValue();
    }

    public void setCoinAmount(int coinAmount) {
        this.coinAmount.setValue(coinAmount);
    }

    public IntegerProperty getCoinAmountProperty() {
        return this.coinAmount;
    }

    public PlayerState getPlayerState() {
        return playerState.getValue();
    }

    public void setPlayerState(PlayerState playerState) {
        this.playerState.setValue(playerState);
        this.playerStateGermanTransProperty().setValue(playerState.getGermanTranslation());
    }

    public ObjectProperty<PlayerState> getPlayerStateProperty() {
        return this.playerState;
    }

    public StringProperty playerStateGermanTransProperty() {
        return playerStateGermanTrans;
    }

    public String getPlayerStateGermanTranslation() {
        return playerStateGermanTrans.get();
    }

    public boolean isIsCurrentPlayer() {
        return isCurrentPlayer.get();
    }

    public void setIsCurrentPlayer(boolean isCurrentPlayer) {
        this.isCurrentPlayer.setValue(isCurrentPlayer);
    }

    public BooleanProperty isCurrentPlayerProperty() {
        return isCurrentPlayer;
    }

    public ObservableList<PlayerBettingCards> getPlayerBettingCards() {
        return FXCollections.unmodifiableObservableList(playerBettingCards);
    }

    public void addPlayerBettingCards(PlayerBettingCards playerBettingCard) {
        this.playerBettingCards.add(playerBettingCard);
    }

    public void clearPlayerBettingCards() {
        this.playerBettingCards.clear();
    }

}
