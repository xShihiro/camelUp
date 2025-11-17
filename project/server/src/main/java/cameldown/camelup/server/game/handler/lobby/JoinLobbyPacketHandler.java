package cameldown.camelup.server.game.handler.lobby;

import cameldown.camelup.interfacedefinition.game.v3.JoinLobby;
import cameldown.camelup.interfacedefinition.game.v3.SuccessFeedback;
import cameldown.camelup.server.application.ClientPacketHandler;
import cameldown.camelup.server.application.ClientService;
import cameldown.camelup.server.application.FeedbackPacketFactory;
import cameldown.camelup.server.application.Sender;
import cameldown.camelup.server.context.Context;
import cameldown.camelup.server.game.domain.DomainException;
import cameldown.camelup.server.game.domain.GamePhase;
import cameldown.camelup.server.game.domain.service.GameService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicReference;

import static cameldown.camelup.interfacedefinition.game.v3.Packet.Type.JOIN_LOBBY;

/**
 * Receives a {@link JoinLobby} request from the client and delegates the action to the domain {@link GameService}.
 */
@RequiredArgsConstructor
public class JoinLobbyPacketHandler implements ClientPacketHandler<JoinLobby> {

    private static final Logger logger = LoggerFactory.getLogger(JoinLobbyPacketHandler.class);

    private final GameService gameService;
    private final FeedbackPacketFactory feedbackPacketFactory;
    private final ClientService clientService;

    /**
     * Tries to assign the game to the client. If successful, updates the game state for all clients in the game.
     *
     * @param context the context of the client
     * @param content content of the package
     * @param sender  back-channel to send messages back to the client
     */
    @Override
    public void handleClientPacket(final Context context, final JoinLobby content, final Sender sender) {
        final var leaveLobby = isLeaveLobby(content);
        final var gameId = getGameId(context, content, leaveLobby);

        if (leaveLobby) {
            leaveGame(gameId, context.clientId(), content.getJoinAsPlayer(), sender);
        } else {
            joinGame(gameId, context.clientId(), content.getJoinAsPlayer(), sender);
        }
    }

    /**
     * Joins a client to a game
     *
     * @param gameId         the game to join
     * @param clientId       the client who wants to join
     * @param isJoinAsPlayer if the client joins as a player
     * @param sender         the back channel to the client
     */
    private void joinGame(int gameId, int clientId, boolean isJoinAsPlayer, Sender sender) {
        var feedbackPacket = feedbackPacketFactory.runWithFeedback(() -> {

            var client = clientService.getClient(clientId);
            logger.trace("Joining game {}", gameId);
            if (isJoinAsPlayer) {
                if (!client.isPlayer()) {
                    throw new DomainException("Client is not registered as player");
                }
                gameService.joinGameAsPlayer(clientId, client.getName(), gameId);
                return;
            }

            gameService.joinGameAsObserver(clientId, gameId);

        }, JOIN_LOBBY);

        sender.send(clientId, feedbackPacket);

        if (isJoinAsPlayer) {
            logger.trace("Raising game changed event because player {} joined the game {}", clientId, gameId);
            gameService.raiseGameChangedEventForAllParticipantsForGame(gameId);
            return;
        }

        // send current game state only to the joined observer, so it has the context of the game when initialising
        gameService.raiseGameChangedEventForParticipants(gameId, clientId);
    }

    /**
     * Joins a client to a game
     *
     * @param gameId   the game to join
     * @param clientId the client who wants to join
     * @param isPlayer if the client is a player
     * @param sender   the back channel to the client
     */
    private void leaveGame(int gameId, int clientId, boolean isPlayer, Sender sender) {
        final AtomicReference<GamePhase> gameStateBeforeLeaving = new AtomicReference<>();
        gameStateBeforeLeaving.set(gameService.getGame(gameId).getGamePhase());

        var feedbackPacket = feedbackPacketFactory.runWithFeedback(() -> {
            logger.trace("Leaving game {}", gameId);
            gameService.attemptRemoveClientFromGame(clientId);
        }, JOIN_LOBBY);

        sender.send(clientId, feedbackPacket);

        if (((SuccessFeedback) feedbackPacket.getContent()).getSuccess()) {
            if (isPlayer) {
                logger.trace("Raising game changed event because player {} left game {}", clientId, gameId);
                gameService.raiseGameChangedEventForAllParticipantsForGame(gameId);
                return;
            }

            // observer
            if (gameStateChanged(gameId, gameStateBeforeLeaving.get())) {
                logger.trace("Raising game changed event because observer {} left game {} and game phase changed", clientId, gameId);
                gameService.raiseGameChangedEventForAllParticipantsForGame(gameId);
            }
        }
    }

    private boolean gameStateChanged(final int gameId, final GamePhase gameStateBeforeLeaving) {
        return !gameStateBeforeLeaving.equals(gameService.getGame(gameId).getGamePhase());
    }

    private static int getGameId(final Context context, final JoinLobby content, final boolean leaveLobby) {
        var gameId = content.getLobbyId();
        if (leaveLobby) {
            gameId = context.gameId();
        }
        return gameId;
    }

    /**
     * Interprets the packet if the client should leave the lobby
     *
     * @param content JoinLobby packet
     * @return true if client should leave lobby, false if client should join instead
     */
    private static boolean isLeaveLobby(final JoinLobby content) {
        return content.getLobbyId() == -1;
    }
}
