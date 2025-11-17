package cameldown.camelup.server.game.handler.playeraction;

import cameldown.camelup.interfacedefinition.game.v3.FinalBet;
import cameldown.camelup.server.application.ClientPacketHandler;
import cameldown.camelup.server.application.FeedbackPacketFactory;
import cameldown.camelup.server.application.Sender;
import cameldown.camelup.server.context.Context;
import cameldown.camelup.server.game.domain.service.GameService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static cameldown.camelup.interfacedefinition.game.v3.Packet.Type.FINAL_BET;

/**
 * Handles client packets of Type {@link FinalBet}.
 * Places a final bet for the client.
 */
@RequiredArgsConstructor
public class FinalBetPacketHandler implements ClientPacketHandler<FinalBet> {

    private static final Logger logger = LoggerFactory.getLogger(FinalBetPacketHandler.class);

    private final FeedbackPacketFactory feedbackPacketFactory;
    private final GameService gameService;

    /**
     * Places a final bet for the client and triggers a game state update afterward.
     *
     * @param context the context of the client
     * @param content content of the package
     * @param sender  back-channel to send messages back to the client
     */
    @Override
    public void handleClientPacket(final Context context, final FinalBet content, final Sender sender) {
        logger.trace("Final bet");

        var feedbackPacket = feedbackPacketFactory.runWithFeedback(() -> {
            gameService.finalBet(context.clientId(), content.getId(), content.getIsFirst());
        }, FINAL_BET);

        sender.send(context.clientId(), feedbackPacket);

        logger.trace("Raising game changed event because client {} tried to final bet", context.clientId());
        gameService.raiseGameChangedEventForAllParticipants(context.clientId());
    }
}
