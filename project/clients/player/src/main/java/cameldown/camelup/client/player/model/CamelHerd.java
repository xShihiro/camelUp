package cameldown.camelup.client.player.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;

public class CamelHerd{
    public ObservableList<Camel> camels = FXCollections.observableArrayList();

    public CamelHerd(Game game, int[] camelIDs, int fieldID) {
        updateCamelHerd(game, camelIDs, fieldID);
    }

    public  CamelHerd updateCamelHerd(Game game, int[] camelIDs, int fieldID){
        for (int i = 0; i < camelIDs.length; i++) {
            Camel camel = game.getCamel(camelIDs[i]);
            camel.setFieldID(fieldID);
            camel.setCamelHerdID(i + 1);
            this.camels.add(camel);
        }
        return this;
    }

    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        CamelHerd other = (CamelHerd) obj;

        if (this.camels.size() != other.camels.size()) return false;

        for (int i = 0; i < this.camels.size(); i++) {
            if (!this.camels.get(i).equals(other.camels.get(i))) {
                return false;
            }
        }

        return true;
    }

    public ObservableList<Camel> getCamels() {
        return FXCollections.unmodifiableObservableList(camels);
    }

    public void addCamel(Camel camel) {
        camels.add(camel);
        camel.setCamelHerdID(camels.size());
    }

    public void removeCamel(Camel camel) {
        camels.remove(camel);
        updateCamelHerdIds();
    }

    private void updateCamelHerdIds() {
        for (int i = 0; i < camels.size(); i++) {
            camels.get(i).setCamelHerdID(i + 1);
        }
    }

    public int size() {
        return camels.size();
    }

    public void clear() {
        camels.clear();
    }
}
