package parta;

public class Auditor implements Runnable {
    private final int id;
    private final SystemState state;
    private final BoundedQueue queue;
    private final int intervalMs;
    private final int durationSeconds;
    private volatile boolean running = true;
    private int readsPerformed = 0;

    public Auditor(int id, SystemState state, BoundedQueue queue, int intervalMs, int durationSeconds) {
        this.id = id;
        this.state = state;
        this.queue = queue;
        this.intervalMs = intervalMs;
        this.durationSeconds = durationSeconds;
    }

    @Override
    public void run() {
        System.out.println("[AUDITOR] Auditor-" + id + " STARTED");
        long startTime = System.currentTimeMillis();
        long endTime = startTime + (durationSeconds * 1000L);

        while (running && System.currentTimeMillis() < endTime) {
            state.startRead();
            try {
                int queueSize = queue.size();
                long processed = state.getTotalProcessed();
                long expired = state.getTotalExpired();
                int capacity = state.getAnalyzerCapacity();
                String mode = state.getPriorityMode();

                readsPerformed++;
                System.out.println("[AUDITOR] Auditor-" + id + " read state: queue=" + queueSize + " processed=" + processed);

                Thread.sleep(10);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                state.endRead();
                break;
            } finally {
                state.endRead();
            }

            try {
                Thread.sleep(intervalMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println("[AUDITOR] Auditor-" + id + " TERMINATED");
    }

    public void stop() {
        running = false;
    }

    public int getReadsPerformed() {
        return readsPerformed;
    }
}
