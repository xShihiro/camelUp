package cameldown.camelup.client.player.model.jsoninput.gamestate;

import com.google.gson.annotations.SerializedName;

public class BoardSpace{
    @SerializedName("spaceId")
    private int spaceID;

    @SerializedName("camelIds")
    private int[] camelIDS;

    @SerializedName("playerCard")
    private PlayerCard playerCard;

    public int getSpaceID() {
        return spaceID;
    }

    public void setSpaceID(int value) {
        this.spaceID = value;
    }

    public int[] getCamelIDS() {
        return camelIDS;
    }

    public void setCamelIDS(int[] value) {
        this.camelIDS = value;
    }

    public PlayerCard getPlayerCard() {
        return playerCard;
    }

    public void setPlayerCard(PlayerCard value) {
        this.playerCard = value;
    }
}
