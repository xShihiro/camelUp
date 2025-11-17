package cameldown.camelup.server.game.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CamelStackTest {

    @Test
    void createEmptyStack() {
        CamelStack stack = new CamelStack();
        assertTrue(stack.isEmpty());
    }

    @Test
    void createStackWithOneCamel() {
        Camel camel = new Camel(0, null, null);
        CamelStack stack = new CamelStack(camel);
        assertFalse(stack.isEmpty());
        assertEquals(1, stack.getCamels().size());
        assertEquals(camel, stack.getCamels().getFirst());
    }

    @Test
    void moveOutCamelFromStack() {
        Camel camel1 = new Camel(0, null, null);
        Camel camel2 = new Camel(1, null, null);
        Camel camel3 = new Camel(2, null, null);
        CamelStack stack = new CamelStack();
        stack.putOnTop(new CamelStack(camel1));
        stack.putOnTop(new CamelStack(camel2));
        stack.putOnTop(new CamelStack(camel3));

        CamelStack movedOutStack = stack.moveOut(camel2);
        assertNotNull(movedOutStack);
        assertEquals(2, movedOutStack.getCamels().size());
        assertEquals(camel2, movedOutStack.getCamels().getFirst());
        assertEquals(1, stack.getCamels().size());
        assertEquals(camel1, stack.getCamels().getFirst());
    }

    @Test
    void moveOutCamelNotInStack() {
        Camel camel1 = new Camel(0, null, null);
        Camel camel2 = new Camel(1, null, null);
        CamelStack stack = new CamelStack(camel1);

        CamelStack movedOutStack = stack.moveOut(camel2);
        assertNull(movedOutStack);
        assertEquals(1, stack.getCamels().size());
        assertEquals(camel1, stack.getCamels().getFirst());
    }

    @Test
    void moveOutUpperMostBackwardCamel() {
        Camel camel1 = new Camel(0, null, Direction.FORWARD);
        Camel camel2 = new Camel(1, null, Direction.BACKWARD);
        Camel camel3 = new Camel(2, null, Direction.FORWARD);
        Camel camel4 = new Camel(3, null, Direction.BACKWARD);
        Camel camel5 = new Camel(4, null, Direction.FORWARD);
        CamelStack stack = new CamelStack();
        stack.putOnTop(new CamelStack(camel1));
        stack.putOnTop(new CamelStack(camel2));
        stack.putOnTop(new CamelStack(camel3));
        stack.putOnTop(new CamelStack(camel4));
        stack.putOnTop(new CamelStack(camel5));

        CamelStack movedOutStack = stack.moveOutStackOfUpperMostBackwardCamel();
        assertNotNull(movedOutStack);
        assertEquals(2, movedOutStack.getCamels().size());
        assertEquals(camel4, movedOutStack.getCamels().getFirst());
        assertEquals(3, stack.getCamels().size());
        assertEquals(camel1, stack.getCamels().getFirst());
        assertEquals(camel2, stack.getCamels().get(1));
    }

    @Test
    void putOnTopOfStack() {
        Camel camel1 = new Camel(0, null, null);
        Camel camel2 = new Camel(1, null, null);
        CamelStack stack1 = new CamelStack(camel1);
        CamelStack stack2 = new CamelStack(camel2);

        stack1.putOnTop(stack2);
        assertEquals(2, stack1.getCamels().size());
        assertEquals(camel1, stack1.getCamels().get(0));
        assertEquals(camel2, stack1.getCamels().get(1));
        assertTrue(stack2.isEmpty());
    }

    @Test
    void putBelowStack() {
        Camel camel1 = new Camel(0, null, null);
        Camel camel2 = new Camel(1, null, null);
        CamelStack stack1 = new CamelStack(camel1);
        CamelStack stack2 = new CamelStack(camel2);

        stack1.putBelow(stack2);
        assertEquals(2, stack1.getCamels().size());
        assertEquals(camel2, stack1.getCamels().get(0));
        assertEquals(camel1, stack1.getCamels().get(1));
        assertTrue(stack2.isEmpty());
    }
}
