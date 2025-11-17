package cameldown.camelup.server.game.handler.playeraction;

import cameldown.camelup.interfacedefinition.game.v3.PlacePlayerCard;
import cameldown.camelup.server.application.ClientPacketHandler;
import cameldown.camelup.server.application.FeedbackPacketFactory;
import cameldown.camelup.server.application.Sender;
import cameldown.camelup.server.context.Context;
import cameldown.camelup.server.game.domain.DomainException;
import cameldown.camelup.server.game.domain.service.GameService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static cameldown.camelup.interfacedefinition.game.v3.Packet.Type.PLACE_PLAYER_CARD;

/**
 * Handles client packets of Type {@link PlacePlayerCard}.
 */
@RequiredArgsConstructor
public class PlacePlayerCardPacketHandler implements ClientPacketHandler<PlacePlayerCard> {

    private static final Logger logger = LoggerFactory.getLogger(PlacePlayerCardPacketHandler.class);

    private final FeedbackPacketFactory feedbackPacketFactory;
    private final GameService gameService;

    /**
     * Places a player card for the client and triggers a game state update afterward.
     *
     * @param context the context of the client
     * @param content content of the package
     * @param sender  back-channel to send messages back to the client
     */
    @Override
    public void handleClientPacket(final Context context, final PlacePlayerCard content, final Sender sender) {
        logger.trace("Placing player card");

        var feedbackPacket = feedbackPacketFactory.runWithFeedback(() -> {
            if (content.getSpaceId()==null || !(content.getMovingDirection()==1 || content.getMovingDirection()==-1)){
                throw new DomainException("spaceId or movingDirection is wrong, null, or missing");
            }
            gameService.placePlayerCard(context.clientId(), content.getSpaceId(), content.getMovingDirection()==1);
        }, PLACE_PLAYER_CARD);

        sender.send(context.clientId(), feedbackPacket);

        logger.trace("Raising game changed event because client {} tried to place player card", context.clientId());
        gameService.raiseGameChangedEventForAllParticipants(context.clientId());
    }
}
