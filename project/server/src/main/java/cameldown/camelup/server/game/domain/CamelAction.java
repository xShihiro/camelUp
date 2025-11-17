package cameldown.camelup.server.game.domain;

/**
 * @param camel The camel that moves
 * @param moves The number of fields the camel moves. This number is always positive, even for backward camels
 */
public record CamelAction(Camel camel, int moves) {

}
