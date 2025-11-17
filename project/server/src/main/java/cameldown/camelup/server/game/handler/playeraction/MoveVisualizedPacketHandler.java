package cameldown.camelup.server.game.handler.playeraction;

import cameldown.camelup.interfacedefinition.game.v3.MoveVisualized;
import cameldown.camelup.server.application.ClientPacketHandler;
import cameldown.camelup.server.application.FeedbackPacketFactory;
import cameldown.camelup.server.application.Sender;
import cameldown.camelup.server.context.Context;
import cameldown.camelup.server.game.domain.service.GameService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicBoolean;

import static cameldown.camelup.interfacedefinition.game.v3.Packet.Type.MOVE_VISUALIZED;

/**
 * Handles client packets of Type {@link MoveVisualized}.
 */
@RequiredArgsConstructor
public class MoveVisualizedPacketHandler implements ClientPacketHandler<MoveVisualized> {

    private static final Logger logger = LoggerFactory.getLogger(MoveVisualizedPacketHandler.class);
    private final FeedbackPacketFactory feedbackPacketFactory;
    private final GameService gameService;

    /**
     * Acknowledges the server that the client has visualized the game.
     * Triggers a game state update when all clients finished visualizing.
     *
     * @param context the context of the client
     * @param content content of the package
     * @param sender  back-channel to send messages back to the client
     */
    @Override
    public void handleClientPacket(final Context context, final MoveVisualized content, final Sender sender) {
        logger.trace("Move visualized");

        final AtomicBoolean allHaveVisualized = new AtomicBoolean(false);
        var feedbackPacket = feedbackPacketFactory.runWithFeedback(() -> {
            allHaveVisualized.set(gameService.moveVisualized(context.clientId()));
        }, MOVE_VISUALIZED);

        sender.send(context.clientId(), feedbackPacket);

        if (allHaveVisualized.get()) {
            logger.trace("Raising game changed event because all clients have finished visualizing");
            gameService.raiseGameChangedEventForAllParticipants(context.clientId());
        }
    }
}
