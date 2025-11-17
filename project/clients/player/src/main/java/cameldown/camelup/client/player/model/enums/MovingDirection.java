package cameldown.camelup.client.player.model.enums;

public enum MovingDirection{
    BACKWARD(-1),
    FORWARD(1);

    private final int value;

    MovingDirection(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
