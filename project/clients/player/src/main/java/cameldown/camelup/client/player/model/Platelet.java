package cameldown.camelup.client.player.model;


import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import cameldown.camelup.client.player.model.enums.PlateletsMovingSpaces;

public class Platelet{
    private final ObjectProperty<PlateletsMovingSpaces> movingSpace;

    public Platelet(PlateletsMovingSpaces movingSpace) {
        this.movingSpace = new SimpleObjectProperty<>(movingSpace);
    }

    public PlateletsMovingSpaces getMovingSpaceType() {
        return movingSpace.get();
    }

    public void setMovingSpaceType(PlateletsMovingSpaces movingSpace) {
        this.movingSpace.set(movingSpace);
    }

    public ObjectProperty<PlateletsMovingSpaces> movingSpaceProperty() {
        return movingSpace;
    }

    public int getValue() {
        return movingSpace.get().getValue();
    }
}
