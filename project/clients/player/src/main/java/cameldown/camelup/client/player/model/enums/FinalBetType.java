package cameldown.camelup.client.player.model.enums;

public enum FinalBetType{
    FIRST("first"),
    LAST("last");

    private final String value;

    FinalBetType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
