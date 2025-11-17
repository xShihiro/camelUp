package cameldown.camelup.server.game.domain;

/**
 * Represents a field on the game board.
 * each field has a unique number and can contain a stack of camels and optionally a spectator card.
 */
public class Field {

    /**
     * The unique number identifying the field.
     */
    private final int fieldNumber;

    /**
     * The stack of camels on this field (never null).
     */
    // camelStack is never null.
    // If a spectatorCard is on the field, then camelStack.empty() is true, but camelStack != null.
    private final CamelStack camelStack = new CamelStack();

    /**
     * The spectator card placed on this field (can be null).
     */
    private SpectatorCard spectatorCard = null;

    /**
     * Creates a new field with the specified number.
     *
     * @param fieldNumber The unique identifier of the field.
     */
    public Field(int fieldNumber) {
        this.fieldNumber = fieldNumber;
    }

    /**
     * Returns the stack of camels currently on this field
     */
    public CamelStack getCamelStack() {
        return camelStack;
    }

    /**
     * Returns the unique field number
     */
    public int getFieldNumber() {
        return fieldNumber;
    }

    /**
     * Returns the spectator card placed on this field, if any.
     *
     * @return The spectator card, or {@code null} if none is present.
     */
    public SpectatorCard getSpectatorCard() {
        return spectatorCard;
    }

    /**
     * Places a spectator card on this field.
     */
    public void setSpectatorCard(SpectatorCard spectatorCard) {
        this.spectatorCard = spectatorCard;
    }

    /**
     * check if a SpectatorCard is on The Field
     *
     * @return {@code true} if a spectator card is present, otherwise {@code false}.
     */
    public boolean hasSpectatorCard() {
        return spectatorCard != null;
    }
}
