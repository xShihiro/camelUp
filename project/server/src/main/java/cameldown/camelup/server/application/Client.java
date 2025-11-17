package cameldown.camelup.server.application;

import cameldown.camelup.server.game.domain.DomainException;
import lombok.Data;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Class which holds information about a client
 */
@Data
@RequiredArgsConstructor
public class Client {
    private final int id;
    private final ClientConnection clientConnection;
    private String name;
    @Getter
    private boolean isPlayer;


    /**
     * Register the client as a player with a name. Name cannot be blank.
     *
     * @param name nickname
     */
    public void registerAsPlayer(final String name) {
        if (isBlank(name)) {
            throw new DomainException("Name cannot be blank");
        }

        if (this.isPlayer && this.name != null) {
            throw new DomainException("Player '" + this.name + "' is already registered");
        }

        this.name = name;
        this.isPlayer = true;
    }

    private boolean isBlank(String string) {
        return string == null || string.isBlank();
    }

    @Override
    public String toString() {
        return getName();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {return true;}

        if (!(o instanceof final Client c)) {return false;}

        return getId() == c.getId();
    }
}
