package cameldown.camelup.interfacedefinition.game.v3;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerCardTest {
    @Test
    void spacesMoved_shouldDeserializeAndSerializeCorrectly() {
        var jsonString = """
            {"playerId":4,"spacesMoved":-1}""";

        PlayerCard card = new Gson().fromJson(jsonString, PlayerCard.class);
        assertEquals(-1, card.getSpacesMoved());

        String jsonOutput = new Gson().toJson(card, PlayerCard.class);
        assertEquals(jsonString, jsonOutput);
    }
}