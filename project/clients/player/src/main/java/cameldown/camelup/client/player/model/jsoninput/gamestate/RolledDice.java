package cameldown.camelup.client.player.model.jsoninput.gamestate;

import com.google.gson.annotations.SerializedName;

public class RolledDice{
    @SerializedName("camelId")
    private int camelID;
    @SerializedName("number")
    private int number;

    public RolledDice() {
    }

    public RolledDice(int camelID, int number) {
        this.number = number;
        this.camelID = camelID;
    }

    public int getCamelID() {
        return camelID;
    }

    public void setCamelID(int value) {
        this.camelID = value;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int value) {
        this.number = value;
    }
}
