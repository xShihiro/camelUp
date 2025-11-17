package cameldown.camelup.server.application;

import cameldown.camelup.interfacedefinition.game.v3.*;
import cameldown.camelup.server.context.ContextFactory;
import cameldown.camelup.server.game.handler.lobby.JoinLobbyPacketHandler;
import cameldown.camelup.server.game.handler.lobby.PlayerRegistrationPacketHandler;
import cameldown.camelup.server.game.handler.lobby.RequestLobbyListPacketHandler;
import cameldown.camelup.server.game.handler.lobby.RequestRecentGamesPacketHandler;
import cameldown.camelup.server.game.handler.playeraction.*;
import com.google.gson.Gson;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

/**
 * Delegates packets from the client to corresponding handlers,
 * while casting the packet content to a more specific object.
 */
@RequiredArgsConstructor
public class ClientPacketDelegator {
    private static final Logger logger = LoggerFactory.getLogger(ClientPacketDelegator.class);

    private final Gson gson;
    private final ContextFactory contextFactory;
    private final RollDicePacketHandler rollDicePacketHandler;
    private final PlayerRegistrationPacketHandler playerRegistrationPacketHandler;
    private final JoinLobbyPacketHandler joinLobbyPacketHandler;
    private final MoveVisualizedPacketHandler moveVisualizedPacketHandler;
    private final RequestRecentGamesPacketHandler requestRecentGamesPacketHandler;
    private final RequestLobbyListPacketHandler requestLobbyListPacketHandler;
    private final FinalBetPacketHandler finalBetPacketHandler;
    private final StageBetPacketHandler stageBetPacketHandler;
    private final PlacePlayerCardPacketHandler placePlayerCardPacketHandler;

    public void delegatePacket(final Packet packet, final int clientId, final Sender sender) {
        final var context = contextFactory.create(clientId);

        // always append clientId, gameId and isPlayer to logs for the current Thread
        try (final var mdcClient = MDC.putCloseable("[clientId", context.clientId() + "]")) {
            try (final var mdcRole = MDC.putCloseable("[isPlayer", context.isPlayer() + "]")) {
                try (final var mdcGame = MDC.putCloseable("[gameId", context.gameId() + "]")) {
                    try {
                        switch (packet.getType()) {
                            case Packet.Type.PLAYER_REGISTRATION:
                                playerRegistrationPacketHandler.handleClientPacket(context, toContent(packet, PlayerRegistration.class), sender);
                                break;
                            case Packet.Type.REQUEST_LOBBY_LIST:
                                requestLobbyListPacketHandler.handleClientPacket(context, toContent(packet, RequestLobbyList.class), sender);
                                break;
                            case Packet.Type.JOIN_LOBBY:
                                joinLobbyPacketHandler.handleClientPacket(context, toContent(packet, JoinLobby.class), sender);
                                break;
                            case Packet.Type.REQUEST_RECENT_GAMES:
                                requestRecentGamesPacketHandler.handleClientPacket(context, toContent(packet, RequestRecentGames.class), sender);
                                break;
                            // game
                            case Packet.Type.ROLL_DICE:
                                rollDicePacketHandler.handleClientPacket(context, toContent(packet, RollDice.class), sender);
                                break;
                            case Packet.Type.MOVE_VISUALIZED:
                                moveVisualizedPacketHandler.handleClientPacket(context, toContent(packet, MoveVisualized.class), sender);
                                break;
                            case Packet.Type.FINAL_BET:
                                finalBetPacketHandler.handleClientPacket(context, toContent(packet, FinalBet.class), sender);
                                break;
                            case Packet.Type.PLACE_PLAYER_CARD:
                                placePlayerCardPacketHandler.handleClientPacket(context, toContent(packet, PlacePlayerCard.class), sender);
                                break;
                            case Packet.Type.STAGE_BET:
                                stageBetPacketHandler.handleClientPacket(context, toContent(packet, StageBet.class), sender);
                                break;
                            default:
                                throw new IllegalArgumentException("Unknown PacketType: " + packet.getType());
                        }
                    } catch (final Exception e) {
                        logger.error("Error occurred during packet delegation", e);
                    }
                }
            }
        }
    }

    /**
     * Converts packet content to the provided class
     *
     * @param packet packet
     * @param clazz  class to convert the content to
     * @param <T>    class type to convert the content to
     * @return converted content
     */
    private <T> T toContent(final Packet packet, final Class<T> clazz) {
        return gson.fromJson(gson.toJson(packet.getContent()), clazz);
    }
}

