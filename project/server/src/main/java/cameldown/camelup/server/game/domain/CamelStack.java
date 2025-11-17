package cameldown.camelup.server.game.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * represents a stack of camels in the game.
 * the camel at index 0 is at the bottom of the stack.
 */
public class CamelStack {

    // the camel with index 0 is the camel on the bottom.
    private List<Camel> camels = new ArrayList<>();

    /**
     * Create an empty stack of camels
     */
    public CamelStack() {
    }

    /**
     * Create a stack of one camel
     *
     * @param camel the camel
     */
    public CamelStack(Camel camel) {
        this.camels.add(camel);
    }

    public CamelStack(List<Camel> camels) {
        this.camels = camels;
    }

    public List<Camel> getCamels() {
        return Collections.unmodifiableList(camels);
    }

    public boolean isEmpty() {
        return camels.isEmpty();
    }

    /**
     * The function returns a stack of camels and removes them from this stack
     *
     * @param camel The camel that should be moved out of this stack
     * @return The stack that contains the camel to be moved out. If it wasn't found return null
     */
    public CamelStack moveOut(Camel camel) {
        int index = camels.indexOf(camel);
        if (index == -1) {
            return null;
        }
        return moveOutByIndex(index);
    }

    public CamelStack moveOutStackOfUpperMostBackwardCamel() {
        for (int i = camels.size() - 1; i >= 0; i--) {
            Camel camel = camels.get(i);
            if (camel.getDirection() == Direction.BACKWARD) {
                return moveOutByIndex(i);
            }
        }
        return null;
    }

    private CamelStack moveOutByIndex(int index) {
        List<Camel> camelsToBeMovedOut = new ArrayList<>(camels.subList(index, camels.size()));

        this.camels = new ArrayList<>(camels.subList(0, index));
        return new CamelStack(camelsToBeMovedOut);
    }

    /**
     * The function puts a stack of camels on the current camel stack,
     * and clears the original Stack
     *
     * @param camelStack The camels that will be put on top of the other camels
     */
    public void putOnTop(CamelStack camelStack) {
        this.camels.addAll(camelStack.camels);
        camelStack.camels.clear();
    }

    public void putBelow(CamelStack camelStack) {
        this.camels.addAll(0, camelStack.camels);
        camelStack.camels.clear();
    }
}
