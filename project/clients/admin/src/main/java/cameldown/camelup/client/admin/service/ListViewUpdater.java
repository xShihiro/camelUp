package cameldown.camelup.client.admin.service;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.ListView;
import lombok.Getter;

/**
 * Utility class that helps to update a {@link ListView} with a list of objects.
 */
@Getter
public class ListViewUpdater<T> {
    private final ObservableList<T> items;

    /**
     * Constructs a ListViewUpdater instance that links a {@link ListView} to an observable list of items.
     *
     * @param listView The {@link ListView} to be updated with the list of items.
     */
    public ListViewUpdater(ListView<T> listView) {
        this.items = FXCollections.observableArrayList();
        listView.setItems(this.items);
    }

    /**
     * Adds a new item to the list
     *
     * @param item The item to be added to the list.
     */
    public void addItem(T item) {
        items.add(item);
    }

    /**
     * Updates an existing item
     *
     * @param item The item to be updated in the list.
     */
    public void updateItemIfExists(T item) {
        var index = items.indexOf(item);
        if (index != -1) {
            items.set(index, item);
        }
    }

    /**
     * Removes an item from the list
     *
     * @param item The item to be removed from the list.
     */
    public void removeItem(T item) {
        items.removeIf(g -> g == item);
    }
}
