package cameldown.camelup.interfacedefinition.game.v3;

import javax.annotation.processing.Generated;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

@Generated("jsonschema2pojo")
public class BettingCard {

    /**
     * The camelId is the id of the camel for which the betting cards are.
     * (Required)
     */
    @SerializedName("camelId")
    @Expose
    @NotNull
    private Integer camelId;
    /**
     * The amount of betting cards that are left.
     * (Required)
     */
    @SerializedName("amount")
    @Expose
    @DecimalMin("0")
    @NotNull
    private Integer amount;

    public static BettingCard.BettingCardBuilderBase builder() {
        return new BettingCard.BettingCardBuilder();
    }

    /**
     * The camelId is the id of the camel for which the betting cards are.
     * (Required)
     */
    public Integer getCamelId() {
        return camelId;
    }

    /**
     * The amount of betting cards that are left.
     * (Required)
     */
    public Integer getAmount() {
        return amount;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(BettingCard.class.getName()).append('@').append(Integer.toHexString(System.identityHashCode(this))).append('[');
        sb.append("camelId");
        sb.append('=');
        sb.append(((this.camelId == null) ? "<null>" : this.camelId));
        sb.append(',');
        sb.append("amount");
        sb.append('=');
        sb.append(((this.amount == null) ? "<null>" : this.amount));
        sb.append(',');
        if (sb.charAt((sb.length() - 1)) == ',') {
            sb.setCharAt((sb.length() - 1), ']');
        } else {
            sb.append(']');
        }
        return sb.toString();
    }

    @Override
    public int hashCode() {
        int result = 1;
        result = ((result * 31) + ((this.amount == null) ? 0 : this.amount.hashCode()));
        result = ((result * 31) + ((this.camelId == null) ? 0 : this.camelId.hashCode()));
        return result;
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if ((other instanceof BettingCard) == false) {
            return false;
        }
        BettingCard rhs = ((BettingCard) other);
        return (((this.amount == rhs.amount) || ((this.amount != null) && this.amount.equals(rhs.amount))) && ((this.camelId == rhs.camelId) || ((this.camelId != null) && this.camelId.equals(rhs.camelId))));
    }

    public static class BettingCardBuilder
        extends BettingCard.BettingCardBuilderBase<BettingCard> {


        public BettingCardBuilder() {
            super();
        }

    }

    public static abstract class BettingCardBuilderBase<T extends BettingCard> {

        protected T instance;

        @SuppressWarnings("unchecked")
        public BettingCardBuilderBase() {
            // Skip initialization when called from subclass
            if (this.getClass().equals(BettingCard.BettingCardBuilder.class)) {
                this.instance = ((T) new BettingCard());
            }
        }

        public T build() {
            T result;
            result = this.instance;
            this.instance = null;
            return result;
        }

        public BettingCard.BettingCardBuilderBase withCamelId(Integer camelId) {
            ((BettingCard) this.instance).camelId = camelId;
            return this;
        }

        public BettingCard.BettingCardBuilderBase withAmount(Integer amount) {
            ((BettingCard) this.instance).amount = amount;
            return this;
        }

    }

}
