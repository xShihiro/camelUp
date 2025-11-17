package cameldown.camelup.server.game.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ParticipantTests {

    @Test
    void getId_returnsCorrectId() {
        Participant participant = new Participant(1, false) {};
        assertEquals(1, participant.getId());
    }

    @Test
    void isSpectator_returnsTrueForSpectator() {
        Participant participant = new Participant(2, true) {};
        assertTrue(participant.isSpectator());
    }

    @Test
    void isSpectator_returnsFalseForNonSpectator() {
        Participant participant = new Participant(3, false) {};
        assertFalse(participant.isSpectator());
    }

    @Test
    void isMoveVisualized_returnsFalseByDefault() {
        Participant participant = new Participant(4, false) {};
        assertFalse(participant.isMoveVisualized());
    }

    @Test
    void setMoveVisualized_setsMoveVisualizedCorrectly() {
        Participant participant = new Participant(5, false) {};
        participant.setMoveVisualized(true);
        assertTrue(participant.isMoveVisualized());
    }
}

