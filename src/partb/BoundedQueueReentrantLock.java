package partb;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class BoundedQueueReentrantLock {
    private final Queue<TestOrder> queue;
    private final int capacity;
    private int rejected = 0;
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition notFull = lock.newCondition();
    private final Condition notEmpty = lock.newCondition();

    public BoundedQueueReentrantLock(int capacity) {
        this.queue = new LinkedList<>();
        this.capacity = capacity;
    }

    public boolean offer(TestOrder order) {
        lock.lock();
        try {
            while (queue.size() >= capacity) {
                System.out.println("[LOCK] Thread " + Thread.currentThread().getName() + " WAITING (queue full)");
                notFull.await();
                System.out.println("[LOCK] Thread " + Thread.currentThread().getName() + " WOKE UP");
            }

            queue.offer(order);
            System.out.println("[LOCK] Added " + order + " (size=" + queue.size() + ")");
            notEmpty.signalAll();
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } finally {
            lock.unlock();
        }
    }

    public boolean tryOffer(TestOrder order) {
        lock.lock();
        try {
            if (queue.size() >= capacity) {
                rejected++;
                System.out.println("[LOCK] REJECTED " + order + " (queue full)");
                return false;
            }
            queue.offer(order);
            notEmpty.signal();
            return true;
        } finally {
            lock.unlock();
        }
    }

    public TestOrder take() {
        lock.lock();
        try {
            while (queue.isEmpty()) {
                System.out.println("[LOCK] " + Thread.currentThread().getName() + " WAITING (queue empty)");
                notEmpty.await();
                System.out.println("[LOCK] " + Thread.currentThread().getName() + " WOKE UP");
            }

            TestOrder order = queue.poll();
            System.out.println("[LOCK] " + Thread.currentThread().getName() + " took " + order + " (size=" + queue.size() + ")");
            notFull.signalAll();
            return order;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        } finally {
            lock.unlock();
        }
    }

    public int size() {
        lock.lock();
        try {
            return queue.size();
        } finally {
            lock.unlock();
        }
    }

    public int getRejected() {
        lock.lock();
        try {
            return rejected;
        } finally {
            lock.unlock();
        }
    }
}
