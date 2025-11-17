package cameldown.camelup.client.player.model;


import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;

public class Dice{
    private final IntegerProperty camelId = new SimpleIntegerProperty();
    private final IntegerProperty diceFace = new SimpleIntegerProperty();
    private final ObjectProperty<Camel> relatedCamel = new SimpleObjectProperty<>();

    public Dice(int camelId, int diceFace) {
        this.camelId.set(camelId);
        setDiceFace(diceFace);
    }

    public int getCamelId() {
        return camelId.get();
    }

    public IntegerProperty camelIdProperty() {
        return camelId;
    }

    public int getDiceFace() {
        return diceFace.get();
    }

    public void setDiceFace(int diceFace) {
        this.diceFace.set(diceFace);
    }

    public IntegerProperty diceFaceProperty() {
        return diceFace;
    }

    public ObjectProperty<Camel> relatedCamelProperty() {
        return relatedCamel;
    }

    public Camel getRelatedCamel() {
        return relatedCamel.get();
    }

    public void setRelatedCamel(Camel camel) {
        if (camel.getCamelId() == this.getCamelId()) {
            this.relatedCamel.set(camel);
        } else {
            throw new IllegalArgumentException("Camel id isn't the same.");
        }
    }
}
