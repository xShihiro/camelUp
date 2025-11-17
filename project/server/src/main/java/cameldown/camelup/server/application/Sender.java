package cameldown.camelup.server.application;

import cameldown.camelup.interfacedefinition.game.v3.Packet;
import lombok.NonNull;

import java.util.Set;

/**
 * Interface to send packets to one or multiple clients
 */
public interface Sender {
    /**
     * Sends a packet to multiple clients
     *
     * @param clientIds clientIds
     * @param packet    the packet to send
     */
    void send(@NonNull Set<Integer> clientIds, @NonNull Packet packet);

    /**
     * Sends a packet to one client
     *
     * @param clientId clientId
     * @param packet   the packet to send
     */
    void send(int clientId, @NonNull Packet packet);
}
