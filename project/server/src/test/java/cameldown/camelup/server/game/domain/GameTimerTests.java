package cameldown.camelup.server.game.domain;

import lombok.SneakyThrows;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;

import static cameldown.camelup.server.game.domain.GamePhase.CREATED;
import static java.lang.Thread.sleep;
import static java.util.concurrent.TimeUnit.MILLISECONDS;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class GameTimerTests {
    @SneakyThrows
    @Test
    void onTimeExpiredHandler_shouldBeCalled_whenVisualizationTimerIsExpired() {
        // given
        final var visualizationTime = 2_000; // 2 sec
        var config = new GameConfiguration(
            20, 5, 4, 3, 120_000,
            IllegalMovePenalty.FORFEIT_CURRENT_STAGE, 1000 * 60 * 60 * 2, 7, visualizationTime, 2);

        final var eventRaised = new AtomicBoolean(false);
        final BiConsumer<Game, TimerExpiredReason> gameTimeExpiredHandler = (game, reason) -> {
            assertEquals(TimerExpiredReason.VISUALIZATION_TIME_OVER, reason);
            eventRaised.set(true);
        };
        var game = new Game(1, "TestGame", config, gameTimeExpiredHandler);
        assertEquals(CREATED, game.getGamePhase());

        // when
        game.joinAsPlayer(1, "Player 1");
        game.joinAsPlayer(2, "Player 2");
        game.start(List.of(1, 2));
        game.rollDiceAndMoveCamel(1);
        assertEquals(GamePhase.VISUALIZING, game.getGamePhase());

        // then
        sleep(1_500);
        assertFalse(eventRaised.get());

        Awaitility
            .await()
            .timeout(40, SECONDS)
            .pollDelay(2, SECONDS)
            .untilAsserted(() -> assertTrue(eventRaised.get()));
        assertEquals(GamePhase.PLAYING, game.getGamePhase());
    }

    @SneakyThrows
    @Test
    void onTimeExpiredHandler_shouldBeCalled_whenGameTimerIsExpired() {
        // given
        final var maxGameDuration = 2_000;
        var config = new GameConfiguration(
            20, 5, 4, 3, 120_000,
            IllegalMovePenalty.FORFEIT_CURRENT_STAGE, maxGameDuration, 7, 10_000, 2);

        final var eventRaised = new AtomicBoolean(false);
        final BiConsumer<Game, TimerExpiredReason> gameTimeExpiredHandler = (game, reason) -> {
            assertEquals(TimerExpiredReason.GAME_TIME_OVER, reason);
            eventRaised.set(true);
        };
        var game = new Game(1, "TestGame", config, gameTimeExpiredHandler);
        assertEquals(CREATED, game.getGamePhase());

        // when
        game.joinAsPlayer(1, "Player 1");
        game.joinAsPlayer(2, "Player 2");
        game.start(List.of(1, 2));

        // then
        sleep(1_500);
        assertFalse(eventRaised.get());

        Awaitility
            .await()
            .timeout(40, SECONDS)
            .pollDelay(600, MILLISECONDS)
            .untilAsserted(() -> assertTrue(eventRaised.get()));
        assertEquals(GamePhase.FINISHED, game.getGamePhase());
    }

    @SneakyThrows
    @Test
    void onTimeExpiredHandler_shouldNotBeCalled_whenDoingTwoGamePauses() {
        // See bug https://git.cs.uni-paderborn.de/swtpra2425/group6/gruppe06/-/issues/98

        // given
        final var maxGameDuration = 2_000;
        var miniSleepTime = maxGameDuration / 10;

        var config = new GameConfiguration(
            20, 5, 4, 3, 10*maxGameDuration,
            IllegalMovePenalty.FORFEIT_CURRENT_STAGE, maxGameDuration, 7, miniSleepTime, 2);

        final var eventRaised = new AtomicBoolean(false);
        final BiConsumer<Game, TimerExpiredReason> gameTimeExpiredHandler = (game, reason) -> {
            if(reason != TimerExpiredReason.GAME_TIME_OVER) {
                return;
            }
            eventRaised.set(true);
        };
        var game = new Game(1, "TestGame", config, gameTimeExpiredHandler);
        assertEquals(CREATED, game.getGamePhase());

        // when
        game.joinAsPlayer(1, "Player 1");
        game.joinAsPlayer(2, "Player 2");

        assertEquals(0, game.getGameTime());
        game.start(List.of(1, 2));

        var tolerance = miniSleepTime / 4;

            System.out.println("sleep "+miniSleepTime);
        sleep(miniSleepTime);
            assertFalse(eventRaised.get());
        game.pause().join();
        var gameTimeAtStartOfPause = game.getGameTime();
            System.out.println((miniSleepTime - tolerance)+ "<=" + gameTimeAtStartOfPause + "<=" + (miniSleepTime+tolerance));
            assertTrue( miniSleepTime - tolerance <= gameTimeAtStartOfPause && gameTimeAtStartOfPause<= miniSleepTime+tolerance );
            assertFalse(eventRaised.get());
        sleep(2*maxGameDuration);
            assertFalse(eventRaised.get());
            assertEquals(gameTimeAtStartOfPause, game.getGameTime());
        game.resume();
            assertFalse(eventRaised.get());
        game.pause().join();
            assertFalse(eventRaised.get());
        sleep(2*maxGameDuration);

        // then
            assertFalse(eventRaised.get());
        game.resume();
            assertFalse(eventRaised.get());

        Awaitility
            .await()
            .timeout(40, SECONDS)
            .pollDelay(600, MILLISECONDS)
            .untilAsserted(() -> assertTrue(eventRaised.get()));
        assertEquals(GamePhase.FINISHED, game.getGamePhase());
    }

    @Test
    void onTimeExpiredHandler_shouldBeCalled_whenThinkingTimeIsExpired() throws InterruptedException {
        // given
        final var thinkingTime = 2_000;
        var config = new GameConfiguration(
            20, 5, 4, 3, thinkingTime,
            IllegalMovePenalty.FORFEIT_CURRENT_STAGE, 1000 * 60 * 60 * 2, 7, 10_000, 2);

        final var thinkingTimeOverEventRaised = new AtomicBoolean(false);
        final BiConsumer<Game, TimerExpiredReason> gameTimeExpiredHandler = (game, reason) -> {
            assertEquals(TimerExpiredReason.THINKING_TIME_OVER, reason);
            thinkingTimeOverEventRaised.set(true);
        };
        var game = new Game(1, "TestGame", config, gameTimeExpiredHandler);
        assertEquals(CREATED, game.getGamePhase());

        // when
        game.joinAsPlayer(1, "Player 1");
        game.joinAsPlayer(2, "Player 2");
        game.start(List.of(1, 2));

        // then
        sleep(1_500);

        // player 1 is on the move
        var player1 = game.getPlayers().getFirst();
        assertEquals(1, player1.getId());
        assertFalse(thinkingTimeOverEventRaised.get());

        Awaitility
            .await()
            .timeout(40, SECONDS)
            .pollDelay(600, MILLISECONDS)
            .untilAsserted(() -> assertTrue(thinkingTimeOverEventRaised.get()));

        // player 1 got punished
        assertEquals(Player.State.CURRENT_STAGE_FORFEIT, player1.getState());

        // player 2 is now on the move
        var player2 = game.getPlayers().getFirst();
        assertEquals(2, player2.getId());
        assertEquals(GamePhase.VISUALIZING, game.getGamePhase());
    }
}
