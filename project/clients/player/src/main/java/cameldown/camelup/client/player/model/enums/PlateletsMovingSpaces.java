package cameldown.camelup.client.player.model.enums;

public enum PlateletsMovingSpaces{
    BACKWARD(-1),
    FORWARD(1);

    private final int value;

    PlateletsMovingSpaces(int value) {
        this.value = value;
    }

    public static PlateletsMovingSpaces fromValue(int value) {
        for (PlateletsMovingSpaces space : PlateletsMovingSpaces.values()) {
            if (space.getValue() == value) {
                return space;
            }
        }
        throw new IllegalArgumentException();
    }

    public int getValue() {
        return value;
    }
}
