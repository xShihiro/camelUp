package cameldown.camelup.server.game.domain;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class CamelTest {

    @Test
    void resetBettingSlipsWithValidNumberOfSlips() {
        Camel camel = new Camel(1, "blue", Direction.FORWARD);
        camel.resetBettingSlips(5);
        List<BettingSlip> slips = camel.getBettingSlips();
        assertEquals(5, slips.size());
        assertEquals(2, slips.get(0).value());
        assertEquals(2, slips.get(1).value());
        assertEquals(3, slips.get(2).value());
        assertEquals(4, slips.get(3).value());
        assertEquals(6, slips.get(4).value());
    }

    @Test
    void resetBettingSlipsWithInvalidNumberOfSlips() {
        Camel camel = new Camel(1, "blue", Direction.FORWARD);
        assertThrows(IllegalArgumentException.class, () -> camel.resetBettingSlips(2));
    }

    @Test
    void resetBettingSlipsForBackwardDirection() {
        Camel camel = new Camel(1, "blue", Direction.BACKWARD);
        camel.resetBettingSlips(5);
        assertTrue(camel.getBettingSlips().isEmpty());
    }

    @Test
    void drawBettingSlipSuccessfully() {
        Camel camel = new Camel(1, "blue", Direction.FORWARD);
        camel.resetBettingSlips(3);
        BettingSlip slip = camel.drawBettingSlip();
        assertEquals(4, slip.value());
        assertEquals(2, camel.getBettingSlips().size());
    }

    @Test
    void drawBettingSlipFromEmptyList() {
        Camel camel = new Camel(1, "blue", Direction.FORWARD);
        assertThrows(NoSuchElementException.class, camel::drawBettingSlip);
    }

    @Test
    void fieldIsSetCorrectly() {
        Camel camel = new Camel(1, "blue", Direction.FORWARD);
        Field field = new Field(1);
        camel.setField(field);
        assertEquals(field, camel.getField());
    }

    @Test
    void colorIsSetCorrectly() {
        Camel camel = new Camel(1, "blue", Direction.FORWARD);
        assertEquals("blue", camel.getColor());
    }

    @Test
    void idIsSetCorrectly() {
        Camel camel = new Camel(1, "blue", Direction.FORWARD);
        assertEquals(1, camel.getId());
    }
}
