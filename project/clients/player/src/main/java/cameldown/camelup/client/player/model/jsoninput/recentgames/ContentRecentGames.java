package cameldown.camelup.client.player.model.jsoninput.recentgames;

import com.google.gson.annotations.SerializedName;
import cameldown.camelup.client.player.model.jsoninput.gameend.ContentGameEnd;

public class ContentRecentGames{
    @SerializedName("lobbies")
    private ContentGameEnd[] recentGames;

    public ContentGameEnd[] getRecentGames() {
        return recentGames;
    }

    public void setRecentGames(ContentGameEnd[] recentGames) {
        this.recentGames = recentGames;
    }
}
