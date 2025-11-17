package cameldown.camelup.server.application;

import java.util.concurrent.locks.ReentrantLock;

/**
 * Closable wrapper of ReentrantLock so it can be used in try with resources statements.
 */
public class CloseableReentrantLock extends ReentrantLock implements AutoCloseable {


    /**
     * Acquires the lock.
     * Acquires the lock if it is not held by another thread and returns immediately, setting the lock hold count to one.
     * If the current thread already holds the lock then the hold count is incremented by one and the method returns immediately.
     * If the lock is held by another thread then the current thread becomes disabled for thread scheduling purposes and lies dormant until the lock has been acquired, at which time the lock hold count is set to one.
     *
     * @return this
     */
    public CloseableReentrantLock acquireLock() {
        this.lock();
        return this;
    }

    /**
     * Attempts to release this lock.
     * If the current thread is the holder of this lock then the hold count is decremented. If the hold count is now zero then the lock is released. If the current thread is not the holder of this lock then IllegalMonitorStateException is thrown.
     * Throws:
     * IllegalMonitorStateException – if the current thread does not hold this lock
     */
    @Override
    public void close() {
        this.unlock();
    }
}
