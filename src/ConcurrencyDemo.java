import java.util.HashMap;
import java.util.Map;

/**
 * Admin-menu demo of the multithreading topics: Runnable, Thread, start/run/sleep/join/interrupt,
 * priorities, thread states, daemon threads, race conditions and synchronization.
 * It uses in-memory data only, so it never touches the database.
 */
final class ConcurrencyDemo {
    private ConcurrencyDemo() { }

    /** Shared data protected by an intrinsic lock (synchronized method). */
    static class SlotRegistry {
        private final Map<String, String> reserved = new HashMap<>();

        synchronized boolean reserve(String slot, String patient) {
            if (reserved.containsKey(slot)) {
                return false;
            }
            try {
                Thread.sleep(50);                            // makes the race easy to see without the lock
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
            }
            reserved.put(slot, patient);
            return true;
        }
    }

    static class PatientTask implements Runnable {
        private final SlotRegistry registry;
        private final String patient;
        private final String slot;

        PatientTask(SlotRegistry registry, String patient, String slot) {
            this.registry = registry;
            this.patient = patient;
            this.slot = slot;
        }

        @Override
        public void run() {
            boolean booked = registry.reserve(slot, patient);
            System.out.println("  " + Thread.currentThread().getName() + ": " + patient
                    + (booked ? " got the slot." : " was rejected, slot already taken."));
        }
    }

    static void run() throws InterruptedException {
        System.out.println("\n--- 1. Two patients, one slot (synchronized method) ---");
        SlotRegistry registry = new SlotRegistry();
        Thread first = new Thread(new PatientTask(registry, "Patient A", "Dr. Sharma 10:00"), "booking-A");
        Thread second = new Thread(new PatientTask(registry, "Patient B", "Dr. Sharma 10:00"), "booking-B");
        first.setPriority(Thread.MAX_PRIORITY);
        second.setPriority(Thread.MIN_PRIORITY);
        System.out.println("  State before start(): " + first.getState());
        first.start();
        second.start();
        System.out.println("  State just after start() (varies): " + first.getState());
        first.join();
        second.join();
        System.out.println("  State after join(): " + first.getState());

        System.out.println("\n--- 2. sleep() and interrupt() ---");
        Thread sleeper = new Thread(() -> {
            try {
                System.out.println("  sleeper: sleeping for 10 seconds...");
                Thread.sleep(10000);
                System.out.println("  sleeper: woke up normally.");
            } catch (InterruptedException error) {
                System.out.println("  sleeper: interrupted, stopping early.");
            }
        }, "sleeper");
        sleeper.start();
        Thread.sleep(200);
        System.out.println("  sleeper state: " + sleeper.getState());   // TIMED_WAITING
        sleeper.interrupt();
        sleeper.join();
        System.out.println("  sleeper state: " + sleeper.getState());   // TERMINATED

        System.out.println("\n--- 3. Daemon thread ---");
        Thread daemon = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException error) {
                    return;
                }
            }
        }, "daemon-demo");
        daemon.setDaemon(true);
        daemon.start();
        System.out.println("  daemon-demo isDaemon(): " + daemon.isDaemon()
                + " (a daemon never keeps the program alive; the notification worker is one too)");
        daemon.interrupt();
        daemon.join();
        System.out.println("  Demo finished.");
    }
}
