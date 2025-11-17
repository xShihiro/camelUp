package cameldown.camelup.client.player.model.jsoninput.lobbylist;

import com.google.gson.annotations.SerializedName;
import cameldown.camelup.client.player.model.jsoninput.gamestate.Content;

public class LobbyInput{
    @SerializedName("lobbyId")
    private int lobbyID;
    @SerializedName("name")
    private String name;
    @SerializedName("gameState")
    private Content gameState;
    @SerializedName("observerIds")
    private int[] observerIDS;

    public int getLobbyID() {
        return lobbyID;
    }

    public void setLobbyID(int value) {
        this.lobbyID = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String value) {
        this.name = value;
    }

    public Content getGameState() {
        return gameState;
    }

    public void setGameState(Content value) {
        this.gameState = value;
    }

    public int[] getObserverIDS() {
        return observerIDS;
    }

    public void setObserverIDS(int[] value) {
        this.observerIDS = value;
    }
}
