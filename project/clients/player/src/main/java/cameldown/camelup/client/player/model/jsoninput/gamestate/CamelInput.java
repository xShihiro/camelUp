package cameldown.camelup.client.player.model.jsoninput.gamestate;

import com.google.gson.annotations.SerializedName;

public class CamelInput{
    @SerializedName("id")
    private int id;
    @SerializedName("color")
    private String color;

    public int getId() {
        return id;
    }

    public void setId(int value) {
        this.id = value;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String value) {
        this.color = value;
    }
}
