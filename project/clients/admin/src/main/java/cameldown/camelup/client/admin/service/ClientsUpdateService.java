package cameldown.camelup.client.admin.service;

import cameldown.camelup.server.application.Client;
import cameldown.camelup.server.application.ClientService;
import javafx.application.Platform;
import javafx.concurrent.ScheduledService;
import javafx.concurrent.Task;
import javafx.scene.control.ListView;

public class ClientsUpdateService extends ScheduledService<Void> {


    public final ClientService clientService;

    private final ListView<Client> clients;

    public ClientsUpdateService(final ClientService clientService, ListView<Client> clients) {
        this.clientService = clientService;
        this.clients = clients;
    }

    @Override
    protected Task<Void> createTask() {
        return new Task<>() {
            @Override
            protected Void call() {
                var newClients = clientService.getListOfClients();

                Platform.runLater(() -> {
                    clients.getItems().setAll(newClients);
                });

                return null;
            }
        };
    }
}
