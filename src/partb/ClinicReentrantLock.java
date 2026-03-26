package partb;

import java.util.Random;

public class ClinicReentrantLock implements Runnable {
    private final String name;
    private final BoundedQueueReentrantLock queue;
    private final int ordersPerSecond;
    private final int durationSeconds;
    private volatile boolean running = true;
    private final Random random = new Random();
    private final TestType[] testTypes = TestType.values();

    public ClinicReentrantLock(String name, BoundedQueueReentrantLock queue, int ordersPerSecond, int durationSeconds) {
        this.name = name;
        this.queue = queue;
        this.ordersPerSecond = ordersPerSecond;
        this.durationSeconds = durationSeconds;
    }

    @Override
    public void run() {
        System.out.println("[CLINIC] " + name + " STARTED");
        long startTime = System.currentTimeMillis();
        long endTime = startTime + (durationSeconds * 1000L);
        int delayMs = ordersPerSecond > 0 ? 1000 / ordersPerSecond : 1000;

        while (running && System.currentTimeMillis() < endTime) {
            TestType type = testTypes[random.nextInt(testTypes.length)];
            TestOrder order = new TestOrder(name, type);

            boolean accepted = queue.tryOffer(order);
            if (accepted) {
                System.out.println("[CLINIC] " + name + " created " + order);
            }

            try {
                Thread.sleep(delayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println("[CLINIC] " + name + " TERMINATED");
    }

    public void stop() {
        running = false;
    }
}
