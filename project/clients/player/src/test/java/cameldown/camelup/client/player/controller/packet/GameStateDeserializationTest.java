package cameldown.camelup.client.player.controller.packet;

import cameldown.camelup.client.player.model.jsoninput.gamestate.*;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GameStateDeserializationTest {
    private final Gson gson = new Gson();

    @Test
    public void testGameStateDeserialization() {
        String json = "{ \"type\":\"gameState\", \"content\": { \"gamePhase\":\"active\", \"boardSpaces\":[ { \"spaceId\":1, \"camelIds\":[101,102], \"playerCard\": { \"playerId\":101, \"spacesMoved\":3 }  } ], \"gameConfig\":{ \"playerCount\":4, \"numberOfSpaces\":10, \"camels\":[ { \"id\":101, \"color\":\"red\" }, { \"id\":102, \"color\":\"blue\" } ], \"diceFaces\":6, \"numberOfBettingCards\":5, \"thinkingTime\":30, \"visualizationTime\":15, \"illegalMovePenalty\":\"time\", \"maxGameDuration\":120, \"maxTurns\":10 }, \"rolledDice\":[ { \"camelId\":101, \"number\":3 }, { \"camelId\":102, \"number\":5 } ], \"bettingCards\":[ { \"camelId\":101, \"amount\":100 }, { \"camelId\":102, \"amount\":200 } ], \"players\":[ { \"playerId\":101, \"name\":\"SpielerA\", \"money\":1000, \"bettingCards\":[ { \"camelId\":101, \"worth\":50 } ], \"state\":\"active\" }, { \"playerId\":102, \"name\":\"SpielerB\", \"money\":1500, \"bettingCards\":[], \"state\":\"inactive\" } ], \"turns\":5, \"gameDuration\":60, \"moveTimeRemaining\":10, \"finalBets\":{ \"firstCamel\":[ { \"playerId\":101, \"camelId\":201 } ], \"lastCamel\":[ { \"playerId\":102, \"camelId\":202 } ] } } }";

        JsonObject jsonObject = gson.fromJson(json, JsonObject.class);
        JsonObject contentObject = jsonObject.getAsJsonObject("content");
        Content content = gson.fromJson(contentObject, Content.class);

        assertNotNull(content.getBoardSpaces());
        assertEquals(1, content.getBoardSpaces().length);
        BoardSpace space = content.getBoardSpaces()[0];
        assertEquals(1, space.getSpaceID());
        assertArrayEquals(new int[]{101, 102}, space.getCamelIDS());

        assertNotNull(space.getPlayerCard());
        PlayerCard pc = space.getPlayerCard();
        assertEquals(101, pc.getPlayerID());
        assertEquals(3, pc.getSpacesMoved());

        assertNotNull(content.getGameConfig());
        assertEquals(4, content.getGameConfig().getPlayerCount());
        assertEquals(10, content.getGameConfig().getNumberOfSpaces());
        assertNotNull(content.getGameConfig().getCamels());
        assertEquals(2, content.getGameConfig().getCamels().length);
        CamelInput camel1 = content.getGameConfig().getCamels()[0];
        assertEquals(101, camel1.getId());
        assertEquals("red", camel1.getColor());

        assertNotNull(content.getRolledDice());
        assertEquals(2, content.getRolledDice().length);
        RolledDice rd1 = content.getRolledDice()[0];
        assertEquals(101, rd1.getCamelID());
        assertEquals(3, rd1.getNumber());

        assertNotNull(content.getBettingCards());
        assertEquals(2, content.getBettingCards().length);
        BettingCards bc1 = content.getBettingCards()[0];
        assertEquals(101, bc1.getCamelID());
        assertEquals(100, bc1.getAmount());

        assertNotNull(content.getPlayers());
        assertEquals(2, content.getPlayers().length);
        Player player1 = content.getPlayers()[0];
        assertEquals(101, player1.getPlayerID());
        assertEquals("SpielerA", player1.getName());
        assertEquals(1000, player1.getMoney());
        assertEquals("active", player1.getState());

        assertNotNull(player1.getBettingCards());
        assertEquals(1, player1.getBettingCards().length);
        BettingCard playerBc1 = player1.getBettingCards()[0];
        assertEquals(101, playerBc1.getCamelID());
        assertEquals(50, playerBc1.getWorth());

        Player player2 = content.getPlayers()[1];
        assertEquals(102, player2.getPlayerID());
        assertEquals("SpielerB", player2.getName());
        assertEquals(1500, player2.getMoney());
        assertEquals("inactive", player2.getState());
        assertNotNull(player2.getBettingCards());
        assertEquals(0, player2.getBettingCards().length);

        assertEquals(5, content.getRounds());
        assertEquals(60, content.getGameDuration());
        assertEquals(10, content.getMoveTimeRemaining());

        assertNotNull(content.getFinalBets());
        assertEquals(1, content.getFinalBets().getFirstCamel().length);
        FinalBet fc1 = content.getFinalBets().getFirstCamel()[0];
        assertEquals(101, fc1.getPlayerId());
        assertEquals(201, fc1.getCamelId());

        assertEquals(1, content.getFinalBets().getLastCamel().length);
        FinalBet lc1 = content.getFinalBets().getLastCamel()[0];
        assertEquals(102, lc1.getPlayerId());
        assertEquals(202, lc1.getCamelId());
    }

    @Test
    public void testGameStateDeserializationMissingFields() {
        String json = "{ \"type\":\"gameState\", \"content\": { \"gamePhase\":\"active\" } }";

        JsonObject jsonObject = gson.fromJson(json, JsonObject.class);
        JsonObject contentObject = jsonObject.getAsJsonObject("content");
        Content content = gson.fromJson(contentObject, Content.class);

        assertNull(content.getBoardSpaces());
        assertNull(content.getGameConfig());
        assertNull(content.getRolledDice());
        assertNull(content.getBettingCards());
        assertNull(content.getPlayers());
        assertEquals(0, content.getRounds());
        assertEquals(0, content.getGameDuration());
        assertEquals(0, content.getMoveTimeRemaining());
        assertNull(content.getFinalBets());
    }
}
