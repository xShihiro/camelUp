package cameldown.camelup.client.player.controller.packet;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import cameldown.camelup.client.player.model.jsoninput.lobbylist.ContentLobbyList;
import cameldown.camelup.client.player.model.jsoninput.lobbylist.LobbyInput;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LobbyListDeserializationTest {
    private final Gson gson = new Gson();

    @Test
    public void testLobbyListDeserialization() {
        String json = "{ \"type\":\"lobbyList\", \"content\": { \"lobbies\": [ { \"lobbyId\":1, \"name\":\"Lobby1\", \"gameState\":{ \"gamePhase\":\"active\" }, \"observerIds\":[101,102] }, { \"lobbyId\":2, \"name\":\"Lobby2\", \"gameState\":null, \"observerIds\":[] } ] } }";

        JsonObject jsonObject = gson.fromJson(json, JsonObject.class);
        JsonObject contentObject = jsonObject.getAsJsonObject("content");
        ContentLobbyList contentLobbyList = gson.fromJson(contentObject, ContentLobbyList.class);

        assertNotNull(contentLobbyList, "ContentLobbyList sollte nicht null sein");

        assertNotNull(contentLobbyList.getLobbies(), "Lobbies sollten nicht null sein");
        assertEquals(2, contentLobbyList.getLobbies().length, "Es sollten 2 Lobbies vorhanden sein");

        // Überprüfung der ersten Lobby
        LobbyInput lobby1 = contentLobbyList.getLobbies()[0];
        assertEquals(1, lobby1.getLobbyID(), "LobbyID sollte 1 sein");
        assertEquals("Lobby1", lobby1.getName(), "Name sollte 'Lobby1' sein");
        assertNotNull(lobby1.getGameState(), "GameState sollte nicht null sein");
        assertNotNull(lobby1.getObserverIDS(), "ObserverIDS sollte nicht null sein");
        assertArrayEquals(new int[]{101, 102}, lobby1.getObserverIDS(), "ObserverIDS sollten [101, 102] sein");

        // Überprüfung der zweiten Lobby
        LobbyInput lobby2 = contentLobbyList.getLobbies()[1];
        assertEquals(2, lobby2.getLobbyID(), "LobbyID sollte 2 sein");
        assertEquals("Lobby2", lobby2.getName(), "Name sollte 'Lobby2' sein");
        assertNull(lobby2.getGameState(), "GameState sollte null sein");
        assertNotNull(lobby2.getObserverIDS(), "ObserverIDS sollte nicht null sein");
        assertEquals(0, lobby2.getObserverIDS().length, "ObserverIDS sollten leer sein");
    }

    @Test
    public void testLobbyListDeserializationMissingFields() {
        String json = "{ \"type\":\"lobbyList\", \"content\": { \"lobbies\": [ { \"lobbyId\":3 } ] } }";

        JsonObject jsonObject = gson.fromJson(json, JsonObject.class);
        JsonObject contentObject = jsonObject.getAsJsonObject("content");
        ContentLobbyList contentLobbyList = gson.fromJson(contentObject, ContentLobbyList.class);

        assertNotNull(contentLobbyList, "Content sollte nicht null sein");

        assertNotNull(contentLobbyList.getLobbies(), "Lobbies sollten nicht null sein");
        assertEquals(1, contentLobbyList.getLobbies().length, "Es sollte 1 Lobby vorhanden sein");

        // Überprüfung der Lobby
        LobbyInput lobby = contentLobbyList.getLobbies()[0];
        assertEquals(3, lobby.getLobbyID(), "LobbyID sollte 3 sein");
        assertNull(lobby.getName(), "Name sollte null sein");
        assertNull(lobby.getGameState(), "GameState sollte null sein");
        assertNull(lobby.getObserverIDS(), "ObserverIDS sollte null sein");

    }
}
