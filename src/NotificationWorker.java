import java.io.IOException;

/** Consumer thread: writes every booking/cancel message to notifications.log. */
class NotificationWorker implements Runnable {
    private final NotificationQueue queue;

    NotificationWorker(NotificationQueue queue) {
        this.queue = queue;
    }

    @Override
    public void run() {
        try {
            String message = queue.take();
            while (message != null) {
                StringBuffer line = new StringBuffer();      // thread-safe string builder
                line.append('[').append(DateUtil.timestamp()).append("] ").append(message);
                try {
                    LogFiles.appendLine(line.toString());
                } catch (IOException error) {
                    System.err.println("Could not write notification: " + error.getMessage());
                }
                message = queue.take();
            }
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();              // keep the interrupt status and stop
        }
    }
}
