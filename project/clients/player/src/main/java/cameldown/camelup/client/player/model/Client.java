package cameldown.camelup.client.player.model;

/**
 * Stores information about the current Player Client
 */
public class Client {
    private Client(final int id, final String name) {
        this.id = id;
        this.name = name;
    }

    private final int id;
    private final String name;

    /**
     * Returns the clientId
     * @return the clientId
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the name of the player
     * @return player name
     */
    public String getName() {
        return name;
    }

    private static Client instance;

    /**
     * Gets the client instance
     * @return client instance
     */
    public static Client getInstance() {
        return instance;
    }

    /**
     * Creates and sets a new client instance
     * @param id the id of the client
     * @param name the name of the client
     */
    public static void create(int id, String name) {
        instance = new Client(id, name);
    }
}
