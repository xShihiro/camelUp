package cameldown.camelup.client.player.model.jsoninput.gamestate;

import com.google.gson.annotations.SerializedName;

public class BettingCard{
    @SerializedName("camelId")
    private int camelID;

    @SerializedName("worth")
    private int worth;

    public int getCamelID() {
        return camelID;
    }

    public void setCamelID(int value) {
        this.camelID = value;
    }

    public int getWorth() {
        return worth;
    }

    public void setWorth(int value) {
        this.worth = value;
    }
}
