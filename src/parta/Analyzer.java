package parta;

import java.util.Random;

public class Analyzer implements Runnable {
    private final int id;
    private final BoundedQueue queue;
    private final SystemState state;
    private final int processingTimeMs;
    private final int maxOrderAge;
    private volatile boolean running = true;
    private final Random random = new Random();
    private int processed = 0;
    private int expired = 0;

    public Analyzer(int id, BoundedQueue queue, SystemState state, int processingTimeMs, int maxOrderAge) {
        this.id = id;
        this.queue = queue;
        this.state = state;
        this.processingTimeMs = processingTimeMs;
        this.maxOrderAge = maxOrderAge;
    }

    @Override
    public void run() {
        System.out.println("[ANALYZER] Analyzer-" + id + " STARTED");
        while (running) {
            TestOrder order = queue.take();
            if (order == null) {
                break;
            }

            if (order.getAge() > maxOrderAge) {
                expired++;
                state.incrementExpired();
                System.out.println("[ANALYZER] Analyzer-" + id + " EXPIRED " + order);
                continue;
            }

            System.out.println("[ANALYZER] Analyzer-" + id + " processing " + order);
            try {
                int variance = random.nextInt(processingTimeMs / 2);
                Thread.sleep(processingTimeMs + variance);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }

            processed++;
            state.incrementProcessed();
            System.out.println("[ANALYZER] Analyzer-" + id + " completed " + order);
        }
        System.out.println("[ANALYZER] Analyzer-" + id + " TERMINATED");
    }

    public void stop() {
        running = false;
    }

    public int getProcessed() {
        return processed;
    }

    public int getExpired() {
        return expired;
    }
}
