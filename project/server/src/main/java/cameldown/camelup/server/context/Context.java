package cameldown.camelup.server.context;

import lombok.Builder;

import java.util.Set;


/**
 * Minimalist holder to know the context in which the client is operating
 **/
@Builder
public record Context(int clientId, boolean isPlayer, Integer gameId, Set<Integer> clientsInGame) {

}
