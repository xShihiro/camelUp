package cameldown.camelup.server.game.domain;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {

    @Test
    void addCoinsIncreasesCoins() {
        Player player = new Player(1, "TestPlayer");
        player.addCoins(10);
        assertEquals(10, player.getCoins());
    }

    @Test
    void subtractCoinsDecreasesCoins() {
        Player player = new Player(1, "TestPlayer");
        player.addCoins(10);
        player.subtractCoins(5);
        assertEquals(5, player.getCoins());
    }

    @Test
    void subtractCoinsDoesNotGoBelowZero() {
        Player player = new Player(1, "TestPlayer");
        player.addCoins(5);
        player.subtractCoins(10);
        assertEquals(0, player.getCoins());
    }

    @Test
    void addBettingSlipIncreasesCount() {
        Player player = new Player(1, "TestPlayer");
        BettingSlip slip = new BettingSlip(1, null);
        player.addBettingSlip(slip);
        assertEquals(1, player.getBettingSlips().size());
        assertEquals(1, player.getNumberOfBettingSlipsWholeGame());
    }

    @Test
    void hasFinishCardForCamelReturnsTrueIfPresent() {
        Player player = new Player(1, "TestPlayer");
        Camel camel = new Camel(0, null, null);
        player.getFinishCards().add(camel);
        assertTrue(player.hasFinishCardForCamel(camel));
    }

    @Test
    void hasFinishCardForCamelReturnsFalseIfNotPresent() {
        Player player = new Player(1, "TestPlayer");
        Camel camel = new Camel(0, null, null);
        assertFalse(player.hasFinishCardForCamel(camel));
    }

    @Test
    void spectatorCardUsedCanBeSetAndRetrieved() {
        Player player = new Player(1, "TestPlayer");
        player.setSpectatorCardUsed(true);
        assertTrue(player.isSpectatorCardUsed());
    }

    @Test
    void finishCardsCanBeSetAndRetrieved() {
        Player player = new Player(1, "TestPlayer");
        Camel camel = new Camel(0, null, null);
        player.getFinishCards().add(camel);
        assertTrue(player.getFinishCards().contains(camel));
        Camel camel2 = new Camel(1, null, null);
        player.setFinishCards(new HashSet<>(Set.of(camel2)));
        assertFalse(player.getFinishCards().contains(camel));
        assertTrue(player.getFinishCards().contains(camel2));
    }

    @Test
    void nameCanBeSetAndRetrieved() {
        Player player = new Player(1, "TestPlayer");
        assertEquals("TestPlayer", player.getName());
    }

    @Test
    void coinsCanBeSetAndRetrieved() {
        Player player = new Player(1, "TestPlayer");
        player.setCoins(10);
        assertEquals(10, player.getCoins());
    }

    @Test
    void creatingAPlayer_shouldThrowIllegalArgumentException_whenPlayerNameIsTooLong() {
        assertThrows(IllegalArgumentException.class, () -> new Player(1, "ThisNameIsTooLong123456"));
    }

    @Test
    void creatingAPlayer_shouldThrowIllegalArgumentException_whenPlayerNameIsEmpty() {
        assertThrows(IllegalArgumentException.class, () -> new Player(1, ""));
    }
}
