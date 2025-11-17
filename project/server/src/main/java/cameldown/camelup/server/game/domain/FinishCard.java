package cameldown.camelup.server.game.domain;

/**
 * A finish card is associated with a player and a camel,
 * it can be used by the player to bet on a camel being on the first or last place.
 *
 * @param player The player who placed the bet
 * @param camel  The camel the player bets on
 */

public record FinishCard(Player player, Camel camel) {
}
