package cameldown.camelup.server.application;

import cameldown.camelup.interfacedefinition.game.v3.Packet;
import cameldown.camelup.interfacedefinition.game.v3.SuccessFeedback;
import cameldown.camelup.server.game.domain.DomainException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static cameldown.camelup.interfacedefinition.game.v3.Packet.Type.SUCCESS_FEEDBACK;

/**
 * Factory to create success or error {@link SuccessFeedback}
 */
public class FeedbackPacketFactory {

    private static final Logger logger = LoggerFactory.getLogger(FeedbackPacketFactory.class);

    /**
     * Creates a success packet
     *
     * @param request request for the feedback packet
     * @return packet
     */
    public Packet success(final Packet.Type request) {
        return Packet.builder()
            .withType(SUCCESS_FEEDBACK)
            .withContent(SuccessFeedback.builder()
                .withSuccess(true)
                .withRequest(Packet.builder()
                    .withType(request)
                    .build())
                .build()
            )
            .build();
    }

    /**
     * Creates an error packet
     *
     * @param request request for the feedback packet
     * @return packet
     */
    public Packet error(final Packet.Type request, final String error) {
        return Packet.builder()
            .withType(SUCCESS_FEEDBACK)
            .withContent(SuccessFeedback.builder()
                .withSuccess(false)
                .withRequest(Packet.builder()
                    .withType(request)
                    .build())
                .withError(error)
                .build()
            )
            .build();
    }

    /**
     * Runs a function:
     * <ul>
     * <li> if no {@link DomainException} was thrown in the function, a success packet will be returned</li>
     * <li> otherwise an error packet will be returned</li>
     * </ul>
     *
     * @param runnable function to run
     * @param request  request for the packet
     * @return success or error feedbackpacket
     */
    public Packet runWithFeedback(Runnable runnable, Packet.Type request) {
        try {
            runnable.run();
            return this.success(request);
        } catch (DomainException e) {
            logger.warn("Client action \"{}\" failed with reason \"{}\"", request.value(), e.getMessage());
            return this.error(request, e.getMessage());
        }
    }
}
