package cameldown.camelup.client.admin.service;

import javafx.application.Platform;
import javafx.concurrent.ScheduledService;
import javafx.concurrent.Task;
import javafx.scene.control.ListView;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public abstract class AbstractUpdateService<T> extends ScheduledService<Void> {
    private final ListView<T> listView;

    public AbstractUpdateService(ListView<T> listView) {
        this.listView = listView;
    }

    @Override
    protected Task<Void> createTask() {
        return new Task<>() {
            @Override
            protected Void call() {
                List<T> updatedItems = fetchUpdatedItems();
                List<T> currentItems = listView.getItems();

                if (updatedItems.equals(currentItems)) {
                    return null;
                }

                List<Integer> selectedIds = listView.getSelectionModel()
                    .getSelectedItems()
                    .stream()
                    .map(AbstractUpdateService.this::getItemId)
                    .collect(Collectors.toList());

                List<T> mergedItems = mergeItems(currentItems, updatedItems);

                Platform.runLater(() -> {
                    listView.getItems().setAll(mergedItems);
                    restoreSelection(selectedIds, mergedItems);
                });

                return null;
            }
        };
    }

    private void restoreSelection(final List<Integer> selectedIds, final List<T> mergedItems) {
        selectedIds.forEach(id ->
            mergedItems.stream()
                .filter(item -> getItemId(item) == id)
                .findFirst()
                .ifPresent(listView.getSelectionModel()::select)
        );
    }

    private List<T> mergeItems(List<T> currentItems, List<T> updatedItems) {
        List<T> mergedItems = new ArrayList<>();

        currentItems.forEach(current ->
            updatedItems.stream()
                .filter(updated -> getItemId(updated) == getItemId(current))
                .findFirst()
                .ifPresent(mergedItems::add)
        );

        updatedItems.stream()
            .filter(updated ->
                mergedItems.stream().noneMatch(merged -> getItemId(merged) == getItemId(updated)))
            .forEach(mergedItems::add);

        return mergedItems;
    }

    protected abstract List<T> fetchUpdatedItems();
    protected abstract int getItemId(T item);
}