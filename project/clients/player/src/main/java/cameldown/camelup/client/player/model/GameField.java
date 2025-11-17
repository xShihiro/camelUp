package cameldown.camelup.client.player.model;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class GameField{
    private final int fieldID;
    private final Game game;
    private ObjectProperty<CamelHerd> camelHerd = new SimpleObjectProperty<>();
    private int[] camelIds;
    private ObjectProperty<Platelet> platelet = new SimpleObjectProperty<>();
    private BooleanProperty isPlateletSet = new SimpleBooleanProperty(false);
    private int variable;

    public GameField(int fieldID, Game game) {
        this.fieldID = fieldID;
        this.game = game;
    }

    public int getFieldID() {
        return this.fieldID;
    }

    public ObjectProperty<CamelHerd> camelHerdProperty() {
        return camelHerd;
    }

    public CamelHerd getCamelHerd() {
        return camelHerd.get();
    }

    public void setCamelHerd(CamelHerd newCamelHerd) {
        this.camelHerd.set(newCamelHerd);
    }


    public void setCamels(int[] camelIDs) {
        if (camelIDs == null) {
            if (this.camelIds != null) {
                this.camelIds = null;
                this.removeCamelHerd();
            }
            return;
        }
        if (Arrays.equals(this.camelIds, camelIDs)) {
            return;
        }

        this.removeCamelHerd();
        CamelHerd herd = new CamelHerd(game, camelIDs, fieldID);

        this.camelIds = camelIDs;
        this.setCamelHerd(herd);
    }


    public void removeCamelHerd() {
        this.camelHerd.set(null);
    }

    public ObjectProperty<Platelet> plateletProperty() {
        return platelet;
    }

    public Platelet getPlatelet() {
        return this.platelet.getValue();
    }

    public void setPlatelet(Platelet platelet) {
        this.platelet.setValue(platelet);
        this.setIsPlateletSet(true);
    }

    public void removePlatelet() {
        this.platelet.setValue(null);
        this.setIsPlateletSet(false);
    }

    public boolean hasCamels() {
        CamelHerd ch = getCamelHerd();
        return ch != null && !ch.getCamels().isEmpty();
    }

    public boolean isIsPlateletSet() {
        return isPlateletSet.getValue();
    }

    private void setIsPlateletSet(boolean isPlateletSet) {
        this.isPlateletSet.setValue(isPlateletSet);
        isPlateletSetProperty().addListener((a, b, c) -> variable = 1);
    }

    public BooleanProperty isPlateletSetProperty() {
        return isPlateletSet;
    }
}
