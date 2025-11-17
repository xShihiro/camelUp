package cameldown.camelup.client.admin.service;

import cameldown.camelup.server.application.Client;
import cameldown.camelup.server.application.ClientService;
import javafx.scene.control.ListView;

import java.util.List;

public class AddPlayersUpdateService extends AbstractUpdateService<Client> {

    private final ClientService clientService;

    public AddPlayersUpdateService(final ClientService clientService, ListView<Client> clients) {
        super(clients);
        this.clientService = clientService;
    }

    @Override
    protected List<Client> fetchUpdatedItems() {
        return clientService.getPlayersNotInGame();
    }

    @Override
    protected int getItemId(Client client) {
        return client.getId();
    }
}
