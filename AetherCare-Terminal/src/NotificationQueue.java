import java.util.LinkedList;
import java.util.Queue;

/**
 * Producer-consumer buffer shared by threads.
 * Booking code (producer) calls publish(); the notification worker (consumer) calls take().
 * Both methods are synchronized and use wait()/notifyAll() inside guarded while-loops.
 */
class NotificationQueue {
    private final Queue<String> messages = new LinkedList<>();
    private final int capacity;
    private boolean closed = false;

    NotificationQueue(int capacity) {
        this.capacity = capacity;
    }

    synchronized void publish(String message) throws InterruptedException {
        while (messages.size() >= capacity && !closed) {   // guarded block: wait while full
            wait();
        }
        if (closed) {
            return;
        }
        messages.add(message);
        notifyAll();                                        // wake the consumer
    }

    /** Returns the next message, or null once the queue is closed and empty. */
    synchronized String take() throws InterruptedException {
        while (messages.isEmpty() && !closed) {            // guarded block: wait while empty
            wait();
        }
        if (messages.isEmpty()) {
            return null;
        }
        String message = messages.remove();
        notifyAll();                                        // wake a waiting producer
        return message;
    }

    synchronized void close() {
        closed = true;
        notifyAll();
    }
}
