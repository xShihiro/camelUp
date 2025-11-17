package cameldown.camelup.client.player.model;

import java.util.Objects;

public class PlayerBettingCards {

    private int camelID;
    private int coinAmount;

    public PlayerBettingCards(int camelID, int coinAmount) {
        this.camelID = camelID;
        this.coinAmount = coinAmount;
    }

    public int getCoinAmount() {
        return coinAmount;
    }

    public void setCoinAmount(int coinAmount) {
        this.coinAmount = coinAmount;
    }

    public int getCamelID() {
        return camelID;
    }

    public void setCamelID(int camelID) {
        this.camelID = camelID;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        PlayerBettingCards cards = (PlayerBettingCards) obj;
        return camelID == cards.camelID && coinAmount == cards.coinAmount;
    }

    @Override
    public int hashCode() {
        return Objects.hash(camelID, coinAmount);
    }
}
