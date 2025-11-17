package cameldown.camelup.server.game.handler.lobby;

import cameldown.camelup.interfacedefinition.game.v3.Packet;
import cameldown.camelup.interfacedefinition.game.v3.RequestLobbyList;
import cameldown.camelup.server.application.ClientPacketHandler;
import cameldown.camelup.server.application.Sender;
import cameldown.camelup.server.context.Context;
import cameldown.camelup.server.game.domain.service.GameService;
import cameldown.camelup.server.game.mapper.LobbyListMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Handles client packets of Type {@link  RequestLobbyList}.
 * Retrieves and sends back a list of available lobbies to the client.
 */
@RequiredArgsConstructor
public class RequestLobbyListPacketHandler implements ClientPacketHandler<RequestLobbyList> {

    private static final Logger logger = LoggerFactory.getLogger(RequestLobbyListPacketHandler.class);

    private final GameService gameService;
    private final LobbyListMapper lobbyListMapper;

    /**
     * Retrieves and sends back a list of available lobbies to the client.
     *
     * @param context the context of the client
     * @param content content of the package
     * @param sender  back-channel to send messages back to the client
     */
    @Override
    public void handleClientPacket(final Context context, final RequestLobbyList content, final Sender sender) {
        logger.trace("Requesting lobby list");

        var games = gameService.listCurrentGames();
        var lobbyList = lobbyListMapper.map(games);

        sender.send(context.clientId(), Packet.builder()
            .withType(Packet.Type.LOBBY_LIST)
            .withContent(lobbyList)
            .build());
    }
}
