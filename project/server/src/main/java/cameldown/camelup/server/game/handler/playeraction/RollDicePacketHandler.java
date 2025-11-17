package cameldown.camelup.server.game.handler.playeraction;

import cameldown.camelup.interfacedefinition.game.v3.RollDice;
import cameldown.camelup.server.application.ClientPacketHandler;
import cameldown.camelup.server.application.FeedbackPacketFactory;
import cameldown.camelup.server.application.Sender;
import cameldown.camelup.server.context.Context;
import cameldown.camelup.server.game.domain.service.GameService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static cameldown.camelup.interfacedefinition.game.v3.Packet.Type.ROLL_DICE;

/**
 * Handles client packets of Type {@link RollDicePacketHandler}.
 */
@RequiredArgsConstructor
public class RollDicePacketHandler implements ClientPacketHandler<RollDice> {

    private static final Logger logger = LoggerFactory.getLogger(RollDicePacketHandler.class);
    private final FeedbackPacketFactory feedbackPacketFactory;
    private final GameService gameService;

    /**
     * Rolls the dice for the client and triggers a game state update afterward.
     *
     * @param context the context of the client
     * @param content content of the package
     * @param sender  back-channel to send messages back to the client
     */
    @Override
    public void handleClientPacket(final Context context, final RollDice content, final Sender sender) {
        logger.trace("Rolling dice");

        var feedbackPacket = feedbackPacketFactory.runWithFeedback(() -> {
            gameService.rollDice(context.clientId());
        }, ROLL_DICE);

        sender.send(context.clientId(), feedbackPacket);

        logger.trace("Raising game changed event because client {} tried to roll dice", context.clientId());
        gameService.raiseGameChangedEventForAllParticipants(context.clientId());
    }
}
