package cameldown.camelup.server.application;


import cameldown.camelup.server.context.Context;

/**
 * Handles client packets using custom logic
 *
 * @param <T> Packet type
 */
public interface ClientPacketHandler<T> {

    /**
     * Gets called when a client packet of type T is received
     *
     * @param context the context of the client
     * @param content content of the package
     * @param sender  back-channel to send messages back to the client
     */
    void handleClientPacket(final Context context, final T content, final Sender sender);
}
