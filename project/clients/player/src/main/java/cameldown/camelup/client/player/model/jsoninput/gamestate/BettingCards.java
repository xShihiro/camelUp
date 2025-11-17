package cameldown.camelup.client.player.model.jsoninput.gamestate;

import com.google.gson.annotations.SerializedName;

public class BettingCards{
    @SerializedName("camelId")
    private int camelID;

    @SerializedName("amount")
    private int amount;

    public int getCamelID() {
        return camelID;
    }

    public void setCamelID(int value) {
        this.camelID = value;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int value) {
        this.amount = value;
    }
}
