package cameldown.camelup.server.game.domain;

/**
 * Spectator cards can be placed on a specific field by a player every stage.
 * The player can choose if the camel stack moves forward or backwards, once it enters the field.
 *
 * @param owner     The player who placed the spectator card.
 * @param direction The direction in which the camel stack is moved.
 */
public record SpectatorCard(Player owner, Direction direction) {
}
