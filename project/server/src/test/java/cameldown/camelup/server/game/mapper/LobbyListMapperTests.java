package cameldown.camelup.server.game.mapper;

import cameldown.camelup.interfacedefinition.game.v3.LobbyList;
import cameldown.camelup.server.game.domain.*;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class LobbyListMapperTests {

    @Test
    void map_shouldMapEmptyGameListToEmptyLobbyList() {
        LobbyListMapper mapper = new LobbyListMapper(new LobbyMapper(new GameStateMapper()));
        List<Game> emptyGameList = Collections.emptyList();
        LobbyList result = mapper.map(emptyGameList);
        assertNotNull(result);
        assertTrue(result.getLobbies().isEmpty());
    }

    @Test
    void map_shouldMapSingleGameToLobbyList() {
        Game mockGame = new Game(1, "TestGame", new GameConfiguration(10, 5, 3, 3, 60, IllegalMovePenalty.FORFEIT_GAME, 5, 30, 4, 4), (a, b) -> {
        });
        LobbyListMapper mapper = new LobbyListMapper(new LobbyMapper(new GameStateMapper()));
        List<Game> gameList = Collections.singletonList(mockGame);
        LobbyList result = mapper.map(gameList);
        assertNotNull(result);
        assertEquals(1, result.getLobbies().size());
        assertEquals(1, result.getLobbies().get(0).getLobbyId());
        assertEquals("TestGame", result.getLobbies().get(0).getName());
    }

    @Test
    void map_shouldMapMultipleGamesToLobbyList() {
        Game mockGame1 = new Game(1, "TestGame1", new GameConfiguration(10, 5, 3, 3, 60, IllegalMovePenalty.FORFEIT_GAME, 5, 30, 4, 4), (a, b) -> {
        });
        Game mockGame2 = new Game(2, "TestGame2", new GameConfiguration(10, 5, 3, 3, 60, IllegalMovePenalty.FORFEIT_GAME, 5, 30, 4, 4), (a, b) -> {
        });
        LobbyListMapper mapper = new LobbyListMapper(new LobbyMapper(new GameStateMapper()));
        List<Game> gameList = Arrays.asList(mockGame1, mockGame2);
        LobbyList result = mapper.map(gameList);
        assertNotNull(result);
        assertEquals(2, result.getLobbies().size());
        assertEquals(1, result.getLobbies().get(0).getLobbyId());
        assertEquals("TestGame1", result.getLobbies().get(0).getName());
        assertEquals(2, result.getLobbies().get(1).getLobbyId());
        assertEquals("TestGame2", result.getLobbies().get(1).getName());
    }
}
