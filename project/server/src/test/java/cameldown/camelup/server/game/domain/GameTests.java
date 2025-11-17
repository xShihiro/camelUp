package cameldown.camelup.server.game.domain;

import lombok.SneakyThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static cameldown.camelup.server.game.domain.GamePhase.CREATED;
import static java.lang.Thread.sleep;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

class GameTests {

    private Game game;

    @BeforeEach
    void setup() {
        var gameConfig = new GameConfiguration(20, 5, 4, 3, 3000, IllegalMovePenalty.FORFEIT_CURRENT_STAGE, 1000 * 60 * 60 * 2 /* 2h */, 7, 10_000, 2);
        game = new Game(1, "TestGame", gameConfig, (a, b) -> { });
        game.joinAsPlayer(1, "Player 1");
        game.joinAsPlayer(2, "Player 2");
    }

    @Test
    void joinAsPlayer_shouldThrowDomainException_whenGameIsFull() {
        // max 3 players

        // when

        // when, then
        assertThrows(DomainException.class, () -> game.joinAsPlayer(4, "Player 4"));
    }

    @Test
    void joinAsPlayer_shouldThrowDomainException_whenGamePhaseIsNotCreated() {
        // given
        game.start(List.of(1, 2));

        // when, then
        assertEquals(GamePhase.PLAYING, game.getGamePhase());
        assertThrows(DomainException.class, () -> game.joinAsPlayer(3, "Player 3"));

        game.rollDiceAndMoveCamel(1);
        game.moveVisualizedFor(1);
        game.moveVisualizedFor(2);

        assertEquals(GamePhase.PLAYING, game.getGamePhase());
        assertThrows(DomainException.class, () -> game.joinAsPlayer(3, "Player 3"));
    }

    @Test
    void joinAsObserver_shouldBeAbleInAnyGamePhase_whenCalled() {
        // given
        game.start(List.of(1, 2));

        // when, then
        assertEquals(GamePhase.PLAYING, game.getGamePhase());
        game.joinAsObserver(3);

        assertEquals(GamePhase.PLAYING, game.getGamePhase());
        game.joinAsObserver(4);
    }

    @Test
    void removePlayerFromGame_shouldFinishGame_whenAllPlayersAreDisconnected() {
        // given
        game.start(List.of(1, 2));

        // when, then
        assertEquals(GamePhase.PLAYING, game.getGamePhase());
        game.removeParticipant(1);
        game.removeParticipant(2);
        assertEquals(GamePhase.FINISHED, game.getGamePhase());
    }

    @Test
    void start_shouldThrowException_whenGameNotFull() {
        // given
        game.removeParticipant(1);
        // when, then
        var exception1 = assertThrows(DomainException.class, () -> game.start(List.of(1, 2)));
        game.joinAsPlayer(3, "Player 1");
        assertEquals("Game must be full!", exception1.getMessage());
    }

    @Test
    void moveVisualizedFor_shouldSetGamePhaseToPlaying_whenAllClientsHaveVisualizedGame() {
        // given
        game.joinAsObserver(3);
        game.start(List.of(1, 2));
        assertEquals(GamePhase.PLAYING, game.getGamePhase());
        assertFalse(game.isVisualizationFinished());
        game.rollDiceAndMoveCamel(1);
        // when
        game.moveVisualizedFor(1);
        assertFalse(game.isVisualizationFinished());
        assertEquals(GamePhase.VISUALIZING, game.getGamePhase());
        game.moveVisualizedFor(2);
        assertFalse(game.isVisualizationFinished());
        assertEquals(GamePhase.VISUALIZING, game.getGamePhase());

        game.moveVisualizedFor(3);

        // then
        assertFalse(game.isVisualizationFinished()); // visualization got reset
        assertEquals(GamePhase.PLAYING, game.getGamePhase());
    }

    @Test
    void playFinishCard_shouldBePlayedForWinnerOrLoser_whenCardStillInPossession() {
        //given
        game.start(List.of(1, 2));

        //when
        game.playFinishCard(1, 1, true);
        game.moveVisualizedFor(1);
        game.moveVisualizedFor(2);
        game.playFinishCard(2, 2, false);

        //then
        assertEquals(1, game.getWinnerFinishCardsStack().getFirst().camel().getId());
        assertEquals(2, game.getLoserFinishCardsStack().getFirst().camel().getId());
    }

    //Checks if method works, so bettingslip gets removed at the camel and added to the player, bettingslip counter +1
    @Test
    void drawBettingSlip_shouldBeDrawn_whenBettingSlipIsAvailable() {
        //given
        game.start(List.of(1, 2));

        //when
        game.drawBettingSlip(1, 1);

        //then
        final Player player1 = game.getPlayers().stream().filter(player -> player.getId() == 1).findFirst().orElseThrow();
        final Camel camel1 = game.getCamels().stream().filter(camel -> camel.getId() == 1).findFirst().orElseThrow();
        assertEquals(1, player1.getNumberOfBettingSlipsWholeGame());
        assertEquals(1, player1.getBettingSlips().getFirst().camel().getId());
        assertEquals(3, camel1.getBettingSlips().size());
    }

    @Test
    void removeParticipant_shouldRemovePlayerAndNotDisconnectPlayer_whenGameStateIsCreated() {
        // given
        game.removeParticipant(1);
        assertEquals(GamePhase.CREATED, game.getGamePhase());
        assertEquals(1, game.getPlayers().size());
        final Optional<Player> player1 = game.getPlayers().stream().filter(player -> player.getId() == 1).findFirst();
        assertFalse(player1.isPresent());
    }

    @Test
    void removeParticipant_shouldSetStateToDisconnectForPlayer_whenGameStateIsNotCreated() {
        // given
        game.start(List.of(1, 2));
        game.removeParticipant(2);
        assertNotEquals(CREATED, game.getGamePhase());
        assertEquals(2, game.getPlayers().size());
        final Optional<Player> player1 = game.getPlayers().stream().filter(player -> player.getId() == 2).findFirst();
        assertTrue(player1.isPresent());
        assertEquals(Player.State.DISCONNECTED, player1.get().getState());
    }

    @Test
    void rollDiceAndMoveCamel_shouldMoveBackwardsCamelsBackwards_whenLandingOnPlayerCard() {
        var gameConfig = new GameConfiguration(20, 2, 4, 1, 120_000, IllegalMovePenalty.FORFEIT_CURRENT_STAGE, 1000 * 60 * 60 * 2 /* 2h */, 7, 10_000, 2);
        game = new Game(1, "TestGame", gameConfig, (a, b) -> {
        });
        game.joinAsPlayer(1, "Player 1");
        game.joinAsPlayer(2, "Player 2");
        game.start(List.of(1, 2));
        var bCamel1 = game.getCamels().stream().filter(camel -> camel.getId() == -1).findFirst().orElseThrow();
        var oldFieldNumber = bCamel1.getField().getFieldNumber();
        var bCamel2 = game.getCamels().stream().filter(camel -> camel.getId() == -2).findFirst().orElseThrow();
        game.playSpectatorCard(1, oldFieldNumber - 1, Direction.FORWARD);
        int i = 3;
        while (i > 0) {
            game.moveVisualizedFor(1);
            game.moveVisualizedFor(2);
            game.rollDiceAndMoveCamel(i % 2 + 1);
            i--;
        }
        game.moveVisualizedFor(1);
        game.moveVisualizedFor(2);
        int[] positions = new int[]{bCamel1.getField().getFieldNumber(), bCamel2.getField().getFieldNumber()};
        assertTrue(Arrays.stream(positions).anyMatch(p -> p == oldFieldNumber - 2));

    }

    @Test
    void anyAction_shouldAddOneToTurnCounter_whenCalled() {
        // given
        game.start(List.of(1, 2));
        assertEquals(0, game.getTurns());
        // when
        game.rollDiceAndMoveCamel(1);
        game.moveVisualizedFor(1);
        game.moveVisualizedFor(2);
        // then
        assertEquals(1, game.getTurns());

        game.rollDiceAndMoveCamel(2);
        game.moveVisualizedFor(1);
        game.moveVisualizedFor(2);
        assertEquals(2, game.getTurns());
    }

    @Test
    void joiningAsPlayer_shouldThrowDomainException_whenPlayerNameIsTooLong() {
        assertThrows(DomainException.class, () -> game.joinAsPlayer(3, "123456789ABCDEFGHIJKLMNOP"));
    }

    @Test
    void joiningAsPlayer_shouldThrowDomainException_whenPlayerNameIsEmpty() {
        assertThrows(DomainException.class, () -> game.joinAsPlayer(3, ""));
    }

    @Test
    void creatingAGame_shouldThrowIllegalArgumentException_whenTheNameIsTooLong() {
        assertThrows(IllegalArgumentException.class, () -> new Game(1, "123456789ABCDEFGHIJKLMNOP", null, null));
    }

    @Test
    void creatingAGame_shouldThrowIllegalArgumentException_whenTheNameIsEmpty() {
        assertThrows(IllegalArgumentException.class, () -> new Game(1, "", null, null));
    }

    @Test
    void removePlayer_shouldAdvanceToNextPlayer_whenCurrentPlayerDisconnects() {
        //given
        game.start(List.of(1, 2));

        //when
        game.removeParticipant(1);

        //then
        assertEquals(2, game.currentPlayer().getId());
    }

    @Test
    void moveTimeRemaining_shouldBeSmallerThenMinusOne_whenNoPlayerIsActive() {
        assertThat(game.getPlayerTime(), lessThan(-1));
        game.start();
        assertThat(game.getPlayerTime(), greaterThan(-1));
        game.pause();
        assertThat(game.getPlayerTime(), lessThan(-1));
        game.resume();
        assertThat(game.getPlayerTime(), lessThan(-1));
    }

    @Test
    @SneakyThrows
    void moveTimeRemaining_shouldBeMinusOne_whenLastPlayerRanOutOfTime() {
        game.start();
        sleep(game.getPlayerTime()+10);
        assertEquals(-1, game.getPlayerTime());
    }

    @Test
    void whenGameIsStarted_nextPhaseIs_Playing() {
        game.start();
        assertEquals(GamePhase.PLAYING, game.getGamePhase());
    }

    @Test
    void whenDiceIsRolled_theCurrentPlayer_getsACoin() {
        game.start();
        var player = game.currentPlayer();
        var coins = player.getCoins();
        game.rollDiceAndMoveCamel(player.getId());
        assertEquals(coins + 1, player.getCoins());
    }

    @Nested
    class GameTestNested {

        private Game game;

        @BeforeEach
        public void setupGameForTest() {
            var config = new GameConfiguration(
                20, 5, 4, 3, 120_000,
                IllegalMovePenalty.FORFEIT_CURRENT_STAGE, 1000 * 60 * 60 * 2 /* 2h */, 7, 10_000, 2);

            game = new Game(1, "TestGame", config, (a, b) -> {
            });

            game.joinAsPlayer(1, "Player 1");
            game.joinAsPlayer(2, "Player 2");
            game.start(List.of(1, 2));
        }

        @Test
        void playFinishCard_playerShouldBePunished_whenFinishCardForTheCamelWasAlreadyPlayed() {
            //given
            game.playFinishCard(1, 1, true);
            game.moveVisualizedFor(1);
            game.moveVisualizedFor(2);
            game.playFinishCard(2, 1, false);
            game.moveVisualizedFor(1);
            game.moveVisualizedFor(2);

            //when
            assertThrows(IllegalMoveException.class, () -> {
                game.playFinishCard(1, 1, true);
            });

            //then
            final Player player1 = game.getPlayers().stream().filter(player -> player.getId() == 1).findFirst().orElseThrow();
            assertEquals(Player.State.CURRENT_STAGE_FORFEIT, player1.getState());
        }

        //legal playSpectatorCard
        @Test
        void playSpectatorCard_isPlayed_WhenCardStillInPossessionAndFieldIsLegal() {
            //given

            //when
            game.playSpectatorCard(1, 10, Direction.FORWARD);

            //then
            final Field field10 = game.getFields().stream().filter(field -> field.getFieldNumber() == 10).findFirst().orElseThrow();
            final Player player1 = game.getPlayers().stream().filter(player -> player.getId() == 1).findFirst().orElseThrow();
            assertEquals(new SpectatorCard(player1, Direction.FORWARD), field10.getSpectatorCard());
            assertTrue(player1.isSpectatorCardUsed());
        }

        //illegal playSpectatorCards Tests
        @Test
        void playSpectatorCard_playerIsPunished_WhenItsNotHisTurn() {
            //given

            //when
            assertThrows(IllegalMoveException.class, () -> {
                game.playSpectatorCard(2, 10, Direction.FORWARD);
            });

            //player 1 makes a turn to check if player2 punish works
            game.playSpectatorCard(1, 10, Direction.FORWARD);

            //then player2 was punished, still hasnt played his Spectator Card and its again player1s turn
            final Player player1 = game.getPlayers().stream().filter(player -> player.getId() == 1).findFirst().orElseThrow();
            final Player player2 = game.getPlayers().stream().filter(player -> player.getId() == 2).findFirst().orElseThrow();
            assertEquals(Player.State.CURRENT_STAGE_FORFEIT, player2.getState());
            assertFalse(player2.isSpectatorCardUsed());
            assertEquals(player1, game.currentPlayer());
        }

        @Test
        void playSpectatorCard_playerIsPunished_WhenSpectatorCardIsAlreadyUsed() {
            //given
            game.playSpectatorCard(1, 10, Direction.FORWARD);
            game.moveVisualizedFor(1);
            game.moveVisualizedFor(2);
            game.playSpectatorCard(2, 5, Direction.FORWARD);
            game.moveVisualizedFor(1);
            game.moveVisualizedFor(2);

            //when
            assertThrows(IllegalMoveException.class, () -> {
                game.playSpectatorCard(1, 15, Direction.FORWARD);
            });

            //then
            final Player player1 = game.getPlayers().stream().filter(player -> player.getId() == 1).findFirst().orElseThrow();
            assertEquals(Player.State.CURRENT_STAGE_FORFEIT, player1.getState());
            assertTrue(player1.isSpectatorCardUsed());
        }

        @Test
        void playSpectatorCard_playerIsPunished_whenFieldIsIllegal() {
            //given
            game.playSpectatorCard(1, 10, Direction.FORWARD);
            game.moveVisualizedFor(1);
            game.moveVisualizedFor(2);

            //when
            assertThrows(IllegalMoveException.class, () -> {
                game.playSpectatorCard(2, 11, Direction.FORWARD);
            });

            //then
            final Player player2 = game.getPlayers().stream().filter(player -> player.getId() == 2).findFirst().orElseThrow();
            assertEquals(Player.State.CURRENT_STAGE_FORFEIT, player2.getState());
            assertFalse(player2.isSpectatorCardUsed());
        }

        @Test
        void playerTurnFinished_shouldEndTheCurrentLap_WhenTooManyPlayersPunished() {
            //given
            game.playSpectatorCard(1, 10, Direction.FORWARD);
            game.moveVisualizedFor(1);
            game.moveVisualizedFor(2);
            game.playSpectatorCard(2, 5, Direction.FORWARD);
            game.moveVisualizedFor(1);
            game.moveVisualizedFor(2);

            //when
            assertThrows(IllegalMoveException.class, () -> {
                game.playSpectatorCard(1, 15, Direction.FORWARD);
            });
            game.moveVisualizedFor(1);
            game.moveVisualizedFor(2);
            assertThrows(IllegalMoveException.class, () -> {
                game.playSpectatorCard(2, 15, Direction.FORWARD);
            });
            game.moveVisualizedFor(1);
            game.moveVisualizedFor(2);

            //then
            final Player player1 = game.getPlayers().stream().filter(player -> player.getId() == 1).findFirst().orElseThrow();
            assertFalse(player1.isSpectatorCardUsed());
        }

        @Test
        void pauseAndResume_shouldSetGamePhaseCorrectly_whenCalled() {
            // when
            var future = game.pause();

            // then
            assertTrue(future.isDone());
            assertEquals(GamePhase.PAUSED, game.getGamePhase());

            game.resume();
            assertEquals(GamePhase.VISUALIZING, game.getGamePhase());
        }

        @Test
        void cancel_shouldSetLeaderboardCorrectly_whenCalled() {
            // when
            game.cancel(List.of(2, 1));

            // then
            assertEquals(GamePhase.FINISHED, game.getGamePhase());
            assertEquals(2, game.getLeaderboard().size());

            assertEquals(2, game.getLeaderboard().get(0).getId());
            assertEquals(1, game.getLeaderboard().get(1).getId());
        }

        @Test
        void forfeitGamePenalty_shouldEndGame_whenAllPlayersAreBanned() {
            // given
            var gameConfig = new GameConfiguration(20, 5, 4, 3, 3000, IllegalMovePenalty.FORFEIT_GAME, 1000 * 60 * 60 * 2 /* 2h */, 7, 10_000, 2);
            game = new Game(1, "TestGame", gameConfig, (a, b) -> {
            });
            game.joinAsPlayer(1, "Player 1");
            game.joinAsPlayer(2, "Player 2");
            game.start(List.of(1,2));

            // when
            var exception = assertThrows(IllegalMoveException.class, () -> game.rollDiceAndMoveCamel(2));
            assertEquals("Client 2 is not on the turn. Expected client: 1", exception.getMessage());

            //
            assertEquals(GamePhase.PLAYING, game.getGamePhase());
            game.rollDiceAndMoveCamel(1);
            assertEquals(1, game.getPlayers().getFirst().getId()); // client 1 is allowed to still play on it's own

            // last player leaves game ⇒ no one left to play
            game.removeParticipant(1);

            // then
            assertEquals(GamePhase.FINISHED, game.getGamePhase());
        }
    }
}
