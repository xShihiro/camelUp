package cameldown.camelup.client.player.model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

public class Camel{
    public final int camelId;
    public final String camelColor;
    public IntegerProperty bettingSlipsCount = new SimpleIntegerProperty();
    private IntegerProperty fieldId = new SimpleIntegerProperty();
    private IntegerProperty camelHerdID = new SimpleIntegerProperty();


    public Camel(int camelId, String camelColor, int bettingSlipsCount) {
        this.camelId = camelId;
        this.camelColor = camelColor;
        this.setBettingSlipsCount(bettingSlipsCount);
    }

    public int getCamelId() {
        return camelId;
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Camel other = (Camel) obj;

        return this.camelId == other.camelId;
    }

    public String getCamelColor() {
        return camelColor;
    }

    public int getBettingSlipsCount() {
        return bettingSlipsCount.get();
    }

    public void setBettingSlipsCount(int bettingSlipsCount) {
        this.bettingSlipsCount.set(bettingSlipsCount);
    }

    public IntegerProperty bettingSlipsCountProperty() {
        return bettingSlipsCount;
    }

    public int getFieldID() {
        return this.fieldId.getValue();
    }

    public void setFieldID(int fieldID) {
        if (this.fieldId.get() != fieldID) {
            this.fieldId.set(fieldID);
        }
    }

    public IntegerProperty getFieldIDProperty() {
        return this.fieldId;
    }

    public int getCamelHerdID() {
        return camelHerdID.getValue();
    }

    public void setCamelHerdID(int camelHerdID) {
        if (this.camelHerdID.get() != camelHerdID) {
            this.camelHerdID.set(camelHerdID);
        }
    }

    public IntegerProperty getCamelHerdIDProperty() {
        return this.camelHerdID;
    }
}
