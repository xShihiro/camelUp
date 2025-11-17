package cameldown.camelup.client.player.model.jsoninput.gameend;

import com.google.gson.annotations.SerializedName;
import cameldown.camelup.client.player.model.jsoninput.lobbylist.LobbyInput;


public class ContentGameEnd{
    @SerializedName("lobby")
    private LobbyInput lobbyInput;

    @SerializedName("leaderboard")
    private int[] leaderboard;

    public int[] getLeaderboard() {
        return leaderboard;
    }

    public void setLeaderboard(int[] leaderboard) {
        this.leaderboard = leaderboard;
    }

    public LobbyInput getLobbyInput() {
        return lobbyInput;
    }

    public void setLobbyInput(LobbyInput lobbyInput) {
        this.lobbyInput = lobbyInput;
    }
}
