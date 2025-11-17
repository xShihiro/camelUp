package cameldown.camelup.client.player.model.jsoninput.gamestate;

import com.google.gson.annotations.SerializedName;

public class FinalBet{
    @SerializedName("playerId")
    private int playerId;
    @SerializedName("camelId")
    private int camelId;

    public int getPlayerId() {
        return this.playerId;
    }

    public void setPlayerId(int value) {
        this.playerId = value;
    }

    public int getCamelId() {
        return camelId;
    }

    public void setCamelId(int value) {
        this.camelId = value;
    }
}
