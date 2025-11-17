package cameldown.camelup.server.game.domain;

/**
 * Represents a betting slip in the game.
 *
 * @param value contains value of the betting slip
 * @param camel camel on which the bet is placed
 */

public record BettingSlip(int value, Camel camel) {
}