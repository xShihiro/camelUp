package cameldown.camelup.interfacedefinition.game.v3;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlacePlayerCardTest {
    @Test
    void movingDirection_shouldDeserializeAndSerializeCorrectly() {
        var jsonString = """
            {"spaceId":4,"movingDirection":-1}""";

        PlacePlayerCard card = new Gson().fromJson(jsonString, PlacePlayerCard.class);
        assertEquals(-1, card.getMovingDirection());

        String jsonOutput = new Gson().toJson(card, PlacePlayerCard.class);
        assertEquals(jsonString, jsonOutput);
    }
}