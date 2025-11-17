package cameldown.camelup.client.player.model.jsoninput.gamestate;

import com.google.gson.annotations.SerializedName;

public class FinalBets{
    @SerializedName("firstCamel")
    private FinalBet[] firstCamel;
    @SerializedName("lastCamel")
    private FinalBet[] lastCamel;

    public FinalBet[] getFirstCamel() {
        return this.firstCamel;
    }

    public void setFirstCamel(FinalBet[] value) {
        this.firstCamel = value;
    }

    public FinalBet[] getLastCamel() {
        return lastCamel;
    }

    public void setLastCamel(FinalBet[] value) {
        this.lastCamel = value;
    }
}
