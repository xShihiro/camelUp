package cameldown.camelup.server.application;

import java.util.concurrent.atomic.AtomicInteger;

import static java.lang.Integer.MAX_VALUE;

/**
 * Generates thread safe, integer id's.
 */
public class IdGenerator {
    private final AtomicInteger idCounter = new AtomicInteger(0);

    /**
     * Creates thread safe id's. If the maximum value of id's is reached,
     * it will reuse id's starting from 0 to integer max value
     *
     * @return clientId
     */
    public synchronized int createId() {
        return idCounter.getAndUpdate(current -> current == MAX_VALUE ? 0 : current + 1);
    }
}
