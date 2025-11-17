package cameldown.camelup.client.admin.service;

import lombok.Getter;

import java.util.Optional;

public enum Time {
    MS("ms", 1),
    S("s", 1000),
    MIN("min", 60000);

    private final String label;
    @Getter
    private final int multiplier;

    Time(String label, int multiplier) {
        this.label = label;
        this.multiplier = multiplier;
    }

    public Optional<Integer> convertTime(Time intoUnit, int value) {
        int valueInMs = value * this.multiplier;

        if (valueInMs < intoUnit.multiplier) { return Optional.empty(); }

        return Optional.of(valueInMs / intoUnit.multiplier);
    }

    public Optional<Integer> intoMs(int value) {
        return convertTime(Time.MS, value);
    }

    @Override
    public String toString() {
        return this.label;
    }
}
