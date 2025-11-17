package cameldown.camelup.server.game.handler.lobby;

import cameldown.camelup.interfacedefinition.game.v3.Packet;
import cameldown.camelup.interfacedefinition.game.v3.RequestRecentGames;
import cameldown.camelup.server.application.ClientPacketHandler;
import cameldown.camelup.server.application.Sender;
import cameldown.camelup.server.context.Context;
import cameldown.camelup.server.game.domain.service.GameService;
import cameldown.camelup.server.game.mapper.RecentGamesMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Handles client packets of Type {@link  RequestRecentGames}.
 * Retrieves and send back a list of recent games to the client.
 */
@RequiredArgsConstructor

public class RequestRecentGamesPacketHandler implements ClientPacketHandler<RequestRecentGames> {

    private static final Logger logger = LoggerFactory.getLogger(RequestRecentGamesPacketHandler.class);

    private final GameService gameService;
    private final RecentGamesMapper recentGamesMapper;

    /**
     * Retrieves and sends back a list of recent games to the client.
     *
     * @param context the context of the client
     * @param content content of the package
     * @param sender  back-channel to send messages back to the client
     */
    @Override
    public void handleClientPacket(final Context context, final RequestRecentGames content, final Sender sender) {
        logger.trace("Request recent games");
        var games = gameService.listRecentGames(content.getNumGames());
        var recentGames = recentGamesMapper.map(games);

        sender.send(context.clientId(), Packet.builder()
            .withType(Packet.Type.RECENT_GAMES)
            .withContent(recentGames)
            .build());
    }
}
