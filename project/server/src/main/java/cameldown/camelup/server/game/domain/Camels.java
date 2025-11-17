package cameldown.camelup.server.game.domain;

import java.util.*;
import java.util.stream.Stream;

/**
 * The {@code Camels} class manages a collection of {@link Camel} objects.
 */
public class Camels {

    /**
     * A map containing all camels by their ID.
     */
    private final Map<Integer, Camel> allCamels = new HashMap<>();

    /**
     * An Enum-Map containing all camels by their {@link Direction}.
     */
    private final Map<Direction, List<Camel>> camelsByDirection = new EnumMap<>(Direction.class){{
        put(Direction.FORWARD, new ArrayList<>());
        put(Direction.BACKWARD, new ArrayList<>());
    }};

    /**
     * Constructs a {@code Camels} instance and initializes it with the given set of camels.
     *
     * @param camels a set of {@link Camel} objects to be managed by this class
     */
    private Camels(Stream<Camel> camels) {
        camels.forEach(this::addCamelToCollection);
    }

    /**
     * Constructs a {@code Camels} instance and initializes it with the given number of camels.
     *
     * @param numberOfForwardCamels number of forward-running camels to be generated on
     */
    private Camels(final int numberOfForwardCamels) {
        for (int camelId = 0; camelId < numberOfForwardCamels; camelId++) {
            var fwCamel = new Camel(camelId, ColorGenerator.randomHexColor(), Direction.FORWARD);
            addCamelToCollection(fwCamel);
        }

        createDefaultBackwardCamels().forEach(this::addCamelToCollection);
    }

    /**
     * Factory method for creating a {@code Camels} instance and initializes it with the given set of camels.
     *
     * @param camels a set of {@link Camel} objects to be managed by this class
     * @return a {@link Camels} instance.
     */
    public static Camels fromCamelStream(Stream<Camel> camels) {
        return new Camels(camels);
    }

    /**
     * Factory method for creating a {@code Camels} instance and initializes it with the given number of forward camels.
     *
     * @param numberOfForwardCamels the number of forward-moving camels to generate
     * @return a set of {@link Camel} objects.
     */
    public static Camels fromNumberOfForwardCamels(final int numberOfForwardCamels) {
        return new Camels(numberOfForwardCamels);
    }

    /**
     * Creates a list of default backward camel objects.
     *
     * @return a list of {@link Camel} objects.
     */
    private List<Camel> createDefaultBackwardCamels() {
        return List.of(
            new Camel(-1, "#FFFFFF", Direction.BACKWARD),
            new Camel(-2, "#000000", Direction.BACKWARD)
        );
    }

    /**
     * Adds a camel to the collections managed by this class.
     *
     * @param camel the {@link Camel} to add
     */
    private void addCamelToCollection(Camel camel) {
        allCamels.put(camel.getId(), camel);
        camelsByDirection.get(camel.getDirection()).add(camel);
    }

    /**
     * Checks if a camel with the given ID exists.
     *
     * @param camelId the ID of the camel to check
     * @return {@code true} if the camel exists; {@code false} otherwise
     */
    public boolean containsCamel(final int camelId) {
        return allCamels.containsKey(camelId);
    }

    /**
     * Retrieves a camel by its ID.
     *
     * @param camelId the ID of the camel
     * @return the {@link Camel} with the given ID; {@code null} if not found or if the value is {@code null}
     */
    public Camel getCamel(final int camelId) {
        return allCamels.get(camelId);
    }

    /**
     * Retrieves a collection of all camels managed by this class.
     *
     * @return the collection of all {@link Camel} objects
     */
    public Collection<Camel> getAllCamels() {
        return allCamels.values();
    }

    /**
     * Retrieves a list of forward-moving camels.
     *
     * @return the list of forward-moving {@link Camel} objects.
     */
    public List<Camel> getForwardCamels() {
        return camelsByDirection.get(Direction.FORWARD);
    }

    /**
     * Retrieves a list of backward-moving camels.
     *
     * @return the list of backward-moving {@link Camel} objects.
     */
    public List<Camel> getBackwardCamels() {
        return camelsByDirection.get(Direction.BACKWARD);
    }
}
