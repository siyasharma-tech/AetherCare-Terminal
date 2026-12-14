import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;

/** Abstract base class for the three role menus. Each subclass implements run() its own way. */
abstract class Portal {
    protected final ConsoleInput in;
    private final Deque<String> recentActions = new ArrayDeque<>();

    Portal(ConsoleInput in) {
        this.in = in;
    }

    /** Shows the menu for one role until the user signs out. */
    abstract void run();

    /** Keeps the last five things the user did (newest first). */
    protected void remember(String action) {
        recentActions.addFirst(DateUtil.timestamp() + "  " + action);
        if (recentActions.size() > 5) {
            recentActions.removeLast();
        }
    }

    protected void printSessionSummary() {
        System.out.println("Signed out. Recent activity (newest first):");
        if (recentActions.isEmpty()) {
            System.out.println("  nothing done in this session.");
            return;
        }
        Iterator<String> iterator = recentActions.iterator();
        while (iterator.hasNext()) {
            System.out.println("  " + iterator.next());
        }
    }
}
