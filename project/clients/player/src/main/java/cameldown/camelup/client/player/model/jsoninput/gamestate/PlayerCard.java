package cameldown.camelup.client.player.model.jsoninput.gamestate;

import com.google.gson.annotations.SerializedName;

public class PlayerCard{
    @SerializedName("playerId")
    private int playerID;
    @SerializedName("spacesMoved")
    private int spacesMoved;

    public int getPlayerID() {
        return playerID;
    }

    public void setPlayerID(int playerID) {
        this.playerID = playerID;
    }

    public int getSpacesMoved() {
        return spacesMoved;
    }

    public void setSpacesMoved(int spacesMoved) {
        this.spacesMoved = spacesMoved;
    }
}
