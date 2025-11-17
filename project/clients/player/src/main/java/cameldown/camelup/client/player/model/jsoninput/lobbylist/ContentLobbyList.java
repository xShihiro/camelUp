package cameldown.camelup.client.player.model.jsoninput.lobbylist;

import com.google.gson.annotations.SerializedName;

public class ContentLobbyList{
    @SerializedName("lobbies")
    private LobbyInput[] lobbies;

    public LobbyInput[] getLobbies() {
        return lobbies;
    }

    public void setLobbies(LobbyInput[] value) {
        this.lobbies = value;
    }
}