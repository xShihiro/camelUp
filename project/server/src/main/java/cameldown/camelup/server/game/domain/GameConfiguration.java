package cameldown.camelup.server.game.domain;

import lombok.Getter;

@Getter
public class GameConfiguration {

    /**
     * The maximum allowed configuration number.
     */
    public static final int MAX_CONFIGURATION_NUMBER = 32_768;

    /**
     * The minimum number of fields required in the game.
     */
    public static final int MIN_NUMBER_OF_FIELDS = 3;

    /**
     * The minimum number of betting slips each camel must have.
     */
    public static final int MIN_NUMBER_OF_BETTING_SLIPS_PER_CAMEL = 3;

    /**
     * The lower bound for dice roll results.
     */
    public static final int MAX_DICE_ROLL_RESULT_LOWER_BOUND = 1;

    /**
     * The minimum number of players allowed in the game.
     */
    public static final int MAX_PLAYER_COUNT_LOWER_BOUND = 2;

    /**
     * The maximum number of players allowed in the game.
     */
    public static final int MAX_PLAYER_COUNT_UPPER_BOUND = 6;

    /**
     * The minimum number of turns allowed in the game.
     */
    public static final int MAX_TURNS_LOWER_BOUND = 1;

    /**
     * The minimum number of forward-moving camels required.
     */
    public static final int NUMBER_OF_FORWARD_CAMELS_LOWER_BOUND = 2;

    private final int numberOfFields;
    private final int numberOfBettingSlipsPerCamel;
    private final int maxDiceRollResult;
    private final int thinkingTime;
    private final IllegalMovePenalty illegalMovePenalty;
    private final int maxGameDuration;
    private final int maxTurns;
    private final int visualizationTime;
    private final int maxPlayerCount;
    private final Camels camels;

    /**
     * Creates a new game configuration with specified parameters.
     *
     * @param numberOfFields               The number of fields in the game.
     * @param numberOfBettingSlipsPerCamel The number of betting slips each camel gets.
     * @param maxDiceRollResult            The maximum possible result of a dice roll.
     * @param thinkingTime                 The allowed thinking time per turn.
     * @param illegalMovePenalty           The penalty for making an illegal move.
     * @param maxGameDuration              The maximum duration of the game.
     * @param maxTurns                     The maximum number of turns in the game.
     * @param visualizationTime            The time allocated for visualizing moves.
     * @param maxPlayerCount               The maximum number of players allowed.
     */
    public GameConfiguration(int numberOfFields, int numberOfForwardCamels, int numberOfBettingSlipsPerCamel,
                             int maxDiceRollResult, int thinkingTime, final IllegalMovePenalty illegalMovePenalty,
                             final int maxGameDuration, final int maxTurns, final int visualizationTime,
                             final int maxPlayerCount) {
        this(numberOfFields, validateAndGenerateCamels(numberOfForwardCamels), numberOfBettingSlipsPerCamel, maxDiceRollResult, thinkingTime, illegalMovePenalty, maxGameDuration, maxTurns, visualizationTime, maxPlayerCount);
    }

    public GameConfiguration(int numberOfFields, Camels camels, int numberOfBettingSlipsPerCamel,
                             int maxDiceRollResult, int thinkingTime, final IllegalMovePenalty illegalMovePenalty,
                             final int maxGameDuration, final int maxTurns, final int visualizationTime,
                             final int maxPlayerCount) {
        validateNumberOfFields(numberOfFields);
        validateNumberOfBettingSlipsPerCamel(numberOfBettingSlipsPerCamel);
        validateDiceRollResult(numberOfFields, maxDiceRollResult);
        validatePlayerCount(maxPlayerCount);
        validateMaxTurns(maxTurns);
        validateCamels(camels);

        this.maxPlayerCount = maxPlayerCount;
        this.visualizationTime = visualizationTime;
        this.numberOfFields = numberOfFields;
        this.numberOfBettingSlipsPerCamel = numberOfBettingSlipsPerCamel;
        this.maxDiceRollResult = maxDiceRollResult;
        this.thinkingTime = thinkingTime;
        this.illegalMovePenalty = illegalMovePenalty;
        this.maxGameDuration = maxGameDuration;
        this.maxTurns = maxTurns;
        this.camels = camels;
    }

    /**
     * Validates and generates the camel collection based on the number of forward camels.
     *
     * @param numberOfForwardCamels The number of forward-moving camels.
     * @return A {@code Camels} instance based on the given number of forward camels.
     */
    private static Camels validateAndGenerateCamels(final int numberOfForwardCamels) {
        validateNumberOfForwardCamels(numberOfForwardCamels);
        return Camels.fromNumberOfForwardCamels(numberOfForwardCamels);
    }

    /**
     * Ensures the given camel collection is valid.
     *
     * @param camels The camel collection to validate.
     * @throws IllegalArgumentException if the camel collection is invalid.
     */
    private static void validateCamels(Camels camels) {
        if (camels == null) {
            throw new IllegalArgumentException("Camels cannot be null");
        }
        validateNumberOfForwardCamels(camels.getForwardCamels().size());
    }

    /**
     * Validates the maximum number of turns allowed in the game.
     *
     * @param maxTurns The maximum number of turns.
     * @throws IllegalArgumentException if maxTurns is below the lower bound.
     */
    private static void validateMaxTurns(final int maxTurns) {
        if (maxTurns < MAX_TURNS_LOWER_BOUND) {
            throw new IllegalArgumentException("maxTurns cant be lower than " + MAX_TURNS_LOWER_BOUND);
        }
    }

    /**
     * Validates the number of players allowed in the game.
     *
     * @param maxPlayerCount The maximum number of players.
     * @throws IllegalArgumentException if the number of players is out of bounds.
     */
    private static void validatePlayerCount(final int maxPlayerCount) {
        // The interface document requires the maxPlayerCount to be configurable.
        if (maxPlayerCount < MAX_PLAYER_COUNT_LOWER_BOUND || maxPlayerCount > MAX_PLAYER_COUNT_UPPER_BOUND) {
            throw new IllegalArgumentException("maxPlayerCount must be between " + MAX_PLAYER_COUNT_LOWER_BOUND + " and " + MAX_PLAYER_COUNT_UPPER_BOUND);
        }
    }

    /**
     * Validates the maximum dice roll result based on the number of fields.
     *
     * @param numberOfFields    The total number of fields.
     * @param maxDiceRollResult The maximum dice roll result.
     * @throws IllegalArgumentException if the dice roll result is out of valid range.
     */
    private static void validateDiceRollResult(final int numberOfFields, final int maxDiceRollResult) {
        // (16) Let p ∈ N be a configurable natural number with p ≤ n/3.
        // A die randomly generates a natural number between {1, ..., p}.
        // This number is called the number of eyes.
        final int maxMaxDiceRollResult = numberOfFields / 3;
        if (maxDiceRollResult < MAX_DICE_ROLL_RESULT_LOWER_BOUND || maxDiceRollResult > maxMaxDiceRollResult) {
            throw new IllegalArgumentException("maxDiceRollResult must be between " + MAX_DICE_ROLL_RESULT_LOWER_BOUND + " and " + maxMaxDiceRollResult);
        }
    }

    /**
     * Validates the number of forward-moving camels.
     *
     * @param numberOfForwardCamels The number of forward camels.
     * @throws IllegalArgumentException if the number of camels is out of valid range.
     */
    private static void validateNumberOfForwardCamels(final int numberOfForwardCamels) {
        //  (7) There are at least two forward-running camels.
        if (numberOfForwardCamels < NUMBER_OF_FORWARD_CAMELS_LOWER_BOUND || numberOfForwardCamels > MAX_CONFIGURATION_NUMBER) {
            throw new IllegalArgumentException("numberOfForwardCamels must be between " + NUMBER_OF_FORWARD_CAMELS_LOWER_BOUND + " and " + MAX_CONFIGURATION_NUMBER);
        }
    }

    /**
     * Validates the number of betting slips assigned to each camel.
     *
     * @param numberOfBettingSlipsPerCamel The number of betting slips per camel.
     * @throws IllegalArgumentException if the number of betting slips is out of valid range.
     */
    private static void validateNumberOfBettingSlipsPerCamel(final int numberOfBettingSlipsPerCamel) {
        // (11) For m ∈ {3, ..., ∞} there are exactly m betting slips w_1, w_2, ... , w_m for each forward-running camel.
        if (numberOfBettingSlipsPerCamel < MIN_NUMBER_OF_BETTING_SLIPS_PER_CAMEL || numberOfBettingSlipsPerCamel > MAX_CONFIGURATION_NUMBER) {
            throw new IllegalArgumentException("numberOfBettingSlipsPerCamel must be between " + MIN_NUMBER_OF_BETTING_SLIPS_PER_CAMEL + " and " + MAX_CONFIGURATION_NUMBER);
        }
    }

    /**
     * Validates the total number of fields in the game.
     *
     * @param numberOfFields The number of fields.
     * @throws IllegalArgumentException if the number of fields is out of valid range.
     */
    private static void validateNumberOfFields(final int numberOfFields) {
        // (2) The board consists of a configurable number n ∈ N≥3 fields, which are arranged in a
        // circular course.
        if (numberOfFields < MIN_NUMBER_OF_FIELDS || numberOfFields > MAX_CONFIGURATION_NUMBER) {
            throw new IllegalArgumentException("numberOfFields must be between " + MIN_NUMBER_OF_FIELDS + " and " + MAX_CONFIGURATION_NUMBER);
        }
    }

    /**
     * Returns the number of forward-moving camels in the game.
     *
     * @return The count of forward-moving camels.
     */
    public int getNumberOfForwardCamels() {
        return camels.getForwardCamels().size();
    }
}