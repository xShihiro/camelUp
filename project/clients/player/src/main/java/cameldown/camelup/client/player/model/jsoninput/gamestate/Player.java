package cameldown.camelup.client.player.model.jsoninput.gamestate;

import com.google.gson.annotations.SerializedName;

public class Player{
    @SerializedName("playerId")
    private int playerID;
    @SerializedName("name")
    private String name;
    @SerializedName("money")
    private int money;
    @SerializedName("bettingCards")
    private BettingCard[] bettingCards;
    @SerializedName("state")
    private String state;

    public int getPlayerID() {
        return playerID;
    }

    public void setPlayerID(int value) {
        this.playerID = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String value) {
        this.name = value;
    }

    public int getMoney() {
        return money;
    }

    public void setMoney(int value) {
        this.money = value;
    }

    public BettingCard[] getBettingCards() {
        return bettingCards;
    }

    public void setBettingCards(BettingCard[] value) {
        this.bettingCards = value;
    }

    public String getState() {
        return state;
    }

    public void setState(String value) {
        this.state = value;
    }
}
