package cameldown.camelup.client.player.controller.packet;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import cameldown.camelup.client.player.model.jsoninput.gameend.ContentGameEnd;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GameEndDeserializationTest {
    private final Gson gson = new Gson();

    @Test
    public void testGameEndDeserialization() {
        String json = "{ \"type\":\"gameEnd\", \"content\": { \"lobby\": { \"lobbyId\":1, \"name\":\"Lobby1\", \"gameState\":{ \"gamePhase\":\"ended\", \"players\":[] }, \"observerIds\":[101,102] }, \"leaderboard\":[1,2,3] } }";

        JsonObject jsonObject = gson.fromJson(json, JsonObject.class);
        JsonObject contentObject = jsonObject.getAsJsonObject("content");
        ContentGameEnd contentGameEnd = gson.fromJson(contentObject, ContentGameEnd.class);

        assertNotNull(contentGameEnd, "ContentGameEnd sollte nicht null sein");
        assertNotNull(contentGameEnd.getLobbyInput(), "LobbyInput sollte nicht null sein");
        assertEquals(1, contentGameEnd.getLobbyInput().getLobbyID(), "LobbyID sollte 1 sein");
        assertNotNull(contentGameEnd.getLobbyInput().getName(), "Name sollte null sein");

        assertNotNull(contentGameEnd, "ContentGameEnd sollte nicht null sein");
        assertNotNull(contentGameEnd.getLobbyInput(), "LobbyInput sollte nicht null sein");
        assertEquals(1, contentGameEnd.getLobbyInput().getLobbyID(), "LobbyID sollte 1 sein");
        assertEquals("Lobby1", contentGameEnd.getLobbyInput().getName(), "Name sollte 'Lobby1' sein");
        assertArrayEquals(new int[]{101, 102}, contentGameEnd.getLobbyInput().getObserverIDS(), "ObserverIDS sollten [101, 102] sein");

        assertNotNull(contentGameEnd.getLeaderboard(), "Leaderboard sollte nicht null sein");
        assertArrayEquals(new int[]{1, 2, 3}, contentGameEnd.getLeaderboard(), "Leaderboard sollte [1, 2, 3] sein");
    }

    @Test
    public void testGameEndDeserializationMissingFields() {
        String json = "{ \"type\":\"gameEnd\", \"content\": { \"lobby\": { \"lobbyId\":1 }, \"leaderboard\":[] } }";

        JsonObject jsonObject = gson.fromJson(json, JsonObject.class);
        JsonObject contentObject = jsonObject.getAsJsonObject("content");
        ContentGameEnd contentGameEnd = gson.fromJson(contentObject, ContentGameEnd.class);


        assertNull(contentGameEnd.getLobbyInput().getObserverIDS(), "ObserverIDS sollte null sein");

        assertNotNull(contentGameEnd.getLeaderboard(), "Leaderboard sollte nicht null sein");
        assertEquals(0, contentGameEnd.getLeaderboard().length, "Leaderboard sollte leer sein");
    }
}