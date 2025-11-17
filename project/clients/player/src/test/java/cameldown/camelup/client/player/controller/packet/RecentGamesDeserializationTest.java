package cameldown.camelup.client.player.controller.packet;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import cameldown.camelup.client.player.model.jsoninput.gameend.ContentGameEnd;
import cameldown.camelup.client.player.model.jsoninput.lobbylist.LobbyInput;
import cameldown.camelup.client.player.model.jsoninput.recentgames.ContentRecentGames;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RecentGamesDeserializationTest {
    private final Gson gson = new Gson();

    @Test
    public void testRecentGamesDeserialization() {
        String json = "{ \"type\":\"recentGames\", \"content\": { \"lobbies\": [ { \"lobby\": { \"lobbyId\": 1, \"name\": \"Lobby1\", \"gameState\": { \"gamePhase\": \"playing\" }, \"observerIds\": [101, 102] }, \"leaderboard\": [1, 2] }, { \"lobby\": { \"lobbyId\": 2, \"name\": \"Lobby2\", \"gameState\": null, \"observerIds\": [] }, \"leaderboard\": [3] }, { \"lobby\": { \"lobbyId\": 3, \"name\": null, \"gameState\": null, \"observerIds\": [] }, \"leaderboard\": [] } ] } }";

        JsonObject jsonObject = gson.fromJson(json, JsonObject.class);
        JsonObject contentObject = jsonObject.getAsJsonObject("content");
        ContentRecentGames contentRecentGames = gson.fromJson(contentObject, ContentRecentGames.class);

        assertNotNull(contentRecentGames, "Content sollte nicht null sein");

        ContentGameEnd[] lobbyInputs = contentRecentGames.getRecentGames();
        assertNotNull(lobbyInputs, "LobbyInputs sollten nicht null sein");
        assertEquals(3, lobbyInputs.length, "Es sollten 3 Lobbies vorhanden sein");

        ContentGameEnd gameEnd1 = lobbyInputs[0];
        assertNotNull(gameEnd1, "GameEnd sollte nicht null sein");
        LobbyInput lobby1 = gameEnd1.getLobbyInput();
        assertNotNull(lobby1, "Lobby1 sollte nicht null sein");
        assertEquals(1, lobby1.getLobbyID(), "LobbyID sollte 1 sein");
        assertEquals("Lobby1", lobby1.getName(), "Name sollte 'Lobby1' sein");
        assertNotNull(lobby1.getGameState(), "GameState sollte nicht null sein");
        assertNotNull(lobby1.getObserverIDS(), "ObserverIDS sollte nicht null sein");
        assertArrayEquals(new int[]{101, 102}, lobby1.getObserverIDS(), "ObserverIDS sollten [101, 102] sein");

        ContentGameEnd gameEnd2 = lobbyInputs[1];
        assertNotNull(gameEnd2, "GameEnd sollte nicht null sein");
        LobbyInput lobby2 = gameEnd2.getLobbyInput();
        assertNotNull(lobby2, "Lobby2 sollte nicht null sein");
        assertEquals(2, lobby2.getLobbyID(), "LobbyID sollte 2 sein");
        assertEquals("Lobby2", lobby2.getName(), "Name sollte 'Lobby2' sein");
        assertNull(lobby2.getGameState(), "GameState sollte null sein");
        assertNotNull(lobby2.getObserverIDS(), "ObserverIDS sollte nicht null sein");

        ContentGameEnd gameEnd3 = lobbyInputs[2];
        assertNotNull(gameEnd3, "GameEnd sollte nicht null sein");
        LobbyInput lobby3 = gameEnd3.getLobbyInput();
        assertNotNull(lobby3, "Lobby3 sollte nicht null sein");
        assertEquals(3, lobby3.getLobbyID(), "LobbyID sollte 3 sein");
        assertNull(lobby3.getName(), "Name sollte null sein");
        assertNull(lobby3.getGameState(), "GameState sollte null sein");
        assertNotNull(lobby3.getObserverIDS(), "ObserverIDS sollte nicht null sein");
        assertEquals(0, lobby3.getObserverIDS().length, "ObserverIDS sollten leer sein");
    }

    @Test
    public void testRecentGamesDeserializationMissingFields() {
        String json = "{ \"type\":\"recentGames\", \"content\": { \"lobbies\": [ { \"lobby\": { \"lobbyId\": 3, \"name\": null, \"gameState\": null, \"observerIds\": [101, 102] }, \"leaderboard\": [1, 2] } ] } }";

        JsonObject jsonObject = gson.fromJson(json, JsonObject.class);
        JsonObject contentObject = jsonObject.getAsJsonObject("content");
        ContentRecentGames contentRecentGames = gson.fromJson(contentObject, ContentRecentGames.class);

        assertNotNull(contentRecentGames, "Content sollte nicht null sein");

        ContentGameEnd[] lobbyInputs = contentRecentGames.getRecentGames();
        assertNotNull(lobbyInputs, "LobbyInputs sollten nicht null sein");
        assertEquals(1, lobbyInputs.length, "Es sollte 1 Lobby vorhanden sein");

        ContentGameEnd gameEnd = lobbyInputs[0];
        assertNotNull(gameEnd, "GameEnd sollte nicht null sein");
        LobbyInput lobby = gameEnd.getLobbyInput();
        assertNotNull(lobby, "Lobby sollte nicht null sein");
        assertEquals(3, lobby.getLobbyID(), "LobbyID sollte 3 sein");
        assertNull(lobby.getName(), "Name sollte null sein");
        assertNull(lobby.getGameState(), "GameState sollte null sein");

        assertNotNull(lobby.getObserverIDS(), "ObserverIDS sollte nicht null sein");
        assertTrue((lobby.getObserverIDS().length == 2), "ObserverIDS sollte leer sein");
    }
}
