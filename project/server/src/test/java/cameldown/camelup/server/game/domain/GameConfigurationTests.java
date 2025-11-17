package cameldown.camelup.server.game.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GameConfigurationTest {

    @Test
    void shouldCreateGameConfigurationWithValidParameters() {
        GameConfiguration config = new GameConfiguration(10, 5, 3, 3, 60, IllegalMovePenalty.FORFEIT_GAME, 120, 5, 30, 4);
        assertEquals(10, config.getNumberOfFields());
        assertEquals(5, config.getNumberOfForwardCamels());
        assertEquals(3, config.getNumberOfBettingSlipsPerCamel());
        assertEquals(3, config.getMaxDiceRollResult());
        assertEquals(60, config.getThinkingTime());
        assertEquals(IllegalMovePenalty.FORFEIT_GAME, config.getIllegalMovePenalty());
        assertEquals(120, config.getMaxGameDuration());
        assertEquals(5, config.getMaxTurns());
        assertEquals(30, config.getVisualizationTime());
        assertEquals(4, config.getMaxPlayerCount());
    }

    @Test
    void shouldThrowExceptionWhenNumberOfFieldsIsLessThanMinimum() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new GameConfiguration(2, 5, 3, 3, 60, IllegalMovePenalty.FORFEIT_GAME, 120, 5, 30, 4);
        });
        assertEquals("numberOfFields must be between 3 and 32768", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenNumberOfFieldsIsGreaterThanMaximum() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new GameConfiguration(32769, 5, 3, 3, 60, IllegalMovePenalty.FORFEIT_GAME, 120, 5, 30, 4);
        });
        assertEquals("numberOfFields must be between 3 and 32768", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenNumberOfForwardCamelsIsGreaterThanMaximum() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new GameConfiguration(10, 32769, 3, 3, 60, IllegalMovePenalty.FORFEIT_GAME, 120, 5, 30, 4);
        });
        assertEquals("numberOfForwardCamels must be between 2 and 32768", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenNumberOfBettingSlipsPerCamelIsLessThanMinimum() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new GameConfiguration(10, 5, 2, 3, 60, IllegalMovePenalty.FORFEIT_GAME, 120, 5, 30, 4);
        });
        assertEquals("numberOfBettingSlipsPerCamel must be between 3 and 32768", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenNumberOfBettingSlipsPerCamelIsGreaterThanMaximum() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new GameConfiguration(10, 5, 32769, 3, 60, IllegalMovePenalty.FORFEIT_GAME, 120, 5, 30, 4);
        });
        assertEquals("numberOfBettingSlipsPerCamel must be between 3 and 32768", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenMaxDiceRollResultIsLessThanMinimum() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new GameConfiguration(10, 5, 3, 0, 60, IllegalMovePenalty.FORFEIT_GAME, 120, 5, 30, 4);
        });
        assertEquals("maxDiceRollResult must be between 1 and 3", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenMaxDiceRollResultIsGreaterThanMaximum() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new GameConfiguration(10, 5, 3, 4, 60, IllegalMovePenalty.FORFEIT_GAME, 120, 5, 30, 4);
        });
        assertEquals("maxDiceRollResult must be between 1 and 3", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenMaxPlayerCountIsLessThanMinimum() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new GameConfiguration(10, 5, 3, 3, 60, IllegalMovePenalty.FORFEIT_GAME, 120, 5, 30, 1);
        });
        assertEquals("maxPlayerCount must be between 2 and 6", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenMaxPlayerCountIsGreaterThanMaximum() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new GameConfiguration(10, 5, 3, 3, 60, IllegalMovePenalty.FORFEIT_GAME, 120, 5, 30, 7);
        });
        assertEquals("maxPlayerCount must be between 2 and 6", exception.getMessage());
    }
}
