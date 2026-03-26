package partb;

public class AuditorReadWriteLock implements Runnable {
    private final int id;
    private final SystemStateReadWriteLock state;
    private final Object queueRef;
    private final int intervalMs;
    private final int durationSeconds;
    private volatile boolean running = true;
    private int readsPerformed = 0;

    public AuditorReadWriteLock(int id, SystemStateReadWriteLock state, Object queueRef, int intervalMs, int durationSeconds) {
        this.id = id;
        this.state = state;
        this.queueRef = queueRef;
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
                int queueSize = getQueueSize();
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

    private int getQueueSize() {
        if (queueRef instanceof BoundedQueueBlockingQueue) {
            return ((BoundedQueueBlockingQueue) queueRef).size();
        } else if (queueRef instanceof BoundedQueueReentrantLock) {
            return ((BoundedQueueReentrantLock) queueRef).size();
        }
        return 0;
    }

    public void stop() {
        running = false;
    }

    public int getReadsPerformed() {
        return readsPerformed;
    }
}
