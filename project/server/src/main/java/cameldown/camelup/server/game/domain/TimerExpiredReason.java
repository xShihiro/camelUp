package cameldown.camelup.server.game.domain;

/**
 * Represents the possible reasons why a game-related timer has expired.
 * Each reason corresponds to a specific type of timeout event in the game.
 */
public enum TimerExpiredReason {

    /**
     * The player's thinking time has run out.
     */
    THINKING_TIME_OVER,

    /**
     * The total game time has expired.
     */
    GAME_TIME_OVER,

    /**
     * The visualization phase has exceeded its allowed time.
     */
    VISUALIZATION_TIME_OVER
}
