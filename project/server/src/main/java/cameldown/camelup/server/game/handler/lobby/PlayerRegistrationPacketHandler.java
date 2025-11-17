package cameldown.camelup.server.game.handler.lobby;

import cameldown.camelup.interfacedefinition.game.v3.PlayerRegistration;
import cameldown.camelup.server.application.ClientPacketHandler;
import cameldown.camelup.server.application.ClientService;
import cameldown.camelup.server.application.FeedbackPacketFactory;
import cameldown.camelup.server.application.Sender;
import cameldown.camelup.server.context.Context;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static cameldown.camelup.interfacedefinition.game.v3.Packet.Type.PLAYER_REGISTRATION;

/**
 * Handles client packets of Type {@link  PlayerRegistration}.
 * Registers client as player with name.
 */
@RequiredArgsConstructor
public class PlayerRegistrationPacketHandler implements ClientPacketHandler<PlayerRegistration> {

    private static final Logger logger = LoggerFactory.getLogger(PlayerRegistrationPacketHandler.class);
    private final FeedbackPacketFactory feedbackPacketFactory;
    private final ClientService clientService;

    /**
     * Registers client as player with name.
     *
     * @param context the context of the client
     * @param content content of the package
     * @param sender  back-channel to send messages back to the client
     */
    @Override
    public void handleClientPacket(final Context context, final PlayerRegistration content, final Sender sender) {
        logger.trace("Registering client {} as player with name \"{}\"", context.clientId(), content.getPlayerName());

        var feedbackPacket = feedbackPacketFactory.runWithFeedback(() -> {
            clientService.registerAsPlayer(context.clientId(), content.getPlayerName());
        }, PLAYER_REGISTRATION);

        sender.send(context.clientId(), feedbackPacket);
    }
}
