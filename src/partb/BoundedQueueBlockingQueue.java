package partb;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class BoundedQueueBlockingQueue {
    private final BlockingQueue<TestOrder> queue;
    private final AtomicInteger rejected = new AtomicInteger(0);

    public BoundedQueueBlockingQueue(int capacity) {
        this.queue = new ArrayBlockingQueue<>(capacity);
    }

    public boolean offer(TestOrder order) {
        try {
            queue.put(order);
            System.out.println("[BQ] Added " + order + " (size=" + queue.size() + ")");
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    public boolean tryOffer(TestOrder order) {
        boolean success = queue.offer(order);
        if (!success) {
            rejected.incrementAndGet();
            System.out.println("[BQ] REJECTED " + order + " (queue full)");
        }
        return success;
    }

    public TestOrder take() {
        try {
            System.out.println("[BQ] " + Thread.currentThread().getName() + " WAITING (queue empty)");
            TestOrder order = queue.take();
            System.out.println("[BQ] " + Thread.currentThread().getName() + " took " + order + " (size=" + queue.size() + ")");
            return order;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    public int size() {
        return queue.size();
    }

    public int getRejected() {
        return rejected.get();
    }
}
