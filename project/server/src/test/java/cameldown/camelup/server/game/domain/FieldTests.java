package cameldown.camelup.server.game.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FieldTest {

    @Test
    void fieldNumberIsSetCorrectly() {
        Field field = new Field(5);
        assertEquals(5, field.getFieldNumber());
    }

    @Test
    void camelStackIsNotNull() {
        Field field = new Field(5);
        assertNotNull(field.getCamelStack());
    }

    @Test
    void spectatorCardIsInitiallyNull() {
        Field field = new Field(5);
        assertNull(field.getSpectatorCard());
    }

    @Test
    void setSpectatorCard() {
        Field field = new Field(5);
        SpectatorCard card = new SpectatorCard(null, null);
        field.setSpectatorCard(card);
        assertEquals(card, field.getSpectatorCard());
    }

    @Test
    void hasSpectatorCardReturnsFalseWhenNoCard() {
        Field field = new Field(5);
        assertFalse(field.hasSpectatorCard());
    }

    @Test
    void hasSpectatorCardReturnsTrueWhenCardIsSet() {
        Field field = new Field(5);
        SpectatorCard card = new SpectatorCard(null, null);
        field.setSpectatorCard(card);
        assertTrue(field.hasSpectatorCard());
    }
}
